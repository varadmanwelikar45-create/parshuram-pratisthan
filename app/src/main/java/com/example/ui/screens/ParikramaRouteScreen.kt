package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ParikramaData
import com.example.data.ParikramaStop
import com.example.data.StopCategory
import com.example.data.VisitedStopRecord
import com.example.ui.state.UiState
import com.example.ui.theme.PratishthanThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParikramaRouteScreen(
  innerPadding: PaddingValues,
  selectedStop: ParikramaStop?,
  visitedStopsState: UiState<Map<Int, VisitedStopRecord>>,
  stopActionMessage: String?,
  onSelectStop: (ParikramaStop?) -> Unit,
  onToggleStopVisited: (ParikramaStop, Boolean, String?) -> Unit,
  onOpenAiGuide: () -> Unit,
  onAskAboutStop: (ParikramaStop) -> Unit,
  onOpenParikramaRegistration: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val scrollState = rememberScrollState()
  val stops = ParikramaData.stops

  var mapContainerCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
  val badgeCenters = remember { mutableStateMapOf<Int, Offset>() }

  var listVisible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    listVisible = true
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
      .padding(innerPadding)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.TopCenter)
        .verticalScroll(scrollState)
        .padding(bottom = 24.dp)
    ) {
      // Open Flowing Header (No rectangular box)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                colors.saffronTint.copy(alpha = 0.85f),
                colors.creamBackground
              )
            )
          )
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("parikrama_header_card")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = ParikramaData.PARIKRAMA_TITLE,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.maroonHeading,
            modifier = Modifier.weight(1f)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .clickable(onClick = onOpenAiGuide)
              .testTag("parikrama_open_ai_guide"),
            shape = RoundedCornerShape(50),
            color = colors.whiteCard,
            border = BorderStroke(1.dp, colors.goldenBorder)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "मार्गदर्शक",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "मार्गदर्शक",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.maroonHeading
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = ParikramaData.PARIKRAMA_ROUTE_SUMMARY,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(14.dp))

        // Two Prominent Options for Parikrama Marg
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .testTag("parikrama_option_view_route"),
            shape = RoundedCornerShape(24.dp),
            color = colors.maroonHeading
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = Icons.Filled.TempleHindu,
                contentDescription = null,
                tint = colors.goldenHighlightTint,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "परिक्रमेचा मार्ग पाहा",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
              )
            }
          }

          Surface(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(24.dp))
              .clickable(onClick = onOpenParikramaRegistration)
              .testTag("parikrama_option_register"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 2.dp
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Flag,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "नोंदणी लवकरच",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Start,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Filled.TouchApp,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "माहितीसाठी टप्प्यावर टॅप करा",
            style = MaterialTheme.typography.labelMedium,
            color = colors.warmBrownBody
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Winding Zig-Zag Pilgrimage Road Map with Open Floating Pill Stops
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp)
          .onGloballyPositioned { coords ->
            mapContainerCoordinates = coords
          }
          .testTag("parikrama_zigzag_map")
      ) {
        val roadAuraColor = colors.goldenHighlightTint.copy(alpha = 0.85f)
        val roadInnerColor = colors.creamBackground
        val roadDashColor = MaterialTheme.colorScheme.primary

        Canvas(modifier = Modifier.matchParentSize()) {
          val orderedCenters = stops.mapNotNull { badgeCenters[it.number] }
          if (orderedCenters.size >= 2) {
            val windingPath = Path().apply {
              moveTo(orderedCenters.first().x, orderedCenters.first().y)
              for (i in 0 until orderedCenters.lastIndex) {
                val start = orderedCenters[i]
                val end = orderedCenters[i + 1]
                val midY = (start.y + end.y) / 2f
                cubicTo(
                  start.x, midY,
                  end.x, midY,
                  end.x, end.y
                )
              }
            }

            drawPath(
              path = windingPath,
              color = roadAuraColor,
              style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
              path = windingPath,
              color = roadInnerColor,
              style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
              path = windingPath,
              color = roadDashColor,
              style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 14f), 0f)
              )
            )
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
          stops.forEachIndexed { index, stop ->
            val isLeftAligned = index % 2 == 0
            val isSelected = selectedStop?.number == stop.number

            AnimatedVisibility(
              visible = listVisible,
              enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 })
            ) {
              ZigZagStopRow(
                stop = stop,
                isLeftAligned = isLeftAligned,
                isSelected = isSelected,
                onBadgePositioned = { badgeCoords ->
                  val parentCoords = mapContainerCoordinates
                  if (parentCoords != null && parentCoords.isAttached && badgeCoords.isAttached) {
                    val centerInBadge = Offset(
                      badgeCoords.size.width / 2f,
                      badgeCoords.size.height / 2f
                    )
                    badgeCenters[stop.number] = parentCoords.localPositionOf(badgeCoords, centerInBadge)
                  }
                },
                onClick = { onSelectStop(stop) }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Open Devotional Footer Ribbon
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.saffronTint.copy(alpha = 0.72f))
          .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = Icons.Filled.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "श्री परशुराम भगवान की जय • श्री क्षेत्र जानापाव महाआरती",
          style = MaterialTheme.typography.titleSmall,
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )
      }
    }
  }

  // Bottom Sheet for Stop Details with Previous / Next Stop Navigation
  if (selectedStop != null) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { onSelectStop(null) },
      sheetState = sheetState,
      containerColor = colors.creamBackground,
      contentColor = colors.maroonHeading,
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
      StopDetailBottomSheetContent(
        stop = selectedStop,
        totalStops = stops.size,
        onClose = { onSelectStop(null) },
        onPrevious = {
          val prevIndex = selectedStop.number - 2
          if (prevIndex >= 0) onSelectStop(stops[prevIndex])
        },
        onNext = {
          val nextIndex = selectedStop.number
          if (nextIndex < stops.size) onSelectStop(stops[nextIndex])
        },
        onAskAboutStop = { onAskAboutStop(selectedStop) }
      )
    }
  }
}

