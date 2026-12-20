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

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonSoft,
    onPrimaryContainer = OnCrimsonContainer,
    secondary = SlateSecondary,
    onSecondary = Color.White,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = OnSlateContainer,
    tertiary = AvailableGreen,
    onTertiary = Color.White,
    tertiaryContainer = AvailableGreenSoft,
    onTertiaryContainer = Color(0xFF0A3820),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightSurfaceOutline,
    outlineVariant = Color(0xFFECEFF1),
    error = EmergencyPulse,
    onError = Color.White,
    errorContainer = EmergencyBannerBg,
    onErrorContainer = CrimsonDark
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = Color(0xFFB0BEC5),
    onSecondary = Color(0xFF1C282D),
    secondaryContainer = Color(0xFF2F3D44),
    onSecondaryContainer = Color(0xFFCFD8DC),
    tertiary = Color(0xFF66D19E),
    onTertiary = Color(0xFF00391D),
    tertiaryContainer = Color(0xFF0D4E2E),
    onTertiaryContainer = Color(0xFFC2F5D8),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2B3038),
    error = Color(0xFFFF6E6E),
    onError = Color(0xFF5A0000),
    errorContainer = Color(0xFF4A1414),
    onErrorContainer = Color(0xFFFFDAD6)
)

val LifeDropShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LifeDropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LifeDropTypography,
        shapes = LifeDropShapes,
        content = content
    )
}
