package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TouchDarkColorScheme =
  darkColorScheme(
    primary = TouchAccent,
    onPrimary = TouchOnAccent,
    primaryContainer = TouchSurfaceElevated,
    onPrimaryContainer = TouchTextPrimary,
    secondary = TouchAccentSecondary,
    onSecondary = TouchTextPrimary,
    secondaryContainer = TouchSurfaceElevated,
    onSecondaryContainer = TouchTextPrimary,
    tertiary = TouchTextSecondary,
    onTertiary = TouchOnAccent,
    background = TouchBg,
    onBackground = TouchTextPrimary,
    surface = TouchSurface,
    onSurface = TouchTextPrimary,
    surfaceVariant = TouchSurfaceElevated,
    onSurfaceVariant = TouchTextSecondary,
    outline = TouchBorder,
    outlineVariant = TouchBorder,
  )

private val TouchShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
  )

@Composable
fun TouchTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = TouchDarkColorScheme,
    typography = Typography,
    shapes = TouchShapes,
    content = content,
  )
}
