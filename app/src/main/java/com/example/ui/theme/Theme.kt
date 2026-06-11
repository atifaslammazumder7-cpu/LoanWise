package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = MintGreen,
    secondary = AccentCyan,
    tertiary = AccentViolet,
    background = Slate900,
    surface = Slate800,
    onPrimary = Slate900,
    onSecondary = Slate900,
    onTertiary = SlateTextWhite,
    onBackground = SlateTextWhite,
    onSurface = SlateTextWhite,
    surfaceVariant = Slate700,
    onSurfaceVariant = SlateTextMuted,
    outline = Slate600
)

// Since the user explicitly requested Dark Mode, we default our schemes to support Dark themes beautifully
private val LightColorScheme = darkColorScheme(
    primary = MintGreen,
    secondary = AccentCyan,
    tertiary = AccentViolet,
    background = Slate900,
    surface = Slate800,
    onPrimary = Slate900,
    onSecondary = Slate900,
    onTertiary = SlateTextWhite,
    onBackground = SlateTextWhite,
    onSurface = SlateTextWhite,
    surfaceVariant = Slate700,
    onSurfaceVariant = SlateTextMuted,
    outline = Slate600
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // We default/force Dark Mode for the curated Slate Aesthetic
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
