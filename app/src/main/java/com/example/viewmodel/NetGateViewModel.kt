package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConnectedDevicesScanner
import com.example.data.GatewayPreferencesRepository
import com.example.data.NetworkDiagnosticsService
import com.example.data.NetworkTelemetryProvider
import com.example.data.RouterDirectoryRepository
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AsaanSettingType
import com.example.model.ConnectedDevice
import com.example.model.DnsLookupResult
import com.example.model.NetworkTelemetry
import com.example.model.PingResult
import com.example.model.PortCheckItem
import com.example.model.RouterDefaultCredential
import com.example.model.SignalQuality
import com.example.model.SubnetInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NetGateUiState(
    val language: AppLanguage = AppLanguage.EN,
    val activeTab: AppTab = AppTab.DASHBOARD,
    val isOnline: Boolean = true,
    val isCheckingInternet: Boolean = false,
    val telemetry: NetworkTelemetry = NetworkTelemetry(),
    val customGatewayOverride: String? = null,
    val simulatedDbmOverride: Int? = null,
    val portalUrl: String = "http://${NetworkTelemetry.DEFAULT_GATEWAY_IP}",
    val portalUrlInput: String = "http://${NetworkTelemetry.DEFAULT_GATEWAY_IP}",
    val portalReloadCounter: Int = 0,
    // Asaan Router Settings Guide Modal
    val activeGuideType: AsaanSettingType? = null,
    val selectedGuideBrandId: String = "tplink",
    // Connected Devices Scanner
    val connectedDevices: List<ConnectedDevice> = emptyList(),
    val isScanningDevices: Boolean = false,
    val scanProgress: Float = 0f,
    val hasScannedDevices: Boolean = false,
    // Diagnostics Tools
    val pingTarget: String = NetworkTelemetry.DEFAULT_GATEWAY_IP,
    val pingResult: PingResult? = null,
    val isPinging: Boolean = false,
    val portScanTarget: String = NetworkTelemetry.DEFAULT_GATEWAY_IP,
    val portResults: List<PortCheckItem> = emptyList(),
    val isScanningPorts: Boolean = false,
    val dnsQuery: String = "google.com",
    val dnsResult: DnsLookupResult? = null,
    val isResolvingDns: Boolean = false,
    val subnetIpInput: String = "192.168.100.1",
    val subnetCidr: Int = 24,
    val subnetInfo: SubnetInfo? = null,
    // Passwords & Directory
    val generatedPassword: String = "",
    val passwordLength: Int = 16,
    val includeUpper: Boolean = true,
    val includeLower: Boolean = true,
    val includeDigits: Boolean = true,
    val includeSymbols: Boolean = true,
    val directorySearchQuery: String = "",
    val routerDirectory: List<RouterDefaultCredential> = RouterDirectoryRepository.defaultCredentials
) {
    val effectiveGatewayIp: String
        get() = customGatewayOverride?.takeIf { it.isNotBlank() } ?: telemetry.detectedGatewayIp

    val effectiveDbm: Int
        get() = simulatedDbmOverride ?: telemetry.rssiDbm

    val effectiveSignalQuality: SignalQuality
        get() = SignalQuality.fromDbm(effectiveDbm)

    val effectiveSignalPercent: Int
        get() = NetworkTelemetryProvider.dbmToPercent(effectiveDbm)

    val filteredRouters: List<RouterDefaultCredential>
        get() {
            val q = directorySearchQuery.trim().lowercase()
            if (q.isEmpty()) return routerDirectory
            return routerDirectory.filter {
                it.brand.lowercase().contains(q) ||
                    it.commonModels.lowercase().contains(q) ||
                    it.gatewayUrl.lowercase().contains(q)
            }
        }
}

class NetGateViewModel(application: Application) : AndroidViewModel(application) {

    private val telemetryProvider = NetworkTelemetryProvider(application)
    private val preferencesRepo = GatewayPreferencesRepository(application)
    private val diagnosticsService = NetworkDiagnosticsService()
    private val devicesScanner = ConnectedDevicesScanner(application)

