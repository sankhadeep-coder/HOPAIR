package com.example.hopair.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan, // Main buttons & highlights
    secondary = NeonPink, // Accents & badges
    tertiary = NeonPurple, // Special tags
    background = CyberBackground, // Screen background
    surface = CyberSurface, // App bars & cards
    onPrimary = CyberBackground, // Text inside primary buttons
    onSecondary = TextPrimary, // Text inside secondary buttons
    onBackground = TextPrimary, // Standard screen text
    onSurface = TextPrimary, // Text inside cards
    error = NeonRed
)

@Composable
fun HopAirTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}




