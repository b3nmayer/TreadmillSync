package com.example.treadmillsync.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = WhoopVolt,
    secondary = WhoopCyan,
    tertiary = WhoopTextPrimary,
    background = WhoopObsidian,
    surface = WhoopCardBg,
    onPrimary = WhoopObsidian,
    onSecondary = WhoopObsidian,
    onBackground = WhoopTextPrimary,
    onSurface = WhoopTextPrimary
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
