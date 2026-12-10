package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GateLightColorScheme = lightColorScheme(
    primary = GateEmerald,
    onPrimary = GateCharcoal,
    primaryContainer = GateEmeraldSoft,
    onPrimaryContainer = GateDarkGreen,
    secondary = GateDarkGreen,
    onSecondary = GateWhite,
    secondaryContainer = GateSurfaceVariant,
    onSecondaryContainer = GateTextPrimary,
    tertiary = GateWarning,
    onTertiary = GateCharcoal,
    tertiaryContainer = GateWarningSoft,
    onTertiaryContainer = GateWarningText,
    background = GateBackground,
    onBackground = GateTextPrimary,
    surface = GateWhite,
    onSurface = GateTextPrimary,
    surfaceVariant = GateSurfaceVariant,
    onSurfaceVariant = GateTextSecondary,
    outline = GateOutline,
    outlineVariant = GateOutline,
    error = GateDanger,
    onError = GateWhite,
    errorContainer = GateDangerSoft,
    onErrorContainer = GateDangerText
)

val GateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GateTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GateLightColorScheme,
        typography = GateTypography,
        shapes = GateShapes,
        content = content
    )
}
