package com.vibexplorer.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalWinColors = staticCompositionLocalOf { LightWinColors }

/** Convenience accessor used throughout the UI: `Win.colors`. */
object Win {
    val colors: WinColors
        @Composable get() = LocalWinColors.current
}

@Composable
fun VibExplorerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val winColors = if (darkTheme) DarkWinColors else LightWinColors

    // Material3 scheme is kept in sync so any stray M3 components match.
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = winColors.accent,
            background = winColors.window,
            surface = winColors.surface,
            onBackground = winColors.textPrimary,
            onSurface = winColors.textPrimary,
        )
    } else {
        lightColorScheme(
            primary = winColors.accent,
            background = winColors.window,
            surface = winColors.surface,
            onBackground = winColors.textPrimary,
            onSurface = winColors.textPrimary,
        )
    }

    CompositionLocalProvider(
        LocalWinColors provides winColors,
        LocalContentColor provides winColors.textPrimary,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = WinTypography,
            content = content
        )
    }
}