    private val _uiState = MutableStateFlow(
        NetGateUiState(
            generatedPassword = RouterDirectoryRepository.generatePassphrase(
                length = 16,
                includeUpper = true,
                includeLower = true,
                includeDigits = true,
                includeSymbols = true
            ),
            subnetInfo = diagnosticsService.calculateSubnet("192.168.100.1", 24)
        )
    )
    val uiState: StateFlow<NetGateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepo.languageFlow.collect { savedLang ->
                _uiState.update { it.copy(language = savedLang) }
            }
        }

        viewModelScope.launch {
            telemetryProvider.observeInternetAvailability().collect { online ->
                _uiState.update { it.copy(isOnline = online, isCheckingInternet = false) }
            }
        }

        viewModelScope.launch {
            telemetryProvider.observeTelemetry().collect { liveTelemetry ->
                _uiState.update { current ->
                    val effectiveGw = current.customGatewayOverride ?: liveTelemetry.detectedGatewayIp
                    val shouldSyncTools = current.pingTarget == NetworkTelemetry.DEFAULT_GATEWAY_IP &&
                        current.pingResult == null
                    current.copy(
                        telemetry = liveTelemetry,
                        pingTarget = if (shouldSyncTools) effectiveGw else current.pingTarget,
                        portScanTarget = if (shouldSyncTools) effectiveGw else current.portScanTarget,
                        subnetIpInput = if (shouldSyncTools) effectiveGw else current.subnetIpInput,
                        subnetInfo = if (shouldSyncTools) {
                            diagnosticsService.calculateSubnet(effectiveGw, current.subnetCidr)
                        } else {
                            current.subnetInfo
                        }
                    )
                }
            }
        }

        viewModelScope.launch {
            preferencesRepo.customGatewayIpFlow.collect { savedIp ->
                _uiState.update { current ->
                    val cleanIp = savedIp?.takeIf { it.isNotBlank() }
                    val effectiveGw = cleanIp ?: current.telemetry.detectedGatewayIp
                    val normalizedUrl = normalizePortalUrl(effectiveGw)
                    current.copy(
                        customGatewayOverride = cleanIp,
                        portalUrl = normalizedUrl,
                        portalUrlInput = normalizedUrl,
                        pingTarget = effectiveGw,
                        portScanTarget = effectiveGw
                    )
                }
            }
        }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.EN) {
            AppLanguage.ROMAN_URDU
        } else {
            AppLanguage.EN
        }
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch {
            preferencesRepo.saveLanguage(next)
        }
    }

    fun recheckInternet() {
        if (_uiState.value.isCheckingInternet) return
        _uiState.update { it.copy(isCheckingInternet = true) }
        viewModelScope.launch {
            val online = telemetryProvider.verifyActiveInternet()
            val fresh = telemetryProvider.readCurrentTelemetry()
            _uiState.update {
                it.copy(
                    isOnline = online,
                    isCheckingInternet = false,
                    telemetry = fresh
                )
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun refreshTelemetry() {
        val fresh = telemetryProvider.readCurrentTelemetry()
        _uiState.update { current ->
            current.copy(
                telemetry = fresh,
                simulatedDbmOverride = null
            )
        }
    }

    fun updateSimulatedSignal(dbm: Int) {
        _uiState.update { it.copy(simulatedDbmOverride = dbm.coerceIn(-95, -35)) }
    }

    fun resetSimulatedSignal() {
        _uiState.update { it.copy(simulatedDbmOverride = null) }
    }

    fun saveCustomGatewayIp(rawInput: String) {
        val sanitized = rawInput.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
        viewModelScope.launch {
            preferencesRepo.saveCustomGatewayIp(sanitized.ifBlank { null })
            val targetIp = sanitized.ifBlank { _uiState.value.telemetry.detectedGatewayIp }
            val url = normalizePortalUrl(targetIp)
            _uiState.update {
                it.copy(
                    customGatewayOverride = sanitized.ifBlank { null },
                    portalUrl = url,
                    portalUrlInput = url,
                    pingTarget = targetIp,
                    portScanTarget = targetIp
                )
            }
        }
    }

    fun openRouterAdminFromDashboard() {
        val gwUrl = normalizePortalUrl(_uiState.value.effectiveGatewayIp)
        _uiState.update {
            it.copy(
                activeTab = AppTab.ROUTER_LOGIN,
                portalUrl = gwUrl,
                portalUrlInput = gwUrl,
                portalReloadCounter = it.portalReloadCounter + 1
            )
        }
    }

    fun updatePortalUrlInput(value: String) {
        _uiState.update { it.copy(portalUrlInput = value) }
    }

    fun loadPortalUrl(rawUrl: String, switchToTab: Boolean = false) {
        val normalized = normalizePortalUrl(rawUrl)
        viewModelScope.launch {
            preferencesRepo.saveLastPortalUrl(normalized)
        }
        _uiState.update {
            it.copy(
                activeTab = if (switchToTab) AppTab.ROUTER_LOGIN else it.activeTab,
                portalUrl = normalized,
                portalUrlInput = normalized,
                portalReloadCounter = it.portalReloadCounter + 1
            )
        }
    }

    // --- Asaan Router Settings Guides ---

    fun openAsaanGuide(type: AsaanSettingType) {
        _uiState.update { it.copy(activeGuideType = type) }
    }

    fun closeAsaanGuide() {
        _uiState.update { it.copy(activeGuideType = null) }
    }

    fun selectGuideBrand(brandId: String) {
        _uiState.update { it.copy(selectedGuideBrandId = brandId) }
    }

    // --- Connected Devices Scanner ---

    fun scanConnectedDevices(privateMacLabel: String) {
        if (_uiState.value.isScanningDevices) return
        val localIp = _uiState.value.telemetry.localIp
        val gatewayIp = _uiState.value.effectiveGatewayIp
        _uiState.update { it.copy(isScanningDevices = true, scanProgress = 0.02f) }

        viewModelScope.launch {
            val found = devicesScanner.scanSubnet(
                localIp = localIp,
                gatewayIp = gatewayIp,
                privateMacLabel = privateMacLabel,
                onProgress = { p ->
                    _uiState.update { it.copy(scanProgress = p) }
                }
            )
            _uiState.update {
                it.copy(
                    connectedDevices = found,
                    isScanningDevices = false,
                    scanProgress = 1f,
                    hasScannedDevices = true
                )
            }
        }
    }

    fun toggleDeviceBlockedMark(ipAddress: String) {
        _uiState.update { state ->
            state.copy(
                connectedDevices = state.connectedDevices.map { device ->
                    if (device.ipAddress == ipAddress) {
                        device.copy(isBlockedMarked = !device.isBlockedMarked)
                    } else {
                        device
                    }
                }
            )
        }
    }

    // --- Tools Actions ---

    fun updatePingTarget(target: String) {
        _uiState.update { it.copy(pingTarget = target) }
    }

    fun runPingTest() {
        if (_uiState.value.isPinging) return
        val target = _uiState.value.pingTarget.ifBlank { _uiState.value.effectiveGatewayIp }
        _uiState.update { it.copy(isPinging = true) }
        viewModelScope.launch {
            val result = diagnosticsService.runPing(target, count = 4)
            _uiState.update {
                it.copy(
                    isPinging = false,
                    pingResult = result
                )
            }
        }
    }

    fun updatePortScanTarget(target: String) {
        _uiState.update { it.copy(portScanTarget = target) }
    }

    fun runPortScan() {
        if (_uiState.value.isScanningPorts) return
        val target = _uiState.value.portScanTarget.ifBlank { _uiState.value.effectiveGatewayIp }
        _uiState.update { it.copy(isScanningPorts = true) }
        viewModelScope.launch {
            val results = diagnosticsService.checkCommonRouterPorts(target)
            _uiState.update {
                it.copy(
                    isScanningPorts = false,
                    portResults = results
                )
            }
        }
    }

    fun updateDnsQuery(query: String) {
        _uiState.update { it.copy(dnsQuery = query) }
    }

    fun runDnsLookup() {
        if (_uiState.value.isResolvingDns) return
        val query = _uiState.value.dnsQuery
        _uiState.update { it.copy(isResolvingDns = true) }
        viewModelScope.launch {
            val result = diagnosticsService.resolveDns(query)
            _uiState.update { it.copy(isResolvingDns = false, dnsResult = result) }
        }
    }

    fun updateSubnetCalculation(ip: String, cidr: Int) {
        val computed = diagnosticsService.calculateSubnet(ip, cidr)
        _uiState.update {
            it.copy(
                subnetIpInput = ip,
                subnetCidr = cidr.coerceIn(8, 30),
                subnetInfo = computed ?: it.subnetInfo
            )
        }
    }

    // --- Passwords & Directory Actions ---

    fun updatePasswordOptions(
        length: Int = _uiState.value.passwordLength,
        upper: Boolean = _uiState.value.includeUpper,
        lower: Boolean = _uiState.value.includeLower,
        digits: Boolean = _uiState.value.includeDigits,
        symbols: Boolean = _uiState.value.includeSymbols
    ) {
        val safeUpper = if (!upper && !lower && !digits && !symbols) true else upper
        val newPass = RouterDirectoryRepository.generatePassphrase(
            length = length,
            includeUpper = safeUpper,
            includeLower = lower,
            includeDigits = digits,
            includeSymbols = symbols
        )
        _uiState.update {
            it.copy(
                passwordLength = length.coerceIn(8, 64),
                includeUpper = safeUpper,
                includeLower = lower,
                includeDigits = digits,
                includeSymbols = symbols,
                generatedPassword = newPass
            )
        }
    }

    fun regeneratePassword() {
        val s = _uiState.value
        val newPass = RouterDirectoryRepository.generatePassphrase(
            length = s.passwordLength,
            includeUpper = s.includeUpper,
            includeLower = s.includeLower,
            includeDigits = s.includeDigits,
            includeSymbols = s.includeSymbols
        )
        _uiState.update { it.copy(generatedPassword = newPass) }
    }

    fun updateDirectorySearch(query: String) {
        _uiState.update { it.copy(directorySearchQuery = query) }
    }

    companion object {
        fun normalizePortalUrl(raw: String): String {
            val trimmed = raw.trim().ifBlank { NetworkTelemetry.DEFAULT_GATEWAY_IP }
            return if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                trimmed
            } else {
                "http://$trimmed"
            }
        }

        fun isValidGatewayInput(input: String): Boolean {
            val clean = input.trim()
                .removePrefix("http://")
                .removePrefix("https://")
                .substringBefore("/")
            if (clean.isBlank()) return false
            val ipv4Regex = Regex("^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$")
            val hostRegex = Regex("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")
            return ipv4Regex.matches(clean) || hostRegex.matches(clean)
        }
    }
}
