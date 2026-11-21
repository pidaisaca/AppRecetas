package com.example.recetas.ui.themes

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintSoft,
    onPrimaryContainer = DarkForestGreen,
    secondary = SageGreen,
    onSecondary = Color.White,
    secondaryContainer = WarmCardVariant,
    onSecondaryContainer = CharcoalText,
    tertiary = GoldAccent,
    onTertiary = Color.Black,
    background = WarmCream,
    onBackground = CharcoalText,
    surface = WarmCard,
    onSurface = CharcoalText,
    surfaceVariant = WarmCardVariant,
    onSurfaceVariant = OliveText,
    outline = WarmBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = MintSoft,
    onPrimary = DarkForestGreen,
    primaryContainer = ForestGreen,
    onPrimaryContainer = Color.White,
    secondary = SageGreen,
    background = DarkForestGreen,
    onBackground = WarmCream,
    surface = CharcoalText,
    onSurface = WarmCream
)

@Composable
fun RecetasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Desactivado para preservar el diseño Figma
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
