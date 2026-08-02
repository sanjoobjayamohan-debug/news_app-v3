package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = VibrantYellow,
    onPrimary = CharcoalDark,
    primaryContainer = VibrantYellow,
    onPrimaryContainer = CharcoalDark,
    secondary = CharcoalDark,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = LightBackground,
    onSurfaceVariant = TextGray,
    outline = BorderGray
)

private val DarkColorScheme = darkColorScheme(
    primary = VibrantYellow,
    onPrimary = CharcoalDark,
    primaryContainer = VibrantYellow,
    onPrimaryContainer = CharcoalDark,
    secondary = VibrantYellow,
    onSecondary = CharcoalDark,
    background = CharcoalDark,
    onBackground = Color.White,
    surface = CharcoalMedium,
    onSurface = Color.White,
    surfaceVariant = CharcoalMedium,
    onSurfaceVariant = Color.LightGray,
    outline = Color.Gray
)

@Composable
fun ShortNewsDeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GoogleSansTypography,
        content = content
    )
}
