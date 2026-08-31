package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BentoLightColorScheme = lightColorScheme(
    primary = BentoForestGreen,
    onPrimary = Color.White,
    primaryContainer = BentoSageContainer,
    onPrimaryContainer = BentoDarkForest,
    secondary = BentoForestGreen,
    onSecondary = Color.White,
    secondaryContainer = BentoOliveContainer,
    onSecondaryContainer = BentoTextDark,
    tertiary = BentoSkyAccent,
    background = BentoBg,
    onBackground = BentoTextPrimary,
    surface = BentoSurface,
    onSurface = BentoTextPrimary,
    surfaceVariant = BentoOliveContainer,
    onSurfaceVariant = BentoTextSecondary,
    outline = BentoBorder,
    outlineVariant = BentoOliveMuted,
    error = BentoCoralAccent,
    onError = Color.White
)

private val BentoDarkColorScheme = darkColorScheme(
    primary = BentoSageContainer,
    onPrimary = BentoDarkForest,
    primaryContainer = Color(0xFF2B4C12),
    onPrimaryContainer = BentoSageContainer,
    secondary = BentoSkyContainer,
    onSecondary = BentoSkyText,
    secondaryContainer = Color(0xFF1E2818),
    onSecondaryContainer = Color.White,
    tertiary = BentoLavenderContainer,
    background = Color(0xFF11140E),
    onBackground = Color(0xFFE2E5D8),
    surface = Color(0xFF1A1C18),
    onSurface = Color(0xFFE2E5D8),
    surfaceVariant = Color(0xFF282B22),
    onSurfaceVariant = Color(0xFFC2C9BD),
    outline = Color(0xFF44483D),
    outlineVariant = Color(0xFF32362C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default to clean, modern Bento Grid aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BentoDarkColorScheme else BentoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
