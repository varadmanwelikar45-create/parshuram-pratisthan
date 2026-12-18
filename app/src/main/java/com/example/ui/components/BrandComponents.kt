package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ParikramaData
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun PratishthanLogoEmblem(
  modifier: Modifier = Modifier,
  showWarmGlow: Boolean = true
) {
  val colors = PratishthanThemeTokens.colors
  val glowColor = colors.goldenHighlightTint

  Box(
    modifier = modifier
      .aspectRatio(643f / 302f)
      .then(
        if (showWarmGlow) {
          Modifier.drawBehind {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  glowColor.copy(alpha = 0.55f),
                  glowColor.copy(alpha = 0.15f),
                  Color.Transparent
                ),
                center = center,
                radius = size.maxDimension * 0.62f
              )
            )
          }
        } else {
          Modifier
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    Image(
      painter = painterResource(id = R.drawable.pratishthan_emblem),
      contentDescription = ParikramaData.TRUST_NAME,
      contentScale = ContentScale.Fit,
      modifier = Modifier.fillMaxSize()
    )
  }
}

@Composable
fun MilestoneBadge(
  text: String = ParikramaData.TRUST_MILESTONE,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = colors.saffronTint,
    border = BorderStroke(1.dp, colors.goldenBorder)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Icon(
        imageVector = Icons.Filled.AutoAwesome,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp)
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = colors.maroonHeading,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun EditorialQuoteBand(
  heading: String? = null,
  body: String,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val accentColor = MaterialTheme.colorScheme.primary
  val secondaryAccent = colors.richGold

  Row(
    modifier = modifier
      .fillMaxWidth()
      .drawBehind {
        drawLine(
          brush = Brush.verticalGradient(
            colors = listOf(accentColor, secondaryAccent)
          ),
          start = Offset(6.dp.toPx(), 4.dp.toPx()),
          end = Offset(6.dp.toPx(), size.height - 4.dp.toPx()),
          strokeWidth = 3.5.dp.toPx()
        )
      }
      .padding(start = 20.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      if (heading != null) {
        Text(
          text = heading,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.height(6.dp))
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.warmBrownBody
      )
    }
  }
}

@Composable
fun TempleArchDivider(modifier: Modifier = Modifier) {
  val colors = PratishthanThemeTokens.colors
  val goldColor = colors.goldenBorder
  val saffronColor = MaterialTheme.colorScheme.primary

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(22.dp)
  ) {
    val midX = size.width / 2f
    val midY = size.height / 2f

    drawLine(
      brush = Brush.horizontalGradient(
        colors = listOf(Color.Transparent, goldColor),
        startX = 0f,
        endX = midX - 20.dp.toPx()
      ),
      start = Offset(0f, midY),
      end = Offset(midX - 18.dp.toPx(), midY),
      strokeWidth = 1.2.dp.toPx()
    )
    drawLine(
      brush = Brush.horizontalGradient(
        colors = listOf(goldColor, Color.Transparent),
        startX = midX + 20.dp.toPx(),
        endX = size.width
      ),
      start = Offset(midX + 18.dp.toPx(), midY),
      end = Offset(size.width, midY),
      strokeWidth = 1.2.dp.toPx()
    )

    val diamondSize = 6.dp.toPx()
    val diamond = Path().apply {
      moveTo(midX, midY - diamondSize)
      lineTo(midX + diamondSize, midY)
      lineTo(midX, midY + diamondSize)
      lineTo(midX - diamondSize, midY)
      close()
    }
    drawPath(path = diamond, color = saffronColor)
  }
}

@Composable
fun SplashOverlay(
  visible: Boolean,
  onDismiss: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  var animateIn by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    animateIn = true
  }

  val scale by animateFloatAsState(
    targetValue = if (animateIn) 1f else 0.9f,
    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    label = "splash_scale"
  )
  val alpha by animateFloatAsState(
    targetValue = if (animateIn) 1f else 0f,
    animationSpec = tween(durationMillis = 550),
    label = "splash_alpha"
  )

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(200)),
    exit = fadeOut(tween(450))
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              colors.saffronTint,
              colors.creamBackground,
              colors.saffronTint.copy(alpha = 0.7f)
            )
          )
        )
        .clickable(onClick = onDismiss)
        .testTag("splash_overlay"),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 380.dp)
          .padding(28.dp)
          .scale(scale)
          .alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        PratishthanLogoEmblem(
          modifier = Modifier.fillMaxWidth(0.84f)
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
          text = ParikramaData.TRUST_NAME,
          style = MaterialTheme.typography.headlineMedium,
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = ParikramaData.TRUST_TAGLINE,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        MilestoneBadge()

        Spacer(modifier = Modifier.height(24.dp))

        Text(
          text = ParikramaData.TRUST_REGISTRATION,
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}
