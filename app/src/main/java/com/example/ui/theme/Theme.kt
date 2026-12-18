package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PratishthanExtendedColors(
  val creamBackground: Color = WarmCreamBackground,
  val whiteCard: Color = PureWhiteCard,
  val goldenBorder: Color = SoftGoldenBorder,
  val richGold: Color = RichGoldAccent,
  val maroonHeading: Color = RichMaroonHeading,
  val warmBrownBody: Color = WarmBrownBody,
  val mutedBrown: Color = MutedBrownText,
  val saffronTint: Color = WarmSaffronTint,
  val goldenHighlightTint: Color = GoldenHighlightTint,
  val templeCrimson: Color = TempleCrimson,
  val success: Color = SuccessGreen,
  val successTint: Color = SuccessTint
)

val LocalPratishthanColors = staticCompositionLocalOf { PratishthanExtendedColors() }

private val PratishthanColorScheme = lightColorScheme(
  primary = DeepSaffronPrimary,
  onPrimary = Color.White,
  primaryContainer = WarmSaffronTint,
  onPrimaryContainer = RichMaroonHeading,
  secondary = RichMaroonHeading,
  onSecondary = Color.White,
  secondaryContainer = GoldenHighlightTint,
  onSecondaryContainer = RichMaroonHeading,
  tertiary = RichGoldAccent,
  onTertiary = Color.White,
  tertiaryContainer = WarmSaffronTint,
  onTertiaryContainer = RichMaroonHeading,
  background = WarmCreamBackground,
  onBackground = RichMaroonHeading,
  surface = PureWhiteCard,
  onSurface = RichMaroonHeading,
  surfaceVariant = WarmSaffronTint,
  onSurfaceVariant = WarmBrownBody,
  outline = SoftGoldenBorder,
  outlineVariant = SoftGoldenBorder.copy(alpha = 0.6f),
  error = ErrorCrimson,
  onError = Color.White,
  errorContainer = ErrorTint,
  onErrorContainer = ErrorCrimson
)

val PratishthanShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PratishthanTheme(
  content: @Composable () -> Unit
) {
  val extendedColors = PratishthanExtendedColors()
  CompositionLocalProvider(LocalPratishthanColors provides extendedColors) {
    MaterialTheme(
      colorScheme = PratishthanColorScheme,
      typography = AppTypography,
      shapes = PratishthanShapes,
      content = content
    )
  }
}

object PratishthanThemeTokens {
  val colors: PratishthanExtendedColors
    @Composable
    get() = LocalPratishthanColors.current
}
