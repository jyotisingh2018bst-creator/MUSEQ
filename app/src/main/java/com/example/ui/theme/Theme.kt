package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MuseqDarkColorScheme =
  darkColorScheme(
    primary = MuseqPurple,
    secondary = MuseqMagenta,
    tertiary = MuseqBlue,
    background = MuseqBackground,
    surface = MuseqCardBg,
    onPrimary = MuseqTextPrimary,
    onSecondary = MuseqTextPrimary,
    onTertiary = MuseqTextPrimary,
    onBackground = MuseqTextPrimary,
    onSurface = MuseqTextPrimary,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = MuseqDarkColorScheme,
    typography = Typography,
    content = content
  )
}
