package com.example.musicalert.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    surface = Color(0xFF121212),
    background = Color(0xFF121212),
    error = Color(0xFFCF6679),
    onPrimary = Color(0xFF000000),
    onSurface = Color(0xFFE1E1E1),
    onBackground = Color(0xFFE1E1E1)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    error = Color(0xFFB00020),
    onPrimary = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A1A),
    onBackground = Color(0xFF1A1A1A)
)

@Composable
fun MusicAlertTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val context = LocalView.current.context
    SideEffect {
        (context as? android.app.Activity)?.window?.statusBarColor = colorScheme.primary.toArgb()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}