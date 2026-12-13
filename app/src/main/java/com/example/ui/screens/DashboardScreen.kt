package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WifiLock
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AsaanSettingType
import com.example.model.NetworkTelemetry
import com.example.model.SignalQuality
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberFair
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IndigoTertiary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.RoseWeak
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.NetGateUiState
import com.example.viewmodel.NetGateViewModel
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DashboardScreen(
    uiState: NetGateUiState,
    hasWifiPermission: Boolean,
    onRequestWifiPermission: () -> Unit,
    onRefreshTelemetry: () -> Unit,
    onUpdateSimulatedSignal: (Int) -> Unit,
    onResetSimulatedSignal: () -> Unit,
    onSaveGatewayIp: (String) -> Unit,
    onOpenRouterAdminPanel: () -> Unit,
    onOpenAsaanGuide: (AsaanSettingType) -> Unit,
    onCopyValue: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showEditGatewayDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(CyanPrimary.copy(alpha = 0.25f), SkySecondary.copy(alpha = 0.10f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.dashboardTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.dashboardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            IconButton(
                onClick = onRefreshTelemetry,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("refresh_telemetry_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Refresh,
                    contentDescription = strings.refreshTelemetryDesc,
                    tint = SkySecondary
                )
            }
        }

        // Play-Compliant Runtime Wi-Fi Permission Disclosure Card (shown only if not yet granted)
        if (!hasWifiPermission) {
            GlassCard(
                contentPadding = 14.dp,
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = AmberFair,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.wifiPermissionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = strings.wifiPermissionBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    OutlinedButton(
                        onClick = onRequestWifiPermission,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("grant_wifi_permission_button")
                    ) {
                        Text(
                            text = strings.wifiPermissionGrantBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanPrimary
                        )
                    }
                }
            }
        }

        // Live Visual Wi-Fi Signal Strength Gauge Card
        SignalStrengthGaugeCard(
            dbm = uiState.effectiveDbm,
            signalPercent = uiState.effectiveSignalPercent,
            quality = uiState.effectiveSignalQuality,
            linkSpeedMbps = uiState.telemetry.linkSpeedMbps,
            frequencyBand = uiState.telemetry.frequencyBand,
            isSimulated = uiState.simulatedDbmOverride != null || !uiState.telemetry.isLiveWifiSignal,
            onSliderChange = onUpdateSimulatedSignal,
            onResetLive = onResetSimulatedSignal,
            hasResetOption = uiState.simulatedDbmOverride != null
        )

        // Prominent Primary Action Button
        Button(
            onClick = onOpenRouterAdminPanel,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("open_router_admin_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyanPrimary,
                contentColor = NavyBackground
            ),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = strings.openRouterAdminBtn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }

        // Key Network Info Cards Grid (2 columns on compact, 3 columns on wide screens)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 600.dp) 3 else 2
            val telemetry = uiState.telemetry
            val gatewayIp = uiState.effectiveGatewayIp

            val infoItems = listOf(
                NetworkCardSpec(
                    id = "connection_status",
                    title = strings.cardConnectionStatus,
                    value = telemetry.transportLabel,
                    subtitle = if (telemetry.isConnected) strings.statusActiveInterface else strings.statusCheckWifi,
                    icon = Icons.Rounded.NetworkCheck,
                    accent = if (telemetry.isConnected) EmeraldOnline else AmberFair,
                    copyable = false
                ),
                NetworkCardSpec(
                    id = "gateway_ip",
                    title = strings.cardDetectedGateway,
                    value = gatewayIp,
                    subtitle = if (uiState.customGatewayOverride != null) {
                        strings.gatewayCustomOverride
                    } else {
                        strings.gatewayAutoDetected
                    },
                    icon = Icons.Outlined.Router,
                    accent = CyanPrimary,
                    highlighted = true,
                    editable = true,
                    copyable = true
                ),
                NetworkCardSpec(
                    id = "local_ip",
                    title = strings.cardLocalIp,
                    value = telemetry.localIp,
                    subtitle = strings.localIpSubtitle,
                    icon = Icons.Outlined.Lan,
                    accent = SkySecondary,
                    copyable = true
                ),
                NetworkCardSpec(
                    id = "subnet_mask",
                    title = strings.cardSubnetMask,
                    value = telemetry.subnetMask,
                    subtitle = "CIDR /${telemetry.prefixLength}",
                    icon = Icons.Outlined.SettingsEthernet,
                    accent = SkySecondary,
                    copyable = true
                ),
                NetworkCardSpec(
                    id = "dns_servers",
                    title = strings.cardDnsServers,
                    value = telemetry.dnsServers,
                    subtitle = strings.dnsSubtitle,
                    icon = Icons.Outlined.Dns,
                    accent = CyanPrimary,
                    copyable = true
                ),
                NetworkCardSpec(
                    id = "frequency",
                    title = strings.cardFrequency,
                    value = telemetry.frequencyBand,
                    subtitle = "${telemetry.frequencyMhz} MHz • ${telemetry.linkSpeedMbps} Mbps",
                    icon = Icons.Outlined.Hub,
                    accent = EmeraldOnline,
                    copyable = false
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                infoItems.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            NetworkMetricCard(
                                spec = item,
                                editContentDescription = strings.editGatewayAction,
                                onEditClick = if (item.editable) {
                                    { showEditGatewayDialog = true }
                                } else null,
                                onCardClick = if (item.copyable) {
                                    { onCopyValue(item.title, item.value) }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Easy Router Settings (Asaan Router Settings) — 4 Quick Control Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionHeader(
                title = strings.asaanSectionTitle,
                icon = Icons.Outlined.Tune
            )
            Text(
                text = strings.asaanSectionSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            val asaanItems = listOf(
                Triple(
                    AsaanSettingType.WIFI_PASSWORD,
                    strings.asaanWifiTitle to strings.asaanWifiDesc,
                    Icons.Outlined.WifiLock to CyanPrimary
                ),
                Triple(
                    AsaanSettingType.DEVICE_BLOCK,
                    strings.asaanBlockTitle to strings.asaanBlockDesc,
                    Icons.Outlined.Block to RoseWeak
                ),
                Triple(
                    AsaanSettingType.LAN_PORTS,
                    strings.asaanLanTitle to strings.asaanLanDesc,
                    Icons.Outlined.SettingsEthernet to EmeraldOnline
                ),
                Triple(
                    AsaanSettingType.DHCP_SERVER,
                    strings.asaanDhcpTitle to strings.asaanDhcpDesc,
                    Icons.Outlined.Router to IndigoTertiary
                )
            )

            asaanItems.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { (type, texts, iconAndColor) ->
                        GlassCard(
                            onClick = { onOpenAsaanGuide(type) },
                            contentPadding = 14.dp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("asaan_card_${type.name.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(iconAndColor.second.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconAndColor.first,
                                    contentDescription = null,
                                    tint = iconAndColor.second,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = texts.first,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = texts.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${strings.asaanOpenGuide} →",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showEditGatewayDialog) {
        EditGatewayIpDialog(
            currentGatewayIp = uiState.effectiveGatewayIp,
            onDismiss = { showEditGatewayDialog = false },
            onSave = { newIp ->
                onSaveGatewayIp(newIp)
                showEditGatewayDialog = false
            },
            onResetDefault = {
                onSaveGatewayIp("")
                showEditGatewayDialog = false
            }
        )
    }
}

@Composable
private fun SignalStrengthGaugeCard(
    dbm: Int,
    signalPercent: Int,
    quality: SignalQuality,
    linkSpeedMbps: Int,
    frequencyBand: String,
    isSimulated: Boolean,
    onSliderChange: (Int) -> Unit,
    onResetLive: () -> Unit,
    hasResetOption: Boolean
) {
    val strings = LocalAppStrings.current
    val qualityLabel = when (quality) {
        SignalQuality.EXCELLENT -> strings.qualityExcellent
        SignalQuality.GOOD -> strings.qualityGood
        SignalQuality.FAIR -> strings.qualityFair
        SignalQuality.WEAK -> strings.qualityWeak
    }

    val targetColor = when (quality) {
        SignalQuality.EXCELLENT -> EmeraldOnline
        SignalQuality.GOOD -> CyanPrimary
        SignalQuality.FAIR -> AmberFair
        SignalQuality.WEAK -> RoseWeak
    }
    val accentColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(300),
        label = "signal_color"
    )
    val animatedFraction by animateFloatAsState(
        targetValue = (signalPercent / 100f).coerceIn(0.04f, 1f),
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "signal_fraction"
    )

    GlassCard(
        highlighted = true,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Speed,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.signalStrengthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }
            StatusPill(
                label = qualityLabel,
                accentColor = accentColor
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(188.dp)
                    .padding(10.dp)
            ) {
                val startAngle = 145f
                val totalSweep = 250f
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = SlateBorder.copy(alpha = 0.55f),
                    startAngle = startAngle,
                    sweepAngle = totalSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            CyanPrimary,
                            accentColor,
                            SkySecondary,
                            accentColor
                        )
                    ),
                    startAngle = startAngle,
                    sweepAngle = totalSweep * animatedFraction,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                val center = Offset(size.width / 2f, size.height / 2f)
                val outerRadius = (size.minDimension / 2f) + 2.dp.toPx()
                val innerRadius = outerRadius - 5.dp.toPx()
                for (step in 0..10) {
                    val deg = startAngle + (totalSweep * (step / 10f))
                    val rad = Math.toRadians(deg.toDouble())
                    val p1 = Offset(
                        x = center.x + (innerRadius * cos(rad)).toFloat(),
                        y = center.y + (innerRadius * sin(rad)).toFloat()
                    )
                    val p2 = Offset(
                        x = center.x + (outerRadius * cos(rad)).toFloat(),
                        y = center.y + (outerRadius * sin(rad)).toFloat()
                    )
                    drawLine(
                        color = if (step / 10f <= animatedFraction) accentColor.copy(alpha = 0.85f) else SlateBorder,
                        start = p1,
                        end = p2,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$dbm dBm",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$signalPercent% • $frequencyBand • $linkSpeedMbps Mbps",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = NavyBackground.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSimulated) strings.signalSimLabel else strings.signalLiveLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    if (hasResetOption) {
                        TextButton(
                            onClick = onResetLive,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                text = strings.resetLive,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPrimary
                            )
                        }
                    }
                }
                Slider(
                    value = dbm.toFloat(),
                    onValueChange = { onSliderChange(it.roundToInt()) },
                    valueRange = -95f..-35f,
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = SlateBorder
                    ),
                    modifier = Modifier.testTag("signal_simulator_slider")
                )
            }
        }
    }
}

