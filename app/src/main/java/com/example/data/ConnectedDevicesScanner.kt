package com.example.data

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Build
import com.example.model.ConnectedDevice
import com.example.model.DeviceCategory
import java.io.File
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.MulticastSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

class ConnectedDevicesScanner(private val context: Context) {

    /**
     * Fast parallel /24 subnet scan with Reverse DNS, NetBIOS (UDP 137),
     * mDNS/Bonjour (5353), SSDP/UPnP (1900), ARP cache, and OUI Vendor / Private MAC detection.
     */
    suspend fun scanSubnet(
        localIp: String,
        gatewayIp: String,
        privateMacLabel: String,
        onProgress: (Float) -> Unit
    ): List<ConnectedDevice> = withContext(Dispatchers.IO) {
        val subnetPrefix = extractSubnetPrefix(gatewayIp) ?: extractSubnetPrefix(localIp) ?: "192.168.100"

        val multicastHints = ConcurrentHashMap<String, DiscoveryHint>()
        val wifiManager = runCatching {
            context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        }.getOrNull()

        // 1. Trigger lightweight mDNS + SSDP multicast discovery burst in background
        val multicastLock = runCatching {
            wifiManager?.createMulticastLock("NetGateDiscovery")?.apply {
                setReferenceCounted(false)
                acquire()
            }
        }.getOrNull()

        try {
            coroutineScope {
                val ssdpJob = async { discoverSsdpDevices(multicastHints) }
                val mdnsJob = async { discoverMdnsDevices(multicastHints) }

                // 2. Parallel /24 host reachability scan (bounded concurrency = 32)
                val semaphore = Semaphore(32)
                val completed = AtomicInteger(0)
                val reachableHosts = (1..254).map { hostOctet ->
                    async {
                        val ip = "$subnetPrefix.$hostOctet"
                        semaphore.withPermit {
                            val latency = probeHost(ip, isPriority = (ip == gatewayIp || ip == localIp))
                            val done = completed.incrementAndGet()
                            onProgress((done / 254f).coerceIn(0f, 0.9f))
                            if (latency != null || ip == gatewayIp || ip == localIp) {
                                ip to (latency ?: 1L)
                            } else {
                                null
                            }
                        }
                    }
                }.awaitAll().filterNotNull()

                runCatching { ssdpJob.await() }
                runCatching { mdnsJob.await() }

                val arpTable = readArpTableSafely()
                onProgress(0.95f)

                // 3. Enrich every discovered host with Reverse DNS, NetBIOS (UDP 137), and OUI Vendor
                val devices = reachableHosts.map { (ip, latency) ->
                    async {
                        enrichDevice(
                            ip = ip,
                            latencyMs = latency,
                            isGateway = (ip == gatewayIp),
                            isThisDevice = (ip == localIp),
                            arpMac = arpTable[ip],
                            hint = multicastHints[ip],
                            privateMacLabel = privateMacLabel
                        )
                    }
                }.awaitAll()

                onProgress(1f)

                devices.sortedWith(
                    compareByDescending<ConnectedDevice> { it.isGateway }
                        .thenByDescending { it.isThisDevice }
                        .thenBy { ipLastOctet(it.ipAddress) }
                )
            }
        } catch (_: Exception) {
            onProgress(1f)
            emptyList()
        } finally {
            runCatching {
                if (multicastLock?.isHeld == true) multicastLock.release()
            }
        }
    }

    private fun probeHost(ip: String, isPriority: Boolean): Long? {
        val timeoutMs = if (isPriority) 380 else 220
        val start = System.nanoTime()

        // Try ICMP/TCP echo via InetAddress.isReachable first
        val icmpOk = runCatching {
            InetAddress.getByName(ip).isReachable(timeoutMs)
        }.getOrDefault(false)
        if (icmpOk) {
            return max(1L, (System.nanoTime() - start) / 1_000_000L)
        }

        // Fast TCP probes on common LAN device ports (HTTP, HTTPS, Apple/mDNS, SMB, Android ADB/Cast)
        val ports = if (isPriority) listOf(80, 443, 53, 8080) else listOf(80, 443, 62078, 8008, 445)
        for (port in ports) {
            try {
                Socket().use { s ->
                    s.connect(InetSocketAddress(ip, port), 160)
                    return max(1L, (System.nanoTime() - start) / 1_000_000L)
                }
            } catch (_: Exception) {
                // Continue probing next common port
            }
        }
        return null
    }

