package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.SettingsEthernet
import androidx.compose.material.icons.outlined.WifiLock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.RouterDirectoryRepository
import com.example.model.AppLanguage
import com.example.model.AsaanSettingType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberFair
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DeepSlateSurface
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EasyRouterSettingsBottomSheet(
    activeType: AsaanSettingType,
    selectedBrandId: String,
    detectedGatewayIp: String,
    onSelectType: (AsaanSettingType) -> Unit,
    onSelectBrand: (String) -> Unit,
    onOpenGatewayPortal: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val brandGuide = RouterDirectoryRepository.brandGuides.firstOrNull { it.brandId == selectedBrandId }
        ?: RouterDirectoryRepository.brandGuides.first()

    val isUrdu = strings.language == AppLanguage.ROMAN_URDU

    val steps: List<String> = when (activeType) {
        AsaanSettingType.WIFI_PASSWORD -> if (isUrdu) brandGuide.wifiStepsUr else brandGuide.wifiStepsEn
        AsaanSettingType.DEVICE_BLOCK -> if (isUrdu) brandGuide.macFilterStepsUr else brandGuide.macFilterStepsEn
        AsaanSettingType.LAN_PORTS -> if (isUrdu) brandGuide.lanPortStepsUr else brandGuide.lanPortStepsEn
        AsaanSettingType.DHCP_SERVER -> if (isUrdu) brandGuide.dhcpStepsUr else brandGuide.dhcpStepsEn
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = guideIconFor(activeType),
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.guideSheetTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            // 4 Quick Control Topic Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    AsaanSettingType.WIFI_PASSWORD to strings.asaanWifiTitle,
                    AsaanSettingType.DEVICE_BLOCK to strings.asaanBlockTitle,
                    AsaanSettingType.LAN_PORTS to strings.asaanLanTitle,
                    AsaanSettingType.DHCP_SERVER to strings.asaanDhcpTitle
                ).forEach { (type, label) ->
                    val selected = type == activeType
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectType(type) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SlateElevated,
                            labelColor = TextSecondary,
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                            selectedLabelColor = CyanPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SlateBorder,
                            selectedBorderColor = CyanPrimary
                        )
                    )
                }
            }

            // Brand Selector
            Text(
                text = strings.asaanSelectBrand,
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RouterDirectoryRepository.brandGuides.forEach { guide ->
                    val selected = guide.brandId == brandGuide.brandId
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectBrand(guide.brandId) },
                        label = { Text(guide.brandName) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DeepSlateSurface,
                            labelColor = TextSecondary,
                            selectedContainerColor = SkySecondary.copy(alpha = 0.22f),
                            selectedLabelColor = SkySecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SlateBorder,
                            selectedBorderColor = SkySecondary
                        ),
                        modifier = Modifier.testTag("guide_brand_${guide.brandId}")
                    )
                }
            }

            // Step-by-Step Instructions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                steps.forEachIndexed { index, stepText ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepSlateSurface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(CyanPrimary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanPrimary
                                )
                            }
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Launch Portal Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenGatewayPortal(detectedGatewayIp)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = NavyBackground
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Router,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${strings.asaanOpenPortal} ($detectedGatewayIp)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            TextButton(
                onClick = {
                    onDismiss()
                    onOpenGatewayPortal(brandGuide.defaultUrl)
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = SkySecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${brandGuide.brandName}: ${brandGuide.defaultUrl}",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = SkySecondary,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

fun guideIconFor(type: AsaanSettingType): ImageVector = when (type) {
    AsaanSettingType.WIFI_PASSWORD -> Icons.Outlined.WifiLock
    AsaanSettingType.DEVICE_BLOCK -> Icons.Outlined.Block
    AsaanSettingType.LAN_PORTS -> Icons.Outlined.SettingsEthernet
    AsaanSettingType.DHCP_SERVER -> Icons.Outlined.Router
}

/**
 * Non-dismissible Strict Online-Only Mode overlay shown whenever active internet is lost.
 */
@Composable
fun OfflineGuardOverlay(
    isChecking: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current

    // Prevent back button dismissal while offline
    BackHandler(enabled = true) {}

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBackground.copy(alpha = 0.97f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .padding(24.dp)
            .testTag("offline_guard_overlay"),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            highlighted = true,
            contentPadding = 24.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(RoseWeak.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = RoseWeak,
                        modifier = Modifier.size(36.dp)
                    )
                }

                StatusPill(
                    label = strings.offlineSubtitle,
                    accentColor = AmberFair
                )

                Text(
                    text = strings.offlineTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = strings.offlineBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onRetry,
                    enabled = !isChecking,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyanPrimary,
                        contentColor = NavyBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("offline_retry_button")
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            color = NavyBackground,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.offlineCheckingBtn,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.offlineRetryBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WifiPermissionDisclosureDialog(
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateCard,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = CyanPrimary
            )
        },
        title = {
            Text(
                text = strings.disclosureDialogTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = strings.disclosureDialogBody,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyanPrimary,
                    contentColor = NavyBackground
                )
            ) {
                Text(strings.disclosureAllowBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = TextMuted)
            }
        }
    )
}
