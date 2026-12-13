package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.model.ConnectedDevice
import com.example.model.DeviceCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberFair
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.RoseWeak
import com.example.ui.theme.SkySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.NetGateUiState
import kotlin.math.roundToInt

@Composable
fun ToolsScreen(
    uiState: NetGateUiState,
    onScanDevices: (String) -> Unit,
    onBlockDeviceClick: (ConnectedDevice) -> Unit,
    onPingTargetChange: (String) -> Unit,
    onRunPing: () -> Unit,
    onPortTargetChange: (String) -> Unit,
    onRunPortScan: () -> Unit,
    onDnsQueryChange: (String) -> Unit,
    onRunDnsLookup: () -> Unit,
    onSubnetChange: (String, Int) -> Unit,
    onCopyValue: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyanPrimary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = strings.toolsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = strings.toolsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // 1. Smart Connected Devices Scanner
        GlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = strings.scannerTitle,
                icon = Icons.Outlined.Devices,
                trailing = {
                    if (uiState.hasScannedDevices) {
                        StatusPill(
                            label = "${uiState.connectedDevices.size}",
                            accentColor = EmeraldOnline
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.scannerSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onScanDevices(strings.scannerPrivateMacName) },
                enabled = !uiState.isScanningDevices,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPrimary,
                    contentColor = NavyBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("scan_devices_button")
            ) {
                if (uiState.isScanningDevices) {
                    CircularProgressIndicator(
                        color = NavyBackground,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${strings.scannerScanningBtn} ${(uiState.scanProgress * 100).roundToInt()}%",
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Radar,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.scannerRunBtn,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (uiState.isScanningDevices) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { uiState.scanProgress },
                    color = CyanPrimary,
                    trackColor = SlateBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!uiState.hasScannedDevices && !uiState.isScanningDevices) {
                Text(
                    text = strings.scannerEmptyHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else if (uiState.connectedDevices.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.connectedDevices.forEach { device ->
                        ConnectedDeviceRow(
                            device = device,
                            onBlockClick = { onBlockDeviceClick(device) }
                        )
                    }
                }
            }
        }

        // 2. Gateway & Host Ping Tool
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = strings.toolPingTitle,
                icon = Icons.Outlined.Radar
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Gateway (${uiState.effectiveGatewayIp})" to uiState.effectiveGatewayIp,
                    "Google DNS (8.8.8.8)" to "8.8.8.8",
                    "Cloudflare (1.1.1.1)" to "1.1.1.1"
                ).forEach { (label, host) ->
                    AssistChip(
                        onClick = { onPingTargetChange(host) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = SlateElevated,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.pingTarget,
                    onValueChange = onPingTargetChange,
                    singleLine = true,
                    placeholder = { Text(uiState.effectiveGatewayIp) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboardController?.hide()
                        onRunPing()
                    }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        keyboardController?.hide()
                        onRunPing()
                    },
                    enabled = !uiState.isPinging,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = NavyBackground
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("run_ping_button")
                ) {
                    if (uiState.isPinging) {
                        CircularProgressIndicator(
                            color = NavyBackground,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.isPinging) strings.toolPingRunning else strings.toolPingRun,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            uiState.pingResult?.let { result ->
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = SlateBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.samples.forEach { sample ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = SlateCard
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "#${sample.sequence}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (sample.latencyMs != null) "${sample.latencyMs}ms" else "Fail",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sample.success) EmeraldOnline else RoseWeak
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Min: ${result.minMs?.let { "${it}ms" } ?: "--"}  •  Avg: ${result.avgMs?.let { "${it}ms" } ?: "--"}  •  Max: ${result.maxMs?.let { "${it}ms" } ?: "--"}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Loss: ${result.packetLossPercent}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (result.packetLossPercent == 0) EmeraldOnline else AmberFair
                    )
                }
            }
        }

        // 3. Router Service Port Check
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = strings.toolPortTitle,
                icon = Icons.Outlined.Security
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.portScanTarget,
                    onValueChange = onPortTargetChange,
                    singleLine = true,
                    placeholder = { Text(uiState.effectiveGatewayIp) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        keyboardController?.hide()
                        onRunPortScan()
                    },
                    enabled = !uiState.isScanningPorts,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkySecondary,
                        contentColor = NavyBackground
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("run_port_scan_button")
                ) {
                    if (uiState.isScanningPorts) {
                        CircularProgressIndicator(
                            color = NavyBackground,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = strings.toolPortRun,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (uiState.portResults.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.portResults.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SlateCard.copy(alpha = 0.7f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Port ${item.port} (${item.serviceName})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (strings.language == AppLanguage.ROMAN_URDU) {
                                        item.descriptionUr
                                    } else {
                                        item.descriptionEn
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            StatusPill(
                                label = if (item.isOpen == true) {
                                    "${strings.portOpen} • ${item.latencyMs}ms"
                                } else {
                                    strings.portFiltered
                                },
                                accentColor = if (item.isOpen == true) EmeraldOnline else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // 4. DNS Resolution Lookup
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = strings.toolDnsTitle,
                icon = Icons.Outlined.Dns
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.dnsQuery,
                    onValueChange = onDnsQueryChange,
                    singleLine = true,
                    placeholder = { Text("google.com") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                        onRunDnsLookup()
                    }),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        color = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        keyboardController?.hide()
                        onRunDnsLookup()
                    },
                    enabled = !uiState.isResolvingDns,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = NavyBackground
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("run_dns_button")
                ) {
                    Text(
                        text = strings.toolDnsRun,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            uiState.dnsResult?.let { dns ->
                Spacer(modifier = Modifier.height(12.dp))
                if (dns.error != null) {
                    Text(
                        text = dns.error,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseWeak
                    )
                } else {
                    Text(
                        text = "Resolved ${dns.addresses.size} record(s) in ${dns.durationMs}ms:",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldOnline
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    dns.addresses.forEach { addr ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(SlateCard.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = addr,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                            IconButton(
                                onClick = { onCopyValue("IP Address", addr) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy IP address",
                                    tint = SkySecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. IPv4 Subnet Calculator
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(
                title = strings.toolSubnetTitle,
                icon = Icons.Outlined.Calculate,
                trailing = {
                    StatusPill(
                        label = "/${uiState.subnetCidr}",
                        accentColor = CyanPrimary,
                        showDot = false
                    )
                }
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.subnetIpInput,
                onValueChange = { onSubnetChange(it, uiState.subnetCidr) },
                singleLine = true,
                label = { Text("IPv4 Address") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Lan,
                        contentDescription = null,
                        tint = SkySecondary
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    color = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    unfocusedBorderColor = SlateBorder,
                    focusedLabelColor = CyanPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "CIDR /${uiState.subnetCidr}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Slider(
                value = uiState.subnetCidr.toFloat(),
                onValueChange = { onSubnetChange(uiState.subnetIpInput, it.roundToInt()) },
                valueRange = 8f..30f,
                steps = 21,
                colors = SliderDefaults.colors(
                    thumbColor = CyanPrimary,
                    activeTrackColor = CyanPrimary,
                    inactiveTrackColor = SlateBorder
                )
            )

            uiState.subnetInfo?.let { info ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateCard.copy(alpha = 0.7f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubnetRow("Subnet Mask", info.subnetMask)
                    SubnetRow("Network ID", info.networkAddress)
                    SubnetRow("Broadcast", info.broadcastAddress)
                    SubnetRow("Usable Range", "${info.firstUsableHost} - ${info.lastUsableHost}")
                    SubnetRow("Usable Hosts", info.usableHostCount.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ConnectedDeviceRow(
    device: ConnectedDevice,
    onBlockClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val icon: ImageVector = when (device.category) {
        DeviceCategory.ROUTER -> Icons.Rounded.Router
        DeviceCategory.SMARTPHONE, DeviceCategory.PRIVATE_MAC_PHONE -> Icons.Rounded.Smartphone
        DeviceCategory.COMPUTER -> Icons.Rounded.Laptop
        DeviceCategory.SMART_TV -> Icons.Rounded.Tv
        DeviceCategory.IOT -> Icons.Rounded.DevicesOther
    }
    val iconTint = when {
        device.isGateway -> CyanPrimary
        device.isThisDevice -> EmeraldOnline
        device.isPrivateMac -> SkySecondary
        else -> TextSecondary
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SlateCard.copy(alpha = 0.75f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = device.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (device.isGateway) {
                    StatusPill(label = strings.scannerGatewayBadge, accentColor = CyanPrimary, showDot = false)
                } else if (device.isThisDevice) {
                    StatusPill(label = strings.scannerThisDeviceBadge, accentColor = EmeraldOnline, showDot = false)
                }
            }

            Text(
                text = buildString {
                    append(device.ipAddress)
                    append(" • ")
                    append(device.vendorBrand)
                    if (!device.macAddress.isNullOrBlank()) {
                        append(" • ")
                        append(device.macAddress)
                    }
                    if (device.latencyMs != null) {
                        append(" (${device.latencyMs}ms)")
                    }
                },
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!device.isGateway && !device.isThisDevice) {
            OutlinedButton(
                onClick = onBlockClick,
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(
                    1.dp,
                    if (device.isBlockedMarked) EmeraldOnline.copy(alpha = 0.6f) else RoseWeak.copy(alpha = 0.55f)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("block_device_${device.ipAddress}")
            ) {
                Icon(
                    imageVector = if (device.isBlockedMarked) Icons.Outlined.CheckCircle else Icons.Outlined.Block,
                    contentDescription = null,
                    tint = if (device.isBlockedMarked) EmeraldOnline else RoseWeak,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (device.isBlockedMarked) strings.scannerUnblockBtn else strings.scannerBlockBtn,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (device.isBlockedMarked) EmeraldOnline else RoseWeak
                )
            }
        }
    }
}

@Composable
private fun SubnetRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}
