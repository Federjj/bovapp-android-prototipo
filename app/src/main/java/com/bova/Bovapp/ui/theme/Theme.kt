package com.bova.Bovapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val bovLightColorScheme = lightColorScheme(
    primary = bovTeal400,
    onPrimary = Color.White,
    primaryContainer = bovTeal50,
    onPrimaryContainer = bovTeal700,

    secondary = bovInk,
    onSecondary = Color.White,
    secondaryContainer = bovSurface2,
    onSecondaryContainer = bovInk,

    tertiary = bovWorked,
    onTertiary = Color.White,
    tertiaryContainer = bovWorkedBg,
    onTertiaryContainer = bovWorkedStrong,

    error = bovNotWorked,
    onError = Color.White,
    errorContainer = bovNotWorkedBg,
    onErrorContainer = bovNotWorkedStrong,

    background = bovBg,
    onBackground = bovFg1,

    surface = bovSurface,
    onSurface = bovFg1,
    surfaceVariant = bovSurface2,
    onSurfaceVariant = bovFg2,

    outline = bovLine,
    outlineVariant = bovLine2,
)

private val bovDarkColorScheme = darkColorScheme(
    primary = bovTeal200,
    onPrimary = bovTeal700,
    primaryContainer = bovTeal500,
    onPrimaryContainer = bovTeal50,

    secondary = bovSurface2,
    onSecondary = bovInk,
    secondaryContainer = bovInk2,
    onSecondaryContainer = bovSurface2,

    tertiary = bovWorked,
    onTertiary = Color.White,
    tertiaryContainer = bovWorkedStrong,
    onTertiaryContainer = bovWorkedBg,

    error = bovNotWorked,
    onError = Color.White,
    errorContainer = bovNotWorkedStrong,
    onErrorContainer = bovNotWorkedBg,

    background = bovInk,
    onBackground = bovSurface2,

    surface = bovInk2,
    onSurface = bovSurface2,
    surfaceVariant = bovInk3,
    onSurfaceVariant = bovFg3,

    outline = bovInk3,
    outlineVariant = bovInk2,
)

@Composable
fun BovAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Sync the package-level toggle so theme-aware vals (bovFg1, bovBg, etc.) react
    isBovDarkTheme.value = darkTheme

    val colorScheme = if (darkTheme) bovDarkColorScheme else bovLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = bovTypography,
        content = content
    )
}
