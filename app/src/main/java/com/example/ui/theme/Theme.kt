package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = RackedAccent,
    onPrimary = RackedBg,
    primaryContainer = RackedAccentDim,
    onPrimaryContainer = RackedText,
    secondary = RackedDone,
    onSecondary = RackedDoneDim,
    background = RackedBg,
    onBackground = RackedText,
    surface = RackedSurface,
    onSurface = RackedText,
    surfaceVariant = RackedSurface2,
    onSurfaceVariant = RackedTextDim,
    outline = RackedLine,
    error = RackedAccent
)

@Composable
fun RackedTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
