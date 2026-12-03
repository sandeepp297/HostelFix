package com.hostelfix.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Indigo = Color(0xFF3B2FB5)
val Orange = Color(0xFFE65100)

private val Colors = lightColorScheme(
    primary = Indigo,
    onPrimary = Color.White,
    secondary = Orange,
    onSecondary = Color.White,
    background = Color(0xFFF4F3FB),
    onBackground = Color(0xFF1F2144),
    surface = Color.White,
    onSurface = Color(0xFF1F2144),
    onSurfaceVariant = Color(0xFF5B5F7A),
    error = Color(0xFFB91C1C)
)

@Composable
fun HostelFixTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
