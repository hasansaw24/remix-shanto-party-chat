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
    primary = ElectricMagenta,
    onPrimary = Color.White,
    primaryContainer = DeepMagenta,
    onPrimaryContainer = SoftRose,
    secondary = RoyalViolet,
    onSecondary = Color.White,
    secondaryContainer = DeepViolet,
    onSecondaryContainer = SoftLavender,
    tertiary = ChampagneGold,
    onTertiary = DeepGold,
    tertiaryContainer = DeepGold,
    onTertiaryContainer = ChampagneGold,
    background = ObsidianBg,
    onBackground = SnowText,
    surface = VelvetSurface,
    onSurface = SnowText,
    surfaceVariant = PlumContainer,
    onSurfaceVariant = MistText,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = VelvetSurface,
    surfaceContainer = PlumContainer,
    surfaceContainerHigh = PlumContainerHigh,
    surfaceContainerHighest = Color(0xFF2B3769),
    outline = PlumOutline,
    outlineVariant = Color(0xFF334173),
    error = CoralAlert,
    onError = Color.White,
)

private val ShantoLightColorScheme = lightColorScheme(
    primary = ElectricMagenta,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCE7),
    onPrimaryContainer = DeepMagenta,
    secondary = RoyalViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7E2FF),
    onSecondaryContainer = DeepViolet,
    tertiary = Color(0xFF8C6200),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEAB3),
    onTertiaryContainer = DeepGold,
    background = LightCanvas,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightContainer,
    onSurfaceVariant = LightMuted,
    outline = Color(0xFFC8D0F0),
    error = CoralAlert,
    onError = Color.White,
)

val ShantoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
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
