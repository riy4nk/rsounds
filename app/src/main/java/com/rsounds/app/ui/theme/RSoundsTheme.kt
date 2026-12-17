package com.rsounds.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Central color tokens for RSOUNDS.
 *
 * Keep semantic colors here so screens do not define their own theme palettes.
 */
object RSoundsPalette {
    // Neutral surfaces inspired by the restrained ChatGPT light/dark interface.
    val DarkBackground = Color(0xFF212121)
    val DarkSurface = Color(0xFF2F2F2F)
    val DarkSurfaceVariant = Color(0xFF3A3A3A)
    val DarkText = Color(0xFFECECEC)
    val DarkMutedText = Color(0xFFB4B4B4)

    val LightBackground = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFF7F7F8)
    val LightSurfaceVariant = Color(0xFFECECEC)
    val LightText = Color(0xFF0D0D0D)
    val LightMutedText = Color(0xFF6B6B6B)

    // RSOUNDS identity accent.
    val AccentDark = Color(0xFF10A37F)
    val AccentLight = Color(0xFF0D9373)

    // Semantic colors shared by all screens.
    val Favorite = Color(0xFFFF7A9E)
    val DarkError = Color(0xFFF2A3A3)
    val LightError = Color(0xFFB42318)
}

private val RSoundsDarkColorScheme = darkColorScheme(
    primary = RSoundsPalette.AccentDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF164B3D),
    onPrimaryContainer = Color(0xFFD0F5E9),
    secondary = Color(0xFF9BCDBD),
    onSecondary = Color(0xFF102B23),
    background = RSoundsPalette.DarkBackground,
    onBackground = RSoundsPalette.DarkText,
    surface = RSoundsPalette.DarkSurface,
    onSurface = RSoundsPalette.DarkText,
    surfaceVariant = RSoundsPalette.DarkSurfaceVariant,
    onSurfaceVariant = RSoundsPalette.DarkMutedText,
    error = RSoundsPalette.DarkError,
    onError = Color(0xFF601410)
)

private val RSoundsLightColorScheme = lightColorScheme(
    primary = RSoundsPalette.AccentLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1F3E8),
    onPrimaryContainer = Color(0xFF002117),
    secondary = Color(0xFF42665A),
    onSecondary = Color.White,
    background = RSoundsPalette.LightBackground,
    onBackground = RSoundsPalette.LightText,
    surface = RSoundsPalette.LightSurface,
    onSurface = RSoundsPalette.LightText,
    surfaceVariant = RSoundsPalette.LightSurfaceVariant,
    onSurfaceVariant = RSoundsPalette.LightMutedText,
    error = RSoundsPalette.LightError,
    onError = Color.White
)

private val RSoundsTypography = Typography()

private val RSoundsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * The single theme entry point for every RSOUNDS screen and reusable component.
 */
@Composable
fun RSoundsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) RSoundsDarkColorScheme else RSoundsLightColorScheme,
        typography = RSoundsTypography,
        shapes = RSoundsShapes,
        content = content
    )
}
