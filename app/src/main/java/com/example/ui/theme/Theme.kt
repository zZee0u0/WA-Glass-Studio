package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioLightColorScheme =
  lightColorScheme(
    primary = StudioEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F7E4),
    onPrimaryContainer = Color(0xFF063820),
    secondary = Color(0xFF426654),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5EFE9),
    onSecondaryContainer = Color(0xFF153123),
    background = StudioLightBackground,
    onBackground = StudioLightText,
    surface = StudioLightSurface,
    onSurface = StudioLightText,
    surfaceVariant = Color(0xFFE8ECE9),
    onSurfaceVariant = StudioLightTextSecondary,
    outline = Color(0x33111814),
  )

private val StudioDarkColorScheme =
  darkColorScheme(
    primary = StudioEmeraldBright,
    onPrimary = Color(0xFF042615),
    primaryContainer = StudioEmeraldDeep,
    onPrimaryContainer = Color(0xFFC2FBE0),
    secondary = Color(0xFF8AB89F),
    onSecondary = Color(0xFF0F261A),
    secondaryContainer = Color(0xFF1E2B25),
    onSecondaryContainer = Color(0xFFD4E9DC),
    background = StudioDarkBackground,
    onBackground = StudioDarkText,
    surface = StudioDarkSurface,
    onSurface = StudioDarkText,
    surfaceVariant = Color(0xFF202925),
    onSurfaceVariant = StudioDarkTextSecondary,
    outline = Color(0x2BFFFFFF),
  )

@Composable
fun WaGlassStudioTheme(
  darkTheme: Boolean,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) StudioDarkColorScheme else StudioLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = StudioTypography,
    content = content,
  )
}
