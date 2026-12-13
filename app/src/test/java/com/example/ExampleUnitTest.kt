package com.example

import com.example.data.ConnectedDevicesScanner
import com.example.data.NetworkDiagnosticsService
import com.example.data.NetworkTelemetryProvider
import com.example.data.RouterDirectoryRepository
import com.example.model.SignalQuality
import com.example.viewmodel.NetGateViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetGateCoreUnitTest {

    @Test
    fun `subnet calculation computes accurate IPv4 mask and range`() {
        val service = NetworkDiagnosticsService()
        val info = service.calculateSubnet("192.168.100.42", 24)
        assertNotNull(info)
        assertEquals("255.255.255.0", info?.subnetMask)
        assertEquals("192.168.100.0", info?.networkAddress)
        assertEquals("192.168.100.255", info?.broadcastAddress)
        assertEquals("192.168.100.1", info?.firstUsableHost)
        assertEquals("192.168.100.254", info?.lastUsableHost)
        assertEquals(254L, info?.usableHostCount)
    }

    @Test
    fun `gateway validation accepts IPv4 and global router domains`() {
        assertTrue(NetGateViewModel.isValidGatewayInput("192.168.100.1"))
        assertTrue(NetGateViewModel.isValidGatewayInput("http://192.168.178.1"))
        assertTrue(NetGateViewModel.isValidGatewayInput("tplinkwifi.net"))
        assertTrue(NetGateViewModel.isValidGatewayInput("fritz.box"))
        assertFalse(NetGateViewModel.isValidGatewayInput("999.999.1.1"))
        assertFalse(NetGateViewModel.isValidGatewayInput(""))
    }

    @Test
    fun `OUI lookup and private MAC detection identify vendors and randomized phones`() {
        assertEquals("Apple", ConnectedDevicesScanner.lookupMacVendor("A4:83:E7:11:22:33"))
        assertEquals("TP-Link", ConnectedDevicesScanner.lookupMacVendor("14:CC:20:AA:BB:CC"))
        assertEquals("Infinix", ConnectedDevicesScanner.lookupMacVendor("10:2A:B3:01:02:03"))
        assertTrue(ConnectedDevicesScanner.isLocallyAdministeredMac("DA:A1:19:00:11:22"))
        assertFalse(ConnectedDevicesScanner.isLocallyAdministeredMac("A4:83:E7:11:22:33"))
    }

    @Test
    fun `little endian dhcp gateway formatting and signal quality thresholds`() {
        // 192.168.100.1 in little-endian int: (1 shl 24) | (100 shl 16) | (168 shl 8) | 192
        val littleEndianGateway = (1 shl 24) or (100 shl 16) or (168 shl 8) or 192
        assertEquals("192.168.100.1", NetworkTelemetryProvider.intToLittleEndianIp(littleEndianGateway))
        assertEquals(SignalQuality.EXCELLENT, SignalQuality.fromDbm(-50))
        assertEquals(SignalQuality.GOOD, SignalQuality.fromDbm(-62))
        assertEquals(SignalQuality.FAIR, SignalQuality.fromDbm(-74))
        assertEquals(SignalQuality.WEAK, SignalQuality.fromDbm(-86))
    }

    @Test
    fun `passphrase generator produces requested length`() {
        val pass = RouterDirectoryRepository.generatePassphrase(
            length = 20,
            includeUpper = true,
            includeLower = true,
            includeDigits = true,
            includeSymbols = true
        )
        assertEquals(20, pass.length)
    }
}
