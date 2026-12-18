package com.scrub.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Core brand palette
val PrimaryBlue = Color(0xFF1A73E8)
val PrimaryContainerBlue = Color(0xFFD3E3FD)
val SecondarySky = Color(0xFF00639B)
val TertiaryTeal = Color(0xFF006B5E)
val ErrorCrimson = Color(0xFFB3261E)

// Light tonal surface hierarchy
val LightSurface = Color(0xFFF8F9FA)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF2F5FA)
val LightSurfaceContainer = Color(0xFFEDF1F7)
val LightSurfaceContainerHigh = Color(0xFFE9EEF6)
val LightSurfaceContainerHighest = Color(0xFFE2E8F0)

// Dark tonal surface hierarchy
val DarkSurface = Color(0xFF111318)
val DarkSurfaceContainerLowest = Color(0xFF0C0E13)
val DarkSurfaceContainerLow = Color(0xFF191B20)
val DarkSurfaceContainer = Color(0xFF1D2025)
val DarkSurfaceContainerHigh = Color(0xFF282A30)
val DarkSurfaceContainerHighest = Color(0xFF33353B)

val ScrubLightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = PrimaryContainerBlue,
    onPrimaryContainer = Color(0xFF041E49),
    secondary = SecondarySky,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCFE5FF),
    onSecondaryContainer = Color(0xFF001D33),
    tertiary = TertiaryTeal,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9DF2E1),
    onTertiaryContainer = Color(0xFF00201B),
    error = ErrorCrimson,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = LightSurface,
    onBackground = Color(0xFF1A1C1E),
    surface = LightSurface,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE1E6EE),
    onSurfaceVariant = Color(0xFF44474E),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C7D0),
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest
)

val ScrubDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = PrimaryContainerBlue,
    secondary = Color(0xFF99CBFF),
    onSecondary = Color(0xFF003353),
    secondaryContainer = Color(0xFF004B76),
    onSecondaryContainer = Color(0xFFCFE5FF),
    tertiary = Color(0xFF81D5C5),
    onTertiary = Color(0xFF003730),
    tertiaryContainer = Color(0xFF005046),
    onTertiaryContainer = Color(0xFF9DF2E1),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    background = DarkSurface,
    onBackground = Color(0xFFE2E2E9),
    surface = DarkSurface,
    onSurface = Color(0xFFE2E2E9),
    surfaceVariant = Color(0xFF44474E),
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474E),
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest
)
