package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark Palette
val DarkRackedBg = Color(0xFF14161B)
val DarkRackedSurface = Color(0xFF1D2027)
val DarkRackedSurface2 = Color(0xFF272B34)
val DarkRackedLine = Color(0xFF323742)
val DarkRackedText = Color(0xFFF2EFE9)
val DarkRackedTextDim = Color(0xFF8D9099)
val DarkRackedAccent = Color(0xFFD6603F)
val DarkRackedAccentDim = Color(0xFF7A3D2C)
val DarkRackedDone = Color(0xFF6F9E76)
val DarkRackedDoneDim = Color(0xFF3C5641)
val DarkRackedWarn = Color(0xFFCAA54A)

// Light Palette (Warm cream aesthetic to match brand)
val LightRackedBg = Color(0xFFFDFBF7)
val LightRackedSurface = Color(0xFFF2EDE2)
val LightRackedSurface2 = Color(0xFFE8E1D3)
val LightRackedLine = Color(0xFFD4C9B6)
val LightRackedText = Color(0xFF2C2724)
val LightRackedTextDim = Color(0xFF7D7368)
val LightRackedAccent = Color(0xFFD6603F)
val LightRackedAccentDim = Color(0xFFFCDED5)
val LightRackedDone = Color(0xFF406B46)
val LightRackedDoneDim = Color(0xFFE5F4E8)
val LightRackedWarn = Color(0xFF9E7715)

// Dynamic Top-level Getters
val RackedBg: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedBg else LightRackedBg
val RackedSurface: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedSurface else LightRackedSurface
val RackedSurface2: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedSurface2 else LightRackedSurface2
val RackedLine: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedLine else LightRackedLine
val RackedText: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedText else LightRackedText
val RackedTextDim: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedTextDim else LightRackedTextDim
val RackedAccent: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedAccent else LightRackedAccent
val RackedAccentDim: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedAccentDim else LightRackedAccentDim
val RackedDone: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedDone else LightRackedDone
val RackedDoneDim: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedDoneDim else LightRackedDoneDim
val RackedWarn: Color @Composable get() = if (isSystemInDarkTheme()) DarkRackedWarn else LightRackedWarn
