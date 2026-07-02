package com.kjyeop.quickappdrawer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val QuickAppDrawerColorScheme = lightColorScheme(
    primary = Color(0xFF0B6E69),
    onPrimary = Color.White,
    secondary = Color(0xFF6B5F23),
    onSecondary = Color.White,
    tertiary = Color(0xFF375E97),
    onTertiary = Color.White,
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF1D1F21),
    surface = Color.White,
    onSurface = Color(0xFF1D1F21),
    surfaceVariant = Color(0xFFE5EAEE),
    onSurfaceVariant = Color(0xFF444A50),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun QuickAppDrawerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuickAppDrawerColorScheme,
        typography = Typography(),
        content = content
    )
}
