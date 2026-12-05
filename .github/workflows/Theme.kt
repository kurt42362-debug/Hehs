package com.ansiklopedi.turkiye.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFD9B35C), onPrimary = Color(0xFF241A00),
    primaryContainer = Color(0xFF3A2F12), onPrimaryContainer = Color(0xFFF2DFA8),
    secondary = Color(0xFFB98B73),
    background = Color(0xFF0E1115), onBackground = Color(0xFFE9E3D5),
    surface = Color(0xFF161B21), onSurface = Color(0xFFE9E3D5),
    surfaceVariant = Color(0xFF212830), onSurfaceVariant = Color(0xFFB9B4A8),
    outline = Color(0xFF4A5560),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF7A4B12), onPrimary = Color.White,
    primaryContainer = Color(0xFFEBD6A8), onPrimaryContainer = Color(0xFF3A2606),
    secondary = Color(0xFF8A5A44),
    background = Color(0xFFF6F0E1), onBackground = Color(0xFF2A2218),
    surface = Color(0xFFFBF7EC), onSurface = Color(0xFF2A2218),
    surfaceVariant = Color(0xFFEBE3CF), onSurfaceVariant = Color(0xFF5B5243),
    outline = Color(0xFFB8AD94),
)

@Composable
fun AppTheme(dark: Boolean, content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val c = WindowCompat.getInsetsController(window, view)
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
}
