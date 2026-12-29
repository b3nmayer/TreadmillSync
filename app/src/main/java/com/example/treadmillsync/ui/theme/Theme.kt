package com.example.treadmillsync.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Volt,
    secondary = AccentCyan,
    tertiary = TextPrimary,
    background = Obsidian,
    surface = CardBg,
    onPrimary = Obsidian,
    onSecondary = Obsidian,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun TreadmillSyncTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