@Composable
private fun ZigZagStopRow(
  stop: ParikramaStop,
  isLeftAligned: Boolean,
  isSelected: Boolean,
  onBadgePositioned: (LayoutCoordinates) -> Unit,
  onClick: () -> Unit
) {
  val isLandmark = stop.category == StopCategory.ORIGIN ||
    stop.category == StopCategory.FINAL_DESTINATION ||
    stop.category == StopCategory.JYOTIRLING ||
    stop.category == StopCategory.SHAKTIPEETH

  val badgeScale by animateFloatAsState(
    targetValue = if (isSelected) 1.09f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "badge_scale_${stop.number}"
  )

  val stopIcon = iconForStop(stop)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    if (isLeftAligned) {
      Spacer(modifier = Modifier.width(4.dp))
      NumberedNodeBadge(
        number = stop.number,
        isMilestoneStop = stop.number == 1 || stop.number == 17,
        isLandmark = isLandmark,
        scale = badgeScale,
        onGloballyPositioned = onBadgePositioned,
        onClick = onClick
      )
      Spacer(modifier = Modifier.width(12.dp))
      StopFloatingPill(
        stop = stop,
        icon = stopIcon,
        isSelected = isSelected,
        alignEnd = false,
        modifier = Modifier.weight(1f),
        onClick = onClick
      )
      Spacer(modifier = Modifier.width(18.dp))
    } else {
      Spacer(modifier = Modifier.width(18.dp))
      StopFloatingPill(
        stop = stop,
        icon = stopIcon,
        isSelected = isSelected,
        alignEnd = true,
        modifier = Modifier.weight(1f),
        onClick = onClick
      )
      Spacer(modifier = Modifier.width(12.dp))
      NumberedNodeBadge(
        number = stop.number,
        isMilestoneStop = stop.number == 1 || stop.number == 17,
        isLandmark = isLandmark,
        scale = badgeScale,
        onGloballyPositioned = onBadgePositioned,
        onClick = onClick
      )
      Spacer(modifier = Modifier.width(4.dp))
    }
  }
}

@Composable
private fun NumberedNodeBadge(
  number: Int,
  isMilestoneStop: Boolean,
  isLandmark: Boolean,
  scale: Float,
  onGloballyPositioned: (LayoutCoordinates) -> Unit,
  onClick: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val fillBrush = when {
    isMilestoneStop -> Brush.linearGradient(
      colors = listOf(colors.maroonHeading, MaterialTheme.colorScheme.primary)
    )
    isLandmark -> Brush.linearGradient(
      colors = listOf(MaterialTheme.colorScheme.primary, colors.richGold)
    )
    else -> Brush.linearGradient(
      colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
    )
  }

  Surface(
    modifier = Modifier
      .size(52.dp)
      .scale(scale)
      .onGloballyPositioned(onGloballyPositioned)
      .clip(CircleShape)
      .clickable(onClick = onClick)
      .testTag("parikrama_node_badge_$number"),
    shape = CircleShape,
    shadowElevation = 5.dp,
    border = BorderStroke(2.5.dp, colors.creamBackground),
    color = Color.Transparent
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(fillBrush),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = ParikramaData.toDevanagariDigits(number),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = Color.White
      )
    }
  }
}

