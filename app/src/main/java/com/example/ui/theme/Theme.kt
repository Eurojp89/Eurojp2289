package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldNight,
    onPrimary = EmeraldOnContainer,
    primaryContainer = EmeraldNightContainer,
    onPrimaryContainer = EmeraldOnNightContainer,
    secondary = SovereignNavyLight,
    onSecondary = SovereignNavyOnContainer,
    secondaryContainer = SovereignNavyNightContainer,
    onSecondaryContainer = SovereignNavyContainer,
    tertiary = PatriaGoldNight,
    onTertiary = PatriaOnGoldContainer,
    tertiaryContainer = PatriaGoldNightContainer,
    onTertiaryContainer = PatriaGoldContainer,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = StatusError,
    onError = EmeraldOnPrimary,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = SovereignNavy,
    onSecondary = EmeraldOnPrimary,
    secondaryContainer = SovereignNavyContainer,
    onSecondaryContainer = SovereignNavyOnContainer,
    tertiary = PatriaGold,
    onTertiary = EmeraldOnPrimary,
    tertiaryContainer = PatriaGoldContainer,
    onTertiaryContainer = PatriaOnGoldContainer,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusError,
    onError = EmeraldOnPrimary,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

val CobroYaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CobroYaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CobroYaTypography,
        shapes = CobroYaShapes,
        content = content
    )
}
