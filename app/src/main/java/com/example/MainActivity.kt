package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.AsaanSettingType
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.EasyRouterSettingsBottomSheet
import com.example.ui.components.OfflineGuardOverlay
import com.example.ui.components.WifiPermissionDisclosureDialog
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PasswordsScreen
import com.example.ui.screens.RouterLoginScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NetGateRouterTheme
import com.example.ui.theme.RoseWeak
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.viewmodel.NetGateViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            NetGateRouterTheme {
                NetGateApp()
            }
        }
    }
}

private data class NavTabItem(
    val tab: AppTab,
    val labelSelector: (AppStrings) -> String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavTabItem(
        tab = AppTab.DASHBOARD,
        labelSelector = { it.tabDashboard },
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_tab_dashboard"
    ),
    NavTabItem(
        tab = AppTab.ROUTER_LOGIN,
        labelSelector = { it.tabRouterLogin },
        selectedIcon = Icons.Rounded.Router,
        unselectedIcon = Icons.Outlined.Router,
        testTag = "nav_tab_router_login"
    ),
    NavTabItem(
        tab = AppTab.TOOLS,
        labelSelector = { it.tabTools },
        selectedIcon = Icons.Rounded.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tab_tools"
    ),
    NavTabItem(
        tab = AppTab.PASSWORDS,
        labelSelector = { it.tabPasswords },
        selectedIcon = Icons.Rounded.VpnKey,
        unselectedIcon = Icons.Outlined.VpnKey,
        testTag = "nav_tab_passwords"
    )
)