private data class NetworkCardSpec(
    val id: String,
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val highlighted: Boolean = false,
    val editable: Boolean = false,
    val copyable: Boolean = false
)

@Composable
private fun NetworkMetricCard(
    spec: NetworkCardSpec,
    editContentDescription: String,
    onEditClick: (() -> Unit)?,
    onCardClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.testTag("network_card_${spec.id}"),
        highlighted = spec.highlighted,
        onClick = onCardClick,
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(spec.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = spec.accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (onEditClick != null) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("edit_gateway_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = editContentDescription,
                        tint = CyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(spec.accent)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = spec.title,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = spec.value,
            fontFamily = if (spec.id != "connection_status") JetBrainsMonoFontFamily else null,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = spec.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EditGatewayIpDialog(
    currentGatewayIp: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onResetDefault: () -> Unit
) {
    val strings = LocalAppStrings.current
    var inputText by remember { mutableStateOf(currentGatewayIp) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = strings.editGatewayTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = {
                        inputText = it
                        validationError = null
                    },
                    singleLine = true,
                    label = { Text(strings.cardDetectedGateway) },
                    placeholder = { Text(NetworkTelemetry.DEFAULT_GATEWAY_IP) },
                    isError = validationError != null,
                    supportingText = validationError?.let { msg -> { Text(msg) } },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedLabelColor = CyanPrimary,
                        cursorColor = CyanPrimary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_gateway_input")
                )

                OutlinedButton(
                    onClick = onResetDefault,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${strings.resetDefault} (${NetworkTelemetry.DEFAULT_GATEWAY_IP})",
                        color = SkySecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (NetGateViewModel.isValidGatewayInput(inputText)) {
                        onSave(inputText.trim())
                    } else {
                        validationError = strings.invalidIpError
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPrimary,
                    contentColor = NavyBackground
                ),
                modifier = Modifier.testTag("save_gateway_button")
            ) {
                Text(strings.save, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextMuted)
            }
        }
    )
}
