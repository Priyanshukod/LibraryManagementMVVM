package com.tejpriya.librarymanagement.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Blue = Color(0xFF1258D8)
private val Pink = Color(0xFFf790fc)
private val LightBlue = Color(0xFFEAF2FF)

private val AppColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    secondary = Color(0xFF4F6B9A),
    background = Color.White,
    surface = Color.White,
    surfaceVariant = LightBlue
)

@Composable
fun LibraryTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        typography = Typography(),
        content = content
    )
}