@Composable
private fun StopFloatingPill(
  stop: ParikramaStop,
  icon: ImageVector,
  isSelected: Boolean,
  alignEnd: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val pillColor = if (stop.number == 1 || stop.number == 17) {
    colors.saffronTint
  } else {
    colors.whiteCard.copy(alpha = 0.9f)
  }

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(24.dp))
      .clickable(onClick = onClick)
      .testTag("parikrama_stop_card_${stop.number}"),
    shape = RoundedCornerShape(24.dp),
    color = pillColor,
    shadowElevation = if (isSelected) 4.dp else 1.dp,
    border = if (isSelected) {
      BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
      BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.55f))
    }
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
      if (!alignEnd) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
      }
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start
      ) {
        Text(
          text = stop.name,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading,
          textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
        )
        Text(
          text = stop.category.labelMarathi,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          textAlign = if (alignEnd) TextAlign.End else TextAlign.Start
        )
      }
      if (alignEnd) {
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

@Composable
private fun StopDetailBottomSheetContent(
  stop: ParikramaStop,
  totalStops: Int,
  onClose: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onAskAboutStop: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 20.dp)
      .padding(bottom = 24.dp)
      .testTag("parikrama_stop_detail_sheet")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = colors.saffronTint,
        border = BorderStroke(1.dp, colors.goldenBorder)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = iconForStop(stop),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "टप्पा ${ParikramaData.toDevanagariDigits(stop.number)} / ${ParikramaData.toDevanagariDigits(totalStops)} • ${stop.category.labelMarathi}",
            style = MaterialTheme.typography.labelMedium,
            color = colors.maroonHeading
          )
        }
      }

      IconButton(
        onClick = onClose,
        modifier = Modifier.testTag("sheet_close_button")
      ) {
        Icon(
          imageVector = Icons.Filled.Close,
          contentDescription = "बंद करा",
          tint = colors.maroonHeading,
          modifier = Modifier.size(22.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = stop.name,
      style = MaterialTheme.typography.headlineSmall,
      color = colors.maroonHeading
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = stop.regionTag,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = stop.description,
      style = MaterialTheme.typography.bodyLarge,
      color = colors.warmBrownBody
    )

    Spacer(modifier = Modifier.height(16.dp))

    OutlinedButton(
      onClick = onAskAboutStop,
      modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .testTag("sheet_ask_ai_button"),
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = colors.saffronTint.copy(alpha = 0.4f),
        contentColor = colors.maroonHeading
      )
    ) {
      Icon(
        imageVector = Icons.Filled.AutoAwesome,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "या टप्प्याविषयी अधिक विचारा",
        style = MaterialTheme.typography.labelLarge
      )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      OutlinedButton(
        onClick = onPrevious,
        enabled = stop.number > 1,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("sheet_previous_stop_button"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(
          1.dp,
          if (stop.number > 1) colors.goldenBorder else colors.goldenBorder.copy(alpha = 0.4f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "मागील टप्पा", style = MaterialTheme.typography.labelLarge)
      }

      Button(
        onClick = onNext,
        enabled = stop.number < totalStops,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("sheet_next_stop_button"),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = colors.maroonHeading,
          contentColor = Color.White
        )
      ) {
        Text(text = "पुढील टप्पा", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
      }
    }
  }
}

private fun iconForStop(stop: ParikramaStop): ImageVector {
  return when {
    stop.number == 1 || stop.number == 17 -> Icons.Filled.Flag
    stop.number == 16 -> Icons.Filled.Water
    stop.category == StopCategory.JYOTIRLING ||
      stop.category == StopCategory.SHAKTIPEETH ||
      stop.category == StopCategory.SANCTUARY -> Icons.Filled.TempleHindu
    else -> Icons.Filled.Place
  }
}
