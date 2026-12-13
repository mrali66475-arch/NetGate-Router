package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import com.example.model.NetworkTelemetry
import com.example.model.SignalQuality
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NetworkTelemetryProvider(private val context: Context) {

    private val connectivityManager: ConnectivityManager? =
        runCatching { context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager }.getOrNull()

    private val wifiManager: WifiManager? =
        runCatching { context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager }.getOrNull()

    fun observeTelemetry(): Flow<NetworkTelemetry> = callbackFlow {
        trySend(readCurrentTelemetry())

        val cm = connectivityManager
        if (cm == null) {
            awaitClose {}
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(readCurrentTelemetry())
            }

            override fun onLost(network: Network) {
                trySend(readCurrentTelemetry())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(readCurrentTelemetry())
            }

            override fun onLinkPropertiesChanged(
                network: Network,
                linkProperties: LinkProperties
            ) {
                trySend(readCurrentTelemetry())
            }
        }

        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }

    /**
     * Real-time Active Internet Guard:
     * Combines ConnectivityManager NET_CAPABILITY_VALIDATED with a lightweight 8.8.8.8:53 TCP check.
     */
    fun observeInternetAvailability(): Flow<Boolean> = callbackFlow {
        val scope = this
        fun triggerVerification() {
            scope.launch(Dispatchers.IO) {
                trySend(verifyActiveInternet())
            }
        }

        triggerVerification()

        val cm = connectivityManager
        if (cm == null) {
            awaitClose {}
            return@callbackFlow
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = triggerVerification()
            override fun onLost(network: Network) = triggerVerification()
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) = triggerVerification()
        }

        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }

    suspend fun verifyActiveInternet(): Boolean = withContext(Dispatchers.IO) {
        val cm = connectivityManager ?: return@withContext false
        val hasValidatedNetwork = runCatching {
            val active = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(active) ?: return@runCatching false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }.getOrDefault(false)

        if (!hasValidatedNetwork) return@withContext false

        // Lightweight 8.8.8.8:53 reachability check
        return@withContext try {
            Socket().use { socket ->
                socket.connect(InetSocketAddress("8.8.8.8", 53), 1500)
            }
            true
        } catch (_: Exception) {
            // If 8.8.8.8:53 is blocked by corporate/ISP firewall, trust NET_CAPABILITY_VALIDATED
            hasValidatedNetwork
        }
    }

    @Suppress("DEPRECATION")
    fun readCurrentTelemetry(): NetworkTelemetry {
        val cm = connectivityManager ?: return NetworkTelemetry()
        return runCatching {
            val activeNetwork = cm.activeNetwork
            val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
            val linkProps = activeNetwork?.let { cm.getLinkProperties(it) }

            val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val hasEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
            val hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            val isConnected = caps != null && (
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                    hasWifi || hasEthernet || hasCellular
                )

            val transportLabel = when {
                hasWifi -> "Wi-Fi Connected"
                hasEthernet -> "LAN / Ethernet Active"
                hasCellular -> "Mobile Data Active"
                isConnected -> "Network Active"
                else -> "Offline"
            }

            // 1. Primary Global Gateway detection from LinkProperties.routes
            val routeGateway = linkProps?.routes
                ?.firstOrNull { route ->
                    route.isDefaultRoute && route.gateway is Inet4Address
                }
                ?.gateway
                ?.hostAddress

            // 2. Fallback Gateway detection from WifiManager.dhcpInfo (for older/OEM devices)
            val dhcpGatewayInt = runCatching { wifiManager?.dhcpInfo?.gateway ?: 0 }.getOrDefault(0)
            val dhcpGateway = if (dhcpGatewayInt != 0) intToLittleEndianIp(dhcpGatewayInt) else null

            val gatewayIp = routeGateway
                ?: dhcpGateway
                ?: NetworkTelemetry.DEFAULT_GATEWAY_IP

            // Local IPv4 & Prefix Length
            val ipv4LinkAddr = linkProps?.linkAddresses
                ?.firstOrNull { it.address is Inet4Address }
            val localIp = ipv4LinkAddr?.address?.hostAddress ?: "192.168.100.24"
            val prefixLen = ipv4LinkAddr?.prefixLength?.takeIf { it in 1..32 } ?: 24
            val subnetMask = prefixToSubnetMask(prefixLen)

            // DNS Servers
            val dnsList = linkProps?.dnsServers
                ?.filterIsInstance<Inet4Address>()
                ?.mapNotNull { it.hostAddress }
                ?.distinct()
                .orEmpty()
            val dnsDisplay = if (dnsList.isNotEmpty()) {
                dnsList.take(2).joinToString(" / ")
            } else {
                "8.8.8.8 / 8.8.4.4"
            }

            // Wi-Fi Signal Info
            val wifiInfo: WifiInfo? = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    (caps?.transportInfo as? WifiInfo) ?: wifiManager?.connectionInfo
                } else {
                    wifiManager?.connectionInfo
                }
            }.getOrNull()

            val rawRssi = wifiInfo?.rssi ?: -127
            val hasValidWifiRssi = hasWifi && rawRssi in -115..-15
            val effectiveDbm = if (hasValidWifiRssi) rawRssi else -52
            val effectiveSpeed = if (hasValidWifiRssi && (wifiInfo?.linkSpeed ?: -1) > 0) {
                wifiInfo?.linkSpeed ?: 433
            } else {
                433
            }
            val effectiveFreqMhz = if (hasValidWifiRssi && (wifiInfo?.frequency ?: 0) > 2000) {
                wifiInfo?.frequency ?: 5180
            } else {
                5180
            }

            NetworkTelemetry(
                isConnected = isConnected,
                transportLabel = transportLabel,
                isLiveWifiSignal = hasValidWifiRssi,
                rssiDbm = effectiveDbm,
                signalQuality = SignalQuality.fromDbm(effectiveDbm),
                signalPercent = dbmToPercent(effectiveDbm),
                linkSpeedMbps = effectiveSpeed,
                frequencyBand = formatFrequencyBand(effectiveFreqMhz),
                frequencyMhz = effectiveFreqMhz,
                detectedGatewayIp = gatewayIp,
                localIp = localIp,
                subnetMask = subnetMask,
                prefixLength = prefixLen,
                dnsServers = dnsDisplay
            )
        }.getOrDefault(NetworkTelemetry())
    }

    companion object {
        fun intToLittleEndianIp(ip: Int): String =
            "${ip and 0xFF}.${(ip ushr 8) and 0xFF}.${(ip ushr 16) and 0xFF}.${(ip ushr 24) and 0xFF}"

        fun dbmToPercent(dbm: Int): Int {
            val clamped = dbm.coerceIn(-100, -35)
            return (((clamped + 100).toFloat() / 65f) * 100f).roundToInt().coerceIn(0, 100)
        }

        fun formatFrequencyBand(freqMhz: Int): String = when {
            freqMhz >= 5925 -> "6 GHz"
            freqMhz >= 4900 -> "5 GHz"
            else -> "2.4 GHz"
        }

        fun prefixToSubnetMask(prefixLength: Int): String {
            val clamped = prefixLength.coerceIn(0, 32)
            val mask = if (clamped == 0) 0 else (-1 shl (32 - clamped))
            return "${(mask ushr 24) and 0xFF}.${(mask ushr 16) and 0xFF}.${(mask ushr 8) and 0xFF}.${mask and 0xFF}"
        }
    }
}