@Composable
fun NetGateApp(
    viewModel: NetGateViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val appStrings = remember(uiState.language) { stringsFor(uiState.language) }

    val requiredWifiPermissions = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    var hasWifiPermission by remember {
        mutableStateOf(
            requiredWifiPermissions.any { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            }
        )
    }
    var showPermissionDisclosure by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.any { it }
        hasWifiPermission = granted
        if (granted) {
            viewModel.refreshTelemetry()
        }
    }

    fun showMessage(msg: String) {
        coroutineScope.launch {
            runCatching {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    fun copyToClipboard(label: String, value: String) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
            showMessage(String.format(appStrings.copiedTemplate, label))
        }
    }

    BackHandler(enabled = uiState.activeTab != AppTab.DASHBOARD && uiState.isOnline) {
        viewModel.selectTab(AppTab.DASHBOARD)
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        AmbientNavyBackdrop {
            Box(modifier = Modifier.fillMaxSize()) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 720.dp

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            NetGateTopBar(
                                isOnline = uiState.isOnline,
                                currentLanguage = uiState.language,
                                onToggleLanguage = viewModel::toggleLanguage
                            )
                        },
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = DeepSlateSurface.copy(alpha = 0.96f),
                                    contentColor = TextPrimary,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    navItems.forEach { item ->
                                        val selected = uiState.activeTab == item.tab
                                        val labelText = item.labelSelector(appStrings)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = labelText
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = labelText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = CyanPrimary,
                                                selectedTextColor = CyanPrimary,
                                                indicatorColor = CyanPrimary.copy(alpha = 0.18f),
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted
                                            ),
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = DeepSlateSurface.copy(alpha = 0.94f),
                                    contentColor = TextPrimary,
                                    modifier = Modifier.fillMaxHeight()
                                ) {
                                    navItems.forEach { item ->
                                        val selected = uiState.activeTab == item.tab
                                        val labelText = item.labelSelector(appStrings)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(item.tab) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = labelText
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = labelText,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = CyanPrimary,
                                                selectedTextColor = CyanPrimary,
                                                indicatorColor = SlateCard,
                                                unselectedIconColor = TextMuted,
                                                unselectedTextColor = TextMuted
                                            ),
                                            modifier = Modifier.testTag(item.testTag)
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 900.dp)
                                        .fillMaxSize()
                                ) {
                                    when (uiState.activeTab) {
                                        AppTab.DASHBOARD -> DashboardScreen(
                                            uiState = uiState,
                                            hasWifiPermission = hasWifiPermission,
                                            onRequestWifiPermission = { showPermissionDisclosure = true },
                                            onRefreshTelemetry = viewModel::refreshTelemetry,
                                            onUpdateSimulatedSignal = viewModel::updateSimulatedSignal,
                                            onResetSimulatedSignal = viewModel::resetSimulatedSignal,
                                            onSaveGatewayIp = viewModel::saveCustomGatewayIp,
                                            onOpenRouterAdminPanel = viewModel::openRouterAdminFromDashboard,
                                            onOpenAsaanGuide = viewModel::openAsaanGuide,
                                            onCopyValue = ::copyToClipboard
                                        )

                                        AppTab.ROUTER_LOGIN -> RouterLoginScreen(
                                            uiState = uiState,
                                            onUrlInputChange = viewModel::updatePortalUrlInput,
                                            onLoadPortalUrl = { url -> viewModel.loadPortalUrl(url, switchToTab = false) },
                                            onOpenFloatingGuide = {
                                                viewModel.openAsaanGuide(AsaanSettingType.WIFI_PASSWORD)
                                            },
                                            onShowMessage = ::showMessage
                                        )

                                        AppTab.TOOLS -> ToolsScreen(
                                            uiState = uiState,
                                            onScanDevices = viewModel::scanConnectedDevices,
                                            onBlockDeviceClick = { device ->
                                                val targetValue = device.macAddress ?: device.ipAddress
                                                runCatching {
                                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                    clipboard?.setPrimaryClip(ClipData.newPlainText("Device Address", targetValue))
                                                }
                                                viewModel.toggleDeviceBlockedMark(device.ipAddress)
                                                showMessage(String.format(appStrings.scannerBlockCopiedMsg, targetValue))
                                                viewModel.openAsaanGuide(AsaanSettingType.DEVICE_BLOCK)
                                            },
                                            onPingTargetChange = viewModel::updatePingTarget,
                                            onRunPing = viewModel::runPingTest,
                                            onPortTargetChange = viewModel::updatePortScanTarget,
                                            onRunPortScan = viewModel::runPortScan,
                                            onDnsQueryChange = viewModel::updateDnsQuery,
                                            onRunDnsLookup = viewModel::runDnsLookup,
                                            onSubnetChange = viewModel::updateSubnetCalculation,
                                            onCopyValue = ::copyToClipboard
                                        )

                                        AppTab.PASSWORDS -> PasswordsScreen(
                                            uiState = uiState,
                                            onPasswordOptionsChange = viewModel::updatePasswordOptions,
                                            onRegeneratePassword = viewModel::regeneratePassword,
                                            onSearchQueryChange = viewModel::updateDirectorySearch,
                                            onLoadPortalUrl = { url -> viewModel.loadPortalUrl(url, switchToTab = true) },
                                            onCopyValue = ::copyToClipboard
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Easy Router Settings Guide Bottom Sheet
                uiState.activeGuideType?.let { activeGuide ->
                    EasyRouterSettingsBottomSheet(
                        activeType = activeGuide,
                        selectedBrandId = uiState.selectedGuideBrandId,
                        detectedGatewayIp = uiState.effectiveGatewayIp,
                        onSelectType = viewModel::openAsaanGuide,
                        onSelectBrand = viewModel::selectGuideBrand,
                        onOpenGatewayPortal = { urlOrIp ->
                            viewModel.loadPortalUrl(urlOrIp, switchToTab = true)
                        },
                        onDismiss = viewModel::closeAsaanGuide
                    )
                }

                // Play-Compliant In-App Wi-Fi Permission Disclosure Dialog
                if (showPermissionDisclosure) {
                    WifiPermissionDisclosureDialog(
                        onAccept = {
                            showPermissionDisclosure = false
                            runCatching { permissionLauncher.launch(requiredWifiPermissions) }
                        },
                        onDismiss = { showPermissionDisclosure = false }
                    )
                }

                // Strict Online-Only Mode Overlay
                AnimatedVisibility(
                    visible = !uiState.isOnline,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    OfflineGuardOverlay(
                        isChecking = uiState.isCheckingInternet,
                        onRetry = viewModel::recheckInternet
                    )
                }
            }
        }
    }
}

@Composable
private fun NetGateTopBar(
    isOnline: Boolean,
    currentLanguage: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepSlateSurface.copy(alpha = 0.88f))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) EmeraldOnline else RoseWeak)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // 1-Tap Global Language Switcher Chip (EN | اردو)
        Surface(
            shape = RoundedCornerShape(50),
            color = SlateCard,
            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.5f)),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onToggleLanguage)
                .testTag("language_switcher_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Translate,
                    contentDescription = "Switch language",
                    tint = CyanPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "EN",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (currentLanguage == AppLanguage.EN) FontWeight.Bold else FontWeight.Normal,
                    color = if (currentLanguage == AppLanguage.EN) CyanPrimary else TextMuted
                )
                Text(
                    text = "|",
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateBorder
                )
                Text(
                    text = "اردو",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (currentLanguage == AppLanguage.ROMAN_URDU) FontWeight.Bold else FontWeight.Normal,
                    color = if (currentLanguage == AppLanguage.ROMAN_URDU) CyanPrimary else TextMuted
                )
            }
        }
    }
}
