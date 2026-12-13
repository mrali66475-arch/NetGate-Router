package com.example.model

enum class AppLanguage(val code: String, val toggleLabel: String) {
    EN("en", "EN"),
    ROMAN_URDU("ur", "اردو")
}

enum class AppTab(val route: String) {
    DASHBOARD("dashboard"),
    ROUTER_LOGIN("router_login"),
    TOOLS("tools"),
    PASSWORDS("passwords")
}

enum class SignalQuality {
    EXCELLENT,
    GOOD,
    FAIR,
    WEAK;

    companion object {
        fun fromDbm(dbm: Int): SignalQuality = when {
            dbm >= -55 -> EXCELLENT
            dbm >= -67 -> GOOD
            dbm >= -78 -> FAIR
            else -> WEAK
        }
    }
}

data class NetworkTelemetry(
    val isConnected: Boolean = true,
    val transportLabel: String = "Wi-Fi Connected",
    val isLiveWifiSignal: Boolean = false,
    val rssiDbm: Int = -52,
    val signalQuality: SignalQuality = SignalQuality.EXCELLENT,
    val signalPercent: Int = 86,
    val linkSpeedMbps: Int = 433,
    val frequencyBand: String = "5 GHz",
    val frequencyMhz: Int = 5180,
    val detectedGatewayIp: String = DEFAULT_GATEWAY_IP,
    val localIp: String = "192.168.100.24",
    val subnetMask: String = "255.255.255.0",
    val prefixLength: Int = 24,
    val dnsServers: String = "8.8.8.8 / 8.8.4.4"
) {
    companion object {
        const val DEFAULT_GATEWAY_IP = "192.168.100.1"
    }
}

enum class DeviceCategory {
    ROUTER,
    SMARTPHONE,
    PRIVATE_MAC_PHONE,
    COMPUTER,
    SMART_TV,
    IOT
}

data class ConnectedDevice(
    val ipAddress: String,
    val macAddress: String?,
    val displayName: String,
    val vendorBrand: String,
    val category: DeviceCategory,
    val latencyMs: Long?,
    val isGateway: Boolean = false,
    val isThisDevice: Boolean = false,
    val isPrivateMac: Boolean = false,
    val isBlockedMarked: Boolean = false
)

enum class AsaanSettingType {
    WIFI_PASSWORD,
    DEVICE_BLOCK,
    LAN_PORTS,
    DHCP_SERVER
}

data class RouterBrandGuide(
    val brandId: String,
    val brandName: String,
    val defaultUrl: String,
    val wifiStepsEn: List<String>,
    val wifiStepsUr: List<String>,
    val macFilterStepsEn: List<String>,
    val macFilterStepsUr: List<String>,
    val lanPortStepsEn: List<String>,
    val lanPortStepsUr: List<String>,
    val dhcpStepsEn: List<String>,
    val dhcpStepsUr: List<String>
)

data class PingSample(
    val sequence: Int,
    val latencyMs: Long?,
    val success: Boolean
)

data class PingResult(
    val host: String,
    val samples: List<PingSample> = emptyList(),
    val avgMs: Long? = null,
    val minMs: Long? = null,
    val maxMs: Long? = null,
    val packetLossPercent: Int = 0
)

data class PortCheckItem(
    val port: Int,
    val serviceName: String,
    val descriptionEn: String,
    val descriptionUr: String,
    val isOpen: Boolean?,
    val latencyMs: Long?
)

data class DnsLookupResult(
    val hostname: String,
    val addresses: List<String> = emptyList(),
    val durationMs: Long = 0L,
    val error: String? = null
)

data class SubnetInfo(
    val inputIp: String,
    val cidr: Int,
    val subnetMask: String,
    val networkAddress: String,
    val broadcastAddress: String,
    val firstUsableHost: String,
    val lastUsableHost: String,
    val usableHostCount: Long
)

data class RouterDefaultCredential(
    val id: String,
    val brand: String,
    val commonModels: String,
    val gatewayUrl: String,
    val username: String,
    val password: String,
    val setupNotesEn: String,
    val setupNotesUr: String
)
