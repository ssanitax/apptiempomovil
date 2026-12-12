package com.example.cielo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores del diseño de la tarea (lavanda + sol amarillo).
val Lavender = Color(0xFF7B8CF2)
val LavenderLight = Color(0xFFEEF0FC)
val SunYellow = Color(0xFFF5C344)
val CloudWhite = Color(0xFFDEE3FA)
val Ink = Color(0xFF1F1E2E)

private val LightColors = lightColorScheme(
    primary = Lavender,
    onPrimary = Color.White,
    background = LavenderLight,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color.White,
    onSurfaceVariant = Color(0xFF6B6B7B),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA9B4FF),
    onPrimary = Ink,
    background = Ink,
    onBackground = Color(0xFFEDEDF7),
    surface = Color(0xFF2B2A3D),
    onSurface = Color(0xFFEDEDF7),
    surfaceVariant = Color(0xFF2B2A3D),
    onSurfaceVariant = Color(0xFFB9B9CC),
)

@Composable
fun CieloTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