    private fun enrichDevice(
        ip: String,
        latencyMs: Long,
        isGateway: Boolean,
        isThisDevice: Boolean,
        arpMac: String?,
        hint: DiscoveryHint?,
        privateMacLabel: String
    ): ConnectedDevice {
        val cleanMac = arpMac?.takeIf { it != "00:00:00:00:00:00" }
        val isPrivateMac = cleanMac != null && isLocallyAdministeredMac(cleanMac)

        // Reverse DNS
        val rdns = runCatching {
            val addr = InetAddress.getByName(ip)
            val name = addr.canonicalHostName
            if (name != ip && !name.equals("localhost", ignoreCase = true)) {
                name.substringBefore(".local").substringBefore(".lan")
            } else {
                null
            }
        }.getOrNull()

        // NetBIOS UDP 137 Name Query
        val netbiosName = if (!isThisDevice) queryNetBiosName(ip) else null

        val vendorFromMac = cleanMac?.let { lookupMacVendor(it) }
        val brand = when {
            isThisDevice -> Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
            vendorFromMac != null -> vendorFromMac
            hint?.brandHint != null -> hint.brandHint
            isGateway -> "Router / Gateway"
            isPrivateMac -> "Randomized Private MAC"
            else -> inferBrandFromName(netbiosName ?: rdns ?: hint?.nameHint) ?: "LAN Device"
        }

        val resolvedName = when {
            isGateway -> listOfNotNull(
                vendorFromMac?.let { "$it Router" },
                rdns,
                "Wi-Fi Router Gateway"
            ).first()
            isThisDevice -> "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
            !netbiosName.isNullOrBlank() -> netbiosName
            !hint?.nameHint.isNullOrBlank() -> hint.nameHint
            !rdns.isNullOrBlank() -> rdns
            isPrivateMac -> privateMacLabel
            vendorFromMac != null -> "$vendorFromMac Device"
            else -> privateMacLabel
        }

        val category = classifyDevice(
            isGateway = isGateway,
            isThisDevice = isThisDevice,
            isPrivateMac = isPrivateMac,
            name = resolvedName,
            brand = brand
        )

        return ConnectedDevice(
            ipAddress = ip,
            macAddress = cleanMac,
            displayName = resolvedName,
            vendorBrand = brand,
            category = category,
            latencyMs = latencyMs,
            isGateway = isGateway,
            isThisDevice = isThisDevice,
            isPrivateMac = isPrivateMac || category == DeviceCategory.PRIVATE_MAC_PHONE
        )
    }

    /**
     * Sends an RFC 1002 NetBIOS NBSTAT wildcard query on UDP port 137 and parses the workstation name.
     */
    private fun queryNetBiosName(ip: String): String? = runCatching {
        val query = byteArrayOf(
            0x13, 0x37, // Transaction ID
            0x00, 0x00, // Flags
            0x00, 0x01, // Questions: 1
            0x00, 0x00, // Answer RRs
            0x00, 0x00, // Authority RRs
            0x00, 0x00, // Additional RRs
            0x20,       // Name length = 32
            // Encoded "*" + 15 spaces ('C','K','A','A'...)
            0x43, 0x4B, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
            0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
            0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
            0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41, 0x41,
            0x00,       // Terminator
            0x00, 0x21, // Type: NBSTAT (0x0021)
            0x00, 0x01  // Class: IN
        )
        DatagramSocket().use { socket ->
            socket.soTimeout = 200
            val address = InetAddress.getByName(ip)
            socket.send(DatagramPacket(query, query.size, address, 137))
            val buffer = ByteArray(1024)
            val response = DatagramPacket(buffer, buffer.size)
            socket.receive(response)
            if (response.length > 57) {
                val numNames = buffer[56].toInt() and 0xFF
                val offset = 57
                if (numNames > 0 && response.length >= offset + 15) {
                    val rawName = String(buffer, offset, 15, Charsets.US_ASCII).trim()
                    if (rawName.isNotBlank() && rawName.all { it.code in 32..126 }) {
                        return@runCatching rawName
                    }
                }
            }
            null
        }
    }.getOrNull()

