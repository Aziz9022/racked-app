package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = DarkRackedAccent,
    onPrimary = DarkRackedBg,
    primaryContainer = DarkRackedAccentDim,
    onPrimaryContainer = DarkRackedText,
    secondary = DarkRackedDone,
    onSecondary = DarkRackedDoneDim,
    background = DarkRackedBg,
    onBackground = DarkRackedText,
    surface = DarkRackedSurface,
    onSurface = DarkRackedText,
    surfaceVariant = DarkRackedSurface2,
    onSurfaceVariant = DarkRackedTextDim,
    outline = DarkRackedLine,
    error = DarkRackedAccent
)

private val LightColorScheme = lightColorScheme(
    primary = LightRackedAccent,
    onPrimary = LightRackedBg,
    primaryContainer = LightRackedAccentDim,
    onPrimaryContainer = LightRackedText,
    secondary = LightRackedDone,
    onSecondary = LightRackedDoneDim,
    background = LightRackedBg,
    onBackground = LightRackedText,
    surface = LightRackedSurface,
    onSurface = LightRackedText,
    surfaceVariant = LightRackedSurface2,
    onSurfaceVariant = LightRackedTextDim,
    outline = LightRackedLine,
    error = LightRackedAccent
)

@Composable
fun RackedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
