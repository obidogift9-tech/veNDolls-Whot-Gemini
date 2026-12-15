package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VeNDollsColorScheme = darkColorScheme(
  primary = NaijaGold,
  onPrimary = RoyalPurpleDeep,
  primaryContainer = RoyalPurpleContainer,
  onPrimaryContainer = NaijaGoldSoft,
  secondary = RoyalPurple,
  onSecondary = CrispWhite,
  secondaryContainer = EmeraldFeltLight,
  onSecondaryContainer = CrispWhite,
  tertiary = NaijaGoldRich,
  onTertiary = RoyalPurpleDeep,
  background = EmeraldFelt,
  onBackground = CrispWhite,
  surface = RoyalPurple,
  onSurface = CrispWhite,
  surfaceVariant = EmeraldFeltDark,
  onSurfaceVariant = MutedWhite,
  outline = EmeraldFeltBorder,
  error = AlertRed,
  onError = CrispWhite,
)

private val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
)

@Composable
fun VeNDollsWhotTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = VeNDollsColorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