    private fun discoverSsdpDevices(hints: ConcurrentHashMap<String, DiscoveryHint>) = runCatching {
        val mSearch = (
            "M-SEARCH * HTTP/1.1\r\n" +
                "HOST: 239.255.255.250:1900\r\n" +
                "MAN: \"ssdp:discover\"\r\n" +
                "MX: 1\r\n" +
                "ST: ssdp:all\r\n\r\n"
            ).toByteArray(Charsets.UTF_8)

        DatagramSocket().use { socket ->
            socket.soTimeout = 650
            val group = InetAddress.getByName("239.255.255.250")
            socket.send(DatagramPacket(mSearch, mSearch.size, group, 1900))
            val buf = ByteArray(2048)
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 900) {
                val packet = DatagramPacket(buf, buf.size)
                socket.receive(packet)
                val ip = packet.address.hostAddress ?: continue
                val text = String(packet.data, 0, packet.length, Charsets.UTF_8)
                val serverLine = text.lines()
                    .firstOrNull { it.startsWith("SERVER:", ignoreCase = true) }
                    ?.substringAfter(":")?.trim()
                val brand = inferBrandFromName(text)
                val name = serverLine?.substringBefore("/")?.trim()?.takeIf { it.isNotBlank() }
                if (brand != null || name != null) {
                    hints[ip] = DiscoveryHint(nameHint = name, brandHint = brand)
                }
            }
        }
    }

    private fun discoverMdnsDevices(hints: ConcurrentHashMap<String, DiscoveryHint>) = runCatching {
        // Minimal DNS-SD PTR query for _services._dns-sd._udp.local
        val mdnsQuery = byteArrayOf(
            0x00, 0x00, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
            0x09
        ) + "_services".toByteArray(Charsets.US_ASCII) +
            byteArrayOf(0x07) + "_dns-sd".toByteArray(Charsets.US_ASCII) +
            byteArrayOf(0x04) + "_udp".toByteArray(Charsets.US_ASCII) +
            byteArrayOf(0x05) + "local".toByteArray(Charsets.US_ASCII) +
            byteArrayOf(0x00, 0x00, 0x0C, 0x00, 0x01)
        MulticastSocket(5353).use { socket ->
            socket.soTimeout = 550
            val group = InetAddress.getByName("224.0.0.251")
            runCatching { socket.joinGroup(group) }
            socket.send(DatagramPacket(mdnsQuery, mdnsQuery.size, group, 5353))
            val buf = ByteArray(1500)
            val start = System.currentTimeMillis()
            while (System.currentTimeMillis() - start < 800) {
                val packet = DatagramPacket(buf, buf.size)
                socket.receive(packet)
                val ip = packet.address.hostAddress ?: continue
                val ascii = String(packet.data, 0, packet.length, Charsets.ISO_8859_1)
                val brand = inferBrandFromName(ascii)
                if (brand != null && !hints.containsKey(ip)) {
                    hints[ip] = DiscoveryHint(nameHint = "$brand Device", brandHint = brand)
                }
            }
        }
    }

    private fun readArpTableSafely(): Map<String, String> = runCatching {
        val file = File("/proc/net/arp")
        if (!file.exists() || !file.canRead()) return@runCatching emptyMap()
        val result = mutableMapOf<String, String>()
        file.bufferedReader().useLines { lines ->
            lines.drop(1).forEach { line ->
                val tokens = line.trim().split(Regex("\\s+"))
                if (tokens.size >= 4) {
                    val ip = tokens[0]
                    val mac = tokens[3].uppercase()
                    if (mac.matches(Regex("([0-9A-F]{2}:){5}[0-9A-F]{2}"))) {
                        result[ip] = mac
                    }
                }
            }
        }
        result
    }.getOrDefault(emptyMap())

    private fun classifyDevice(
        isGateway: Boolean,
        isThisDevice: Boolean,
        isPrivateMac: Boolean,
        name: String,
        brand: String
    ): DeviceCategory {
        if (isGateway) return DeviceCategory.ROUTER
        if (isThisDevice) return DeviceCategory.SMARTPHONE
        val combined = "$name $brand".lowercase()
        return when {
            combined.contains("tv") || combined.contains("bravia") || combined.contains("webos") ||
                combined.contains("tizen") || combined.contains("roku") -> DeviceCategory.SMART_TV
            combined.contains("desktop") || combined.contains("laptop") || combined.contains("macbook") ||
                combined.contains("thinkpad") || combined.contains("dell") || combined.contains("hp") ||
                combined.contains("pc") -> DeviceCategory.COMPUTER
            isPrivateMac -> DeviceCategory.PRIVATE_MAC_PHONE
            combined.contains("iphone") || combined.contains("galaxy") || combined.contains("xiaomi") ||
                combined.contains("redmi") || combined.contains("vivo") || combined.contains("oppo") ||
                combined.contains("infinix") || combined.contains("tecno") || combined.contains("realme") ||
                combined.contains("oneplus") || combined.contains("pixel") || combined.contains("phone") ->
                DeviceCategory.SMARTPHONE
            else -> DeviceCategory.IOT
        }
    }

    private fun inferBrandFromName(text: String?): String? {
        if (text.isNullOrBlank()) return null
        val t = text.lowercase()
        return when {
            t.contains("apple") || t.contains("iphone") || t.contains("ipad") || t.contains("macbook") || t.contains("airplay") -> "Apple"
            t.contains("samsung") || t.contains("galaxy") || t.contains("tizen") -> "Samsung"
            t.contains("xiaomi") || t.contains("redmi") || t.contains("poco") -> "Xiaomi"
            t.contains("vivo") -> "Vivo"
            t.contains("oppo") -> "Oppo"
            t.contains("infinix") -> "Infinix"
            t.contains("tecno") -> "Tecno"
            t.contains("realme") -> "Realme"
            t.contains("huawei") -> "Huawei"
            t.contains("oneplus") -> "OnePlus"
            t.contains("google") || t.contains("chromecast") || t.contains("pixel") -> "Google"
            t.contains("dell") -> "Dell"
            t.contains("hewlett") || t.contains("hp ") || t.contains("officejet") || t.contains("laserjet") -> "HP"
            t.contains("sony") || t.contains("bravia") -> "Sony"
            t.contains("lg ") || t.contains("webos") -> "LG"
            t.contains("tp-link") || t.contains("tplink") -> "TP-Link"
            t.contains("asus") -> "ASUS"
            t.contains("netgear") -> "Netgear"
            t.contains("fritz") -> "Fritz!Box"
            else -> null
        }
    }

    private data class DiscoveryHint(
        val nameHint: String?,
        val brandHint: String?
    )

    companion object {
        fun extractSubnetPrefix(ip: String): String? {
            val parts = ip.trim().split(".")
            if (parts.size != 4) return null
            return "${parts[0]}.${parts[1]}.${parts[2]}"
        }

        private fun ipLastOctet(ip: String): Int =
            ip.substringAfterLast(".").toIntOrNull() ?: 999

        fun isLocallyAdministeredMac(mac: String): Boolean {
            val firstByteHex = mac.trim().take(2)
            val firstByte = firstByteHex.toIntOrNull(16) ?: return false
            return (firstByte and 0x02) != 0
        }

        // Expanded global OUI prefix table (top 3 octets XX:XX:XX)
        private val ouiVendorMap = mapOf(
            // Apple
            "00:03:93" to "Apple", "00:1C:B3" to "Apple", "04:0C:CE" to "Apple",
            "18:AF:61" to "Apple", "28:CF:E9" to "Apple", "3C:15:C2" to "Apple",
            "40:33:1A" to "Apple", "58:55:CA" to "Apple", "68:5B:35" to "Apple",
            "70:56:81" to "Apple", "84:38:35" to "Apple", "A4:83:E7" to "Apple",
            "AC:BC:32" to "Apple", "BC:52:B7" to "Apple", "D0:03:4B" to "Apple",
            "F0:18:98" to "Apple",
            // Samsung
            "00:12:FB" to "Samsung", "00:16:32" to "Samsung", "08:D4:2B" to "Samsung",
            "18:22:7E" to "Samsung", "24:4B:81" to "Samsung", "34:23:BA" to "Samsung",
            "50:01:BB" to "Samsung", "68:27:37" to "Samsung", "78:47:1D" to "Samsung",
            "8C:77:12" to "Samsung", "A0:82:1F" to "Samsung", "CC:07:AB" to "Samsung",
            "E4:7C:F9" to "Samsung",
            // Xiaomi
            "04:CF:8C" to "Xiaomi", "14:F6:5A" to "Xiaomi", "28:6C:07" to "Xiaomi",
            "34:CE:00" to "Xiaomi", "50:64:2B" to "Xiaomi", "64:09:80" to "Xiaomi",
            "78:11:DC" to "Xiaomi", "8C:BE:BE" to "Xiaomi", "AC:C1:EE" to "Xiaomi",
            "F8:A4:5F" to "Xiaomi",
            // Vivo / Oppo / Realme / OnePlus
            "1C:CD:E5" to "Vivo", "30:0D:9E" to "Vivo", "7C:F9:0E" to "Vivo",
            "A4:D9:31" to "Vivo", "20:5D:47" to "Oppo", "4C:18:9A" to "Oppo",
            "88:07:4B" to "Oppo", "BC:76:5E" to "Oppo", "3C:CD:5D" to "Realme",
            "70:77:81" to "Realme", "94:65:2D" to "OnePlus", "C0:EE:FB" to "OnePlus",
            // Infinix / Tecno (Transsion)
            "10:2A:B3" to "Infinix", "40:A1:08" to "Infinix", "68:DF:DD" to "Infinix",
            "0C:9D:92" to "Tecno", "34:6B:5B" to "Tecno", "98:E7:F4" to "Tecno",
            // Huawei
            "00:E0:FC" to "Huawei", "04:FE:7F" to "Huawei", "18:C5:8A" to "Huawei",
            "24:09:95" to "Huawei", "48:46:FB" to "Huawei", "70:72:3C" to "Huawei",
            "88:28:B3" to "Huawei", "AC:E2:15" to "Huawei", "E0:24:7F" to "Huawei",
            // Google
            "3C:5A:B4" to "Google", "54:60:09" to "Google", "94:EB:2C" to "Google",
            "A4:77:33" to "Google", "F4:F5:D8" to "Google",
            // Dell / HP
            "00:14:22" to "Dell", "18:03:73" to "Dell", "5C:F9:DD" to "Dell",
            "B8:CA:3A" to "Dell", "00:1E:0B" to "HP", "3C:D9:2B" to "HP",
            "94:57:A5" to "HP", "D4:C9:EF" to "HP",
            // Sony / LG
            "00:1D:BA" to "Sony", "30:52:CB" to "Sony", "AC:9B:0A" to "Sony",
            "00:1E:75" to "LG", "38:8C:50" to "LG", "A8:23:FE" to "LG",
            // Router Vendors (TP-Link, ASUS, Netgear, D-Link, ZTE, Tenda, MikroTik, AVM Fritz)
            "14:CC:20" to "TP-Link", "50:C7:BF" to "TP-Link", "B0:4E:26" to "TP-Link",
            "C0:25:E9" to "TP-Link", "F4:F2:6D" to "TP-Link",
            "04:92:26" to "ASUS", "1C:87:2C" to "ASUS", "AC:9E:17" to "ASUS",
            "20:4E:7F" to "Netgear", "A0:40:A0" to "Netgear", "C4:04:15" to "Netgear",
            "1C:AF:F7" to "D-Link", "C8:BE:19" to "D-Link",
            "00:19:C6" to "ZTE", "48:28:2F" to "ZTE", "84:74:2A" to "ZTE",
            "C8:3A:35" to "Tenda", "D8:32:14" to "Tenda",
            "4C:5E:0C" to "MikroTik", "D4:CA:6D" to "MikroTik",
            "00:04:0E" to "Fritz!Box", "38:10:D5" to "Fritz!Box"
        )

        fun lookupMacVendor(mac: String): String? {
            val prefix = mac.trim().uppercase().take(8)
            return ouiVendorMap[prefix]
        }
    }
}
