package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Emerald600,
    onPrimary = Color.White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald800,
    secondary = Amber500,
    onSecondary = Color.White,
    secondaryContainer = Amber50,
    onSecondaryContainer = Amber800,
    tertiary = Sky500,
    onTertiary = Color.White,
    tertiaryContainer = Sky50,
    onTertiaryContainer = Sky800,
    background = Sage50,
    onBackground = Sage900,
    surface = Color.White,
    onSurface = Sage900,
    surfaceVariant = Sage100,
    onSurfaceVariant = Sage600,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Sage50,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Sage100,
    surfaceContainerHighest = Sage200,
    outline = Sage200,
    outlineVariant = Sage100,
    error = Rose600,
    onError = Color.White,
    errorContainer = Rose50,
    onErrorContainer = Rose800
)

private val DarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Emerald800,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Emerald100,
    secondary = Amber500,
    onSecondary = Amber900,
    secondaryContainer = Color(0xFF451A03),
    onSecondaryContainer = Amber100,
    tertiary = Sky500,
    onTertiary = Sky900,
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Sky100,
    background = DarkSurface,
    onBackground = Sage50,
    surface = DarkSurfaceVariant,
    onSurface = Sage50,
    surfaceVariant = Color(0xFF26362E),
    onSurfaceVariant = Sage200,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurfaceVariant,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = Color(0xFF26362E),
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2A3B32),
    error = Rose500,
    onError = Color.White,
    errorContainer = Rose900,
    onErrorContainer = Rose100
)

val SehatSunnahShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SehatSunnahTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SehatSunnahShapes,
        content = content
    )
}
