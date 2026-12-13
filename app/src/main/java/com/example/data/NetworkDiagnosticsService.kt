package com.example.data

import com.example.model.DnsLookupResult
import com.example.model.PingResult
import com.example.model.PingSample
import com.example.model.PortCheckItem
import com.example.model.SubnetInfo
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class NetworkDiagnosticsService {

    suspend fun runPing(host: String, count: Int = 4): PingResult = withContext(Dispatchers.IO) {
        val cleanHost = host.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
            .substringBefore(":")

        val samples = mutableListOf<PingSample>()
        for (seq in 1..count) {
            val latency = measureHostLatency(cleanHost)
            samples.add(
                PingSample(
                    sequence = seq,
                    latencyMs = latency,
                    success = latency != null
                )
            )
            if (seq < count) delay(180)
        }

        val successful = samples.mapNotNull { it.latencyMs }
        val loss = (((count - successful.size).toFloat() / count.toFloat()) * 100f).toInt()
        PingResult(
            host = cleanHost,
            samples = samples,
            avgMs = if (successful.isNotEmpty()) successful.average().toLong() else null,
            minMs = successful.minOrNull(),
            maxMs = successful.maxOrNull(),
            packetLossPercent = loss
        )
    }

    private fun measureHostLatency(host: String): Long? {
        if (host.isBlank()) return null
        val startNanos = System.nanoTime()
        val probePorts = listOf(80, 443, 53)
        for (port in probePorts) {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 1200)
                    return max(1L, (System.nanoTime() - startNanos) / 1_000_000L)
                }
            } catch (_: Exception) {
                // Continue trying next diagnostic probe
            }
        }
        return try {
            val reachable = InetAddress.getByName(host).isReachable(1200)
            if (reachable) {
                max(1L, (System.nanoTime() - startNanos) / 1_000_000L)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun checkCommonRouterPorts(host: String): List<PortCheckItem> = withContext(Dispatchers.IO) {
        val cleanHost = host.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
            .substringBefore(":")

        data class PortTarget(val port: Int, val name: String, val descEn: String, val descUr: String)

        val targets = listOf(
            PortTarget(80, "HTTP", "Standard Router Web Console", "Aam Router Admin Page"),
            PortTarget(443, "HTTPS", "Encrypted Admin Portal", "Secure Encrypted Admin Portal"),
            PortTarget(53, "DNS", "Local DNS Resolver", "Local DNS Server"),
            PortTarget(22, "SSH", "Secure Shell Management", "SSH Management Port"),
            PortTarget(8080, "HTTP-Alt", "Alternate Admin Interface", "Mutabadil Admin Port")
        )

        coroutineScope {
            targets.map { target ->
                async {
                    val start = System.nanoTime()
                    val isOpen = try {
                        Socket().use { socket ->
                            socket.connect(InetSocketAddress(cleanHost, target.port), 650)
                        }
                        true
                    } catch (_: Exception) {
                        false
                    }
                    val elapsed = max(1L, (System.nanoTime() - start) / 1_000_000L)
                    PortCheckItem(
                        port = target.port,
                        serviceName = target.name,
                        descriptionEn = target.descEn,
                        descriptionUr = target.descUr,
                        isOpen = isOpen,
                        latencyMs = if (isOpen) elapsed else null
                    )
                }
            }.awaitAll()
        }
    }

    suspend fun resolveDns(hostname: String): DnsLookupResult = withContext(Dispatchers.IO) {
        val clean = hostname.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
        if (clean.isBlank()) {
            return@withContext DnsLookupResult(hostname = "", error = "Enter a domain name to resolve.")
        }
        val start = System.nanoTime()
        return@withContext try {
            val resolved = InetAddress.getAllByName(clean)
                .mapNotNull { it.hostAddress }
                .distinct()
            val elapsed = max(1L, (System.nanoTime() - start) / 1_000_000L)
            DnsLookupResult(
                hostname = clean,
                addresses = resolved,
                durationMs = elapsed
            )
        } catch (e: Exception) {
            DnsLookupResult(
                hostname = clean,
                error = e.localizedMessage ?: "Unable to resolve host"
            )
        }
    }

    fun calculateSubnet(ipString: String, cidr: Int): SubnetInfo? {
        val cleanCidr = cidr.coerceIn(8, 30)
        val ipInt = parseIpv4ToInt(ipString.trim()) ?: return null
        val maskInt = if (cleanCidr == 0) 0 else (-1 shl (32 - cleanCidr))
        val networkInt = ipInt and maskInt
        val broadcastInt = networkInt or maskInt.inv()
        val firstHostInt = networkInt + 1
        val lastHostInt = broadcastInt - 1
        val totalUsable = max(0L, (1L shl (32 - cleanCidr)) - 2L)

        return SubnetInfo(
            inputIp = intToIpv4(ipInt),
            cidr = cleanCidr,
            subnetMask = intToIpv4(maskInt),
            networkAddress = intToIpv4(networkInt),
            broadcastAddress = intToIpv4(broadcastInt),
            firstUsableHost = intToIpv4(firstHostInt),
            lastUsableHost = intToIpv4(lastHostInt),
            usableHostCount = totalUsable
        )
    }

    private fun parseIpv4ToInt(ip: String): Int? {
        val parts = ip.split(".")
        if (parts.size != 4) return null
        var result = 0
        for (part in parts) {
            val octet = part.toIntOrNull() ?: return null
            if (octet !in 0..255) return null
            result = (result shl 8) or octet
        }
        return result
    }

    private fun intToIpv4(value: Int): String =
        "${(value ushr 24) and 0xFF}.${(value ushr 16) and 0xFF}.${(value ushr 8) and 0xFF}.${value and 0xFF}"
}
