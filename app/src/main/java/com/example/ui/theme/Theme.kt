package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PolishColorScheme = lightColorScheme(
    primary = PolishPrimary,
    onPrimary = PolishOnPrimary,
    primaryContainer = PolishPrimaryContainer,
    onPrimaryContainer = PolishOnPrimaryContainer,
    secondary = PolishPrimaryContainer,
    onSecondary = PolishOnPrimaryContainer,
    secondaryContainer = PolishSecondaryContainer,
    onSecondaryContainer = PolishOnSecondaryContainer,
    tertiary = PolishPremiumAlt,
    onTertiary = PolishOnPremiumAlt,
    background = PolishBackground,
    onBackground = PolishOnBackground,
    surface = PolishSurface,
    onSurface = PolishOnBackground,
    surfaceVariant = PolishPrimaryContainer,
    onSurfaceVariant = PolishOnPrimaryContainer,
    error = PolishErrorRed,
    onError = Color.White,
    outline = PolishOutline,
    outlineVariant = PolishOutlineVariant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Forced light theme matching "Professional Polish" guidelines
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PolishColorScheme,
        typography = Typography,
        content = content
    )
}
