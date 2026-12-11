package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GatePaletteColors(
    val isOledDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val emerald: Color,
    val accentGreen: Color,
    val emeraldSoft: Color,
    val emeraldBorder: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val warning: Color,
    val warningSoft: Color,
    val warningText: Color,
    val danger: Color,
    val dangerSoft: Color,
    val dangerText: Color,
    val heroCardBg: Color,
    val heroCardBorder: Color,
    val blueprintLine: Color
)

val GateLightPalette = GatePaletteColors(
    isOledDark = false,
    background = GateBackground,
    surface = GateWhite,
    surfaceVariant = GateSurfaceVariant,
    outline = GateOutline,
    textPrimary = GateTextPrimary,
    textSecondary = GateTextSecondary,
    emerald = GateEmerald,
    accentGreen = GateDarkGreen,
    emeraldSoft = GateEmeraldSoft,
    emeraldBorder = GateEmeraldBorder,
    headerStart = GateForestDark,
    headerEnd = GateForestMid,
    warning = GateWarning,
    warningSoft = GateWarningSoft,
    warningText = GateWarningText,
    danger = GateDanger,
    dangerSoft = GateDangerSoft,
    dangerText = GateDangerText,
    heroCardBg = GateForestDark,
    heroCardBorder = GateForestBright.copy(alpha = 0.45f),
    blueprintLine = GateCharcoal
)

val GateOledDarkPalette = GatePaletteColors(
    isOledDark = true,
    background = GateOledBlack,
    surface = GateOledSurface,
    surfaceVariant = GateOledSurfaceVariant,
    outline = GateOledOutline,
    textPrimary = GateOledTextPrimary,
    textSecondary = GateOledTextSecondary,
    emerald = GateEmerald,
    accentGreen = GateEmeraldBright,
    emeraldSoft = GateOledEmeraldSoft,
    emeraldBorder = GateOledEmeraldBorder,
    headerStart = Color(0xFF041D13),
    headerEnd = Color(0xFF093624),
    warning = GateWarning,
    warningSoft = GateOledWarningSoft,
    warningText = GateWarning,
    danger = GateDanger,
    dangerSoft = GateOledDangerSoft,
    dangerText = GateOledDangerText,
    heroCardBg = Color(0xFF082418),
    heroCardBorder = GateOledEmeraldBorder,
    blueprintLine = GateOledTextPrimary
)

val LocalGateColors = staticCompositionLocalOf { GateOledDarkPalette }

object GateThemeColors {
    val current: GatePaletteColors
        @Composable
        get() = LocalGateColors.current
}

private val GateLightColorScheme = lightColorScheme(
    primary = GateDarkGreen,
    onPrimary = GateWhite,
    primaryContainer = GateEmeraldSoft,
    onPrimaryContainer = GateDarkGreen,
    secondary = GateEmerald,
    onSecondary = GateCharcoal,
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
    surfaceContainerHigh = GateWhite,
    surfaceContainer = GateWhite,
    surfaceContainerLow = GateBackground,
    outline = GateOutline,
    outlineVariant = GateOutlineSoft,
    error = GateDanger,
    onError = GateWhite,
    errorContainer = GateDangerSoft,
    onErrorContainer = GateDangerText
)

private val GateOledDarkColorScheme = darkColorScheme(
    primary = GateEmerald,
    onPrimary = GateCharcoal,
    primaryContainer = GateOledEmeraldSoft,
    onPrimaryContainer = GateEmeraldBright,
    secondary = GateEmeraldBright,
    onSecondary = GateCharcoal,
    secondaryContainer = GateOledSurfaceVariant,
    onSecondaryContainer = GateOledTextPrimary,
    tertiary = GateWarning,
    onTertiary = GateCharcoal,
    tertiaryContainer = GateOledWarningSoft,
    onTertiaryContainer = GateWarning,
    background = GateOledBlack,
    onBackground = GateOledTextPrimary,
    surface = GateOledSurface,
    onSurface = GateOledTextPrimary,
    surfaceVariant = GateOledSurfaceVariant,
    onSurfaceVariant = GateOledTextSecondary,
    surfaceContainerHigh = GateOledSurface,
    surfaceContainer = GateOledSurface,
    surfaceContainerLow = GateOledBlack,
    outline = GateOledOutline,
    outlineVariant = GateOledOutlineSoft,
    error = GateDanger,
    onError = GateWhite,
    errorContainer = GateOledDangerSoft,
    onErrorContainer = GateOledDangerText
)

val GateShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GateTheme(
    isOledDark: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (isOledDark) GateOledDarkPalette else GateLightPalette
    val colorScheme = if (isOledDark) GateOledDarkColorScheme else GateLightColorScheme

    CompositionLocalProvider(LocalGateColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GateTypography,
            shapes = GateShapes,
            content = content
        )
    }
}
