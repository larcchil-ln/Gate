package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GateLightColorScheme = lightColorScheme(
    primary = GateEmerald,
    onPrimary = Color.White,
    primaryContainer = GateEmeraldContainer,
    onPrimaryContainer = GateEmeraldDark,
    secondary = SafetyAmber,
    onSecondary = Color.White,
    secondaryContainer = SafetyAmberLight,
    onSecondaryContainer = SafetyAmberDark,
    tertiary = WorkshopTeal,
    onTertiary = Color.White,
    tertiaryContainer = WorkshopTealLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = ConcreteBackground,
    onBackground = TextCharcoal,
    surface = ConcreteSurface,
    onSurface = TextCharcoal,
    surfaceVariant = ConcreteSurfaceVariant,
    onSurfaceVariant = TextMutedSlate,
    outline = ConcreteOutline,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val GateDarkColorScheme = darkColorScheme(
    primary = GateBrightGreen,
    onPrimary = GateObsidian,
    primaryContainer = GateEmeraldDark,
    onPrimaryContainer = GateEmeraldContainer,
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = SafetyAmberDark,
    onSecondaryContainer = SafetyAmberLight,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = WorkshopTeal,
    onTertiaryContainer = WorkshopTealLight,
    background = FoundryBackground,
    onBackground = FoundryTextPrimary,
    surface = FoundrySurface,
    onSurface = FoundryTextPrimary,
    surfaceVariant = FoundrySurfaceVariant,
    onSurfaceVariant = FoundryTextSecondary,
    outline = FoundryOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val GateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GateDarkColorScheme else GateLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GateTypography,
        shapes = GateShapes,
        content = content
    )
}
