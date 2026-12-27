package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ShantoDarkColorScheme = darkColorScheme(
    primary = MetallicGold,
    onPrimary = VoidObsidian,
    primaryContainer = DeepGold,
    onPrimaryContainer = AmberHighlight,
    secondary = ElectricCyan,
    onSecondary = VoidObsidian,
    secondaryContainer = DeepCyan,
    onSecondaryContainer = ElectricCyan,
    tertiary = NeonEmerald,
    onTertiary = VoidObsidian,
    tertiaryContainer = DeepEmerald,
    onTertiaryContainer = NeonEmerald,
    background = VoidObsidian,
    onBackground = SnowText,
    surface = ElevatedSurface,
    onSurface = SnowText,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = ElevatedSurface,
    surfaceContainer = ElevatedSurface,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = Color(0xFF202436),
    outline = CardBorder,
    outlineVariant = Color(0xFF1D2030),
    error = CoralAlert,
    onError = Color.White,
)

private val ShantoLightColorScheme = lightColorScheme(
    primary = Color(0xFFB3830C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEAB3),
    onPrimaryContainer = DeepGold,
    secondary = Color(0xFF0E7490),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = DeepCyan,
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = DeepEmerald,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightContainer,
    onSurfaceVariant = LightMuted,
    outline = Color(0xFFD1D5DB),
    error = CoralAlert,
    onError = Color.White,
)

val ShantoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ShantoPartyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ShantoDarkColorScheme else ShantoLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShantoPartyTypography,
        shapes = ShantoShapes,
        content = content
    )
}
