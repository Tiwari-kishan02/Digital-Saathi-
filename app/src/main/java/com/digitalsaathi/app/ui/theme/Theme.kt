package com.digitalsaathi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DigitalSaathiColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    secondary = AccentOrange,
    background = BackgroundOffWhite,
    surface = SurfaceWhite,
    error = ErrorRed,
    onPrimary = SurfaceWhite,
    onSecondary = TextCharcoal,
    onBackground = TextCharcoal,
    onSurface = TextCharcoal
)

/**
 * Digital Saathi always uses the light color scheme, regardless of system
 * dark-mode setting. This keeps the app predictable and high-contrast for
 * students who are new to reading on-screen text.
 */
@Composable
fun DigitalSaathiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DigitalSaathiColorScheme,
        typography = AppTypography,
        content = content
    )
}
