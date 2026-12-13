package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NetGateDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = NavyBackground,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = SkySecondary,
    secondary = SkySecondary,
    onSecondary = NavyBackground,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = IndigoTertiary,
    onTertiary = NavyBackground,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = SlateCard,
    onSurface = TextPrimary,
    surfaceVariant = SlateElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = DeepSlateSurface,
    surfaceContainerLow = SlateCardGlass,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateElevated,
    outline = SlateBorder,
    outlineVariant = CyanGlowBorder,
    error = RoseWeak,
    onError = TextPrimary
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF0E4A5C)
}

val NetGateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NetGateRouterTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NetGateDarkColorScheme,
        typography = NetGateTypography,
        shapes = NetGateShapes,
        content = content
    )
}
