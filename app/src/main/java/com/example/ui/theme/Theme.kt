package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FriendMapDarkColorScheme =
  darkColorScheme(
    primary = PrimaryBlue,
    secondary = PurpleAccent,
    tertiary = SoftBlue,
    background = BgDark,
    surface = BgSurfaceDark,
    surfaceVariant = BgCardDark,
    onPrimary = BgDark,
    onSecondary = TextMain,
    onBackground = TextMain,
    onSurface = TextMain,
    onSurfaceVariant = TextSecondary,
    outline = TextSecondary,
  )

private val FriendMapLightColorScheme =
  lightColorScheme(
    primary = PrimaryBlue,
    secondary = PurpleAccent,
    tertiary = SoftBlue,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightCard,
    onPrimary = LightSurface,
    onSecondary = LightTextMain,
    onBackground = LightTextMain,
    onSurface = LightTextMain,
    onSurfaceVariant = LightTextSecondary,
    outline = LightTextSecondary,
  )

@Composable
fun FriendMapTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) FriendMapDarkColorScheme else FriendMapLightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}
