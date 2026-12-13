package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.RouterDefaultCredential
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AmberFair
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyBackground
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
fun PasswordsScreen(
    uiState: NetGateUiState,
    onPasswordOptionsChange: (Int, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onRegeneratePassword: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onLoadPortalUrl: (String) -> Unit,
    onCopyValue: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val activePools = listOf(
        uiState.includeUpper,
        uiState.includeLower,
        uiState.includeDigits,
        uiState.includeSymbols
    ).count { it }

    val strengthScore = ((uiState.passwordLength / 24f) * 0.65f + (activePools / 4f) * 0.35f)
        .coerceIn(0.2f, 1f)
    val (strengthLabel, strengthColor) = when {
        uiState.passwordLength >= 16 && activePools >= 3 -> "Ultra-Strong (WPA3)" to EmeraldOnline
        uiState.passwordLength >= 12 && activePools >= 2 -> "Strong (WPA2/WPA3)" to CyanPrimary
        else -> "Standard" to AmberFair
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyanPrimary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VpnKey,
                        contentDescription = null,
                        tint = CyanPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.passwordsTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = strings.passwordsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }

        // 1. WPA3 / WPA2 Wi-Fi Passphrase Generator Card
        item {
            GlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                SectionHeader(
                    title = strings.genTitle,
                    icon = Icons.Outlined.Key,
                    trailing = {
                        StatusPill(
                            label = strengthLabel,
                            accentColor = strengthColor
                        )
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyBackground.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = uiState.generatedPassword,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary,
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("generated_password_text")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { strengthScore },
                    color = strengthColor,
                    trackColor = SlateBorder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRegeneratePassword,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("regenerate_password_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = SkySecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.genRegenerate,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = { onCopyValue("Wi-Fi Passphrase", uiState.generatedPassword) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPrimary,
                            contentColor = NavyBackground
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_password_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.genCopy,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.genLengthLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = "${uiState.passwordLength} chars",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = SkySecondary
                    )
                }

                Slider(
                    value = uiState.passwordLength.toFloat(),
                    onValueChange = { newLen ->
                        onPasswordOptionsChange(
                            newLen.roundToInt(),
                            uiState.includeUpper,
                            uiState.includeLower,
                            uiState.includeDigits,
                            uiState.includeSymbols
                        )
                    },
                    valueRange = 8f..32f,
                    colors = SliderDefaults.colors(
                        thumbColor = CyanPrimary,
                        activeTrackColor = CyanPrimary,
                        inactiveTrackColor = SlateBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OptionToggleChip(
                        label = "A-Z",
                        selected = uiState.includeUpper,
                        onClick = {
                            onPasswordOptionsChange(
                                uiState.passwordLength,
                                !uiState.includeUpper,
                                uiState.includeLower,
                                uiState.includeDigits,
                                uiState.includeSymbols
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OptionToggleChip(
                        label = "a-z",
                        selected = uiState.includeLower,
                        onClick = {
                            onPasswordOptionsChange(
                                uiState.passwordLength,
                                uiState.includeUpper,
                                !uiState.includeLower,
                                uiState.includeDigits,
                                uiState.includeSymbols
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OptionToggleChip(
                        label = "0-9",
                        selected = uiState.includeDigits,
                        onClick = {
                            onPasswordOptionsChange(
                                uiState.passwordLength,
                                uiState.includeUpper,
                                uiState.includeLower,
                                !uiState.includeDigits,
                                uiState.includeSymbols
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                    OptionToggleChip(
                        label = "!@#",
                        selected = uiState.includeSymbols,
                        onClick = {
                            onPasswordOptionsChange(
                                uiState.passwordLength,
                                uiState.includeUpper,
                                uiState.includeLower,
                                uiState.includeDigits,
                                !uiState.includeSymbols
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Default Router Setup Directory Header + Search
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = strings.dirTitle,
                    icon = Icons.Outlined.Router
                )

                GlassCard(contentPadding = 12.dp, cornerRadius = 12.dp) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = SkySecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.dirNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.directorySearchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    placeholder = { Text(strings.dirSearchHint) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = TextMuted
                        )
                    },
                    trailingIcon = {
                        if (uiState.directorySearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "Clear search",
                                    tint = TextMuted
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SlateCard,
                        unfocusedContainerColor = SlateCard.copy(alpha = 0.7f),
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("router_directory_search")
                )
            }
        }

        items(uiState.filteredRouters, key = { it.id }) { router ->
            RouterCredentialCard(
                item = router,
                isUrdu = strings.language == AppLanguage.ROMAN_URDU,
                loadPortalText = strings.dirLoadPortal,
                onLoadPortal = { onLoadPortalUrl(router.gatewayUrl) },
                onCopy = onCopyValue
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun OptionToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SlateElevated,
            labelColor = TextMuted,
            selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
            selectedLabelColor = CyanPrimary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = SlateBorder,
            selectedBorderColor = CyanPrimary
        ),
        modifier = modifier
    )
}

@Composable
private fun RouterCredentialCard(
    item: RouterDefaultCredential,
    isUrdu: Boolean,
    loadPortalText: String,
    onLoadPortal: () -> Unit,
    onCopy: (String, String) -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.brand,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = item.commonModels,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onLoadPortal,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.55f)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("load_portal_${item.id}")
            ) {
                Text(
                    text = loadPortalText,
                    style = MaterialTheme.typography.labelSmall,
                    color = CyanPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SlateCard.copy(alpha = 0.68f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CredentialCopyRow("Gateway", item.gatewayUrl, onCopy)
            CredentialCopyRow("Username", item.username, onCopy)
            CredentialCopyRow("Password", item.password, onCopy)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isUrdu) item.setupNotesUr else item.setupNotesEn,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    onCopy: (String, String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.width(74.dp)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodySmall,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = { onCopy(label, value) },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy $label",
                tint = SkySecondary,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
