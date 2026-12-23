package com.example.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.OnboardingPurpose
import com.example.data.ParikramaData
import com.example.ui.components.PratishthanLogoEmblem
import com.example.ui.theme.PratishthanThemeTokens

private fun iconForPurpose(purpose: OnboardingPurpose): ImageVector = when (purpose) {
  OnboardingPurpose.HELP_COMMUNITY -> Icons.Filled.VolunteerActivism
  OnboardingPurpose.GET_HELP -> Icons.Filled.Call
  OnboardingPurpose.BHARGAV_DARSHAN_YATRA -> Icons.Filled.TempleHindu
  OnboardingPurpose.CONNECT_COMMUNITY -> Icons.Filled.Groups
}

@Composable
fun PurposeSelectionScreen(
  userName: String,
  isSaving: Boolean,
  errorMessage: String?,
  initialSelected: Set<OnboardingPurpose> = emptySet(),
  onContinue: (Set<OnboardingPurpose>) -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val scrollState = rememberScrollState()
  var selectedPurposes by remember(initialSelected) { mutableStateOf(initialSelected) }
  val allSelected = selectedPurposes.size == OnboardingPurpose.entries.size

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            colors.saffronTint,
            colors.creamBackground,
            colors.creamBackground
          )
        )
      )
      .safeDrawingPadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .widthIn(max = 460.dp)
          .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Spacer(modifier = Modifier.height(6.dp))

        PratishthanLogoEmblem(
          modifier = Modifier.fillMaxWidth(0.42f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (userName.isNotBlank()) {
          Text(
            text = "नमस्कार, ${userName.trim()}!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(4.dp))
        }

        Text(
          text = "आपण इथे कशासाठी आलात?",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "कृपया आपला उद्देश निवडा (तुम्ही एकापेक्षा जास्त किंवा सर्व पर्याय निवडू शकता):",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Select All / Clear All toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(
            onClick = {
              if (!isSaving) {
                selectedPurposes = if (allSelected) {
                  emptySet()
                } else {
                  OnboardingPurpose.entries.toSet()
                }
              }
            },
            modifier = Modifier.testTag("purpose_select_all_button")
          ) {
            Icon(
              imageVector = Icons.Filled.DoneAll,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (allSelected) "सर्व निवड काढा" else "सर्व निवडा",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OnboardingPurpose.entries.forEachIndexed { idx, purpose ->
            val selected = purpose in selectedPurposes
            PurposeOptionCard(
              purpose = purpose,
              icon = iconForPurpose(purpose),
              selected = selected,
              onClick = {
                if (!isSaving) {
                  selectedPurposes = if (selected) {
                    selectedPurposes - purpose
                  } else {
                    selectedPurposes + purpose
                  }
                }
              },
              testTag = "purpose_option_$idx"
            )
          }
        }

        if (errorMessage != null) {
          Spacer(modifier = Modifier.height(14.dp))
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer
          ) {
            Text(
              text = errorMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(12.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
      }

      // Bottom Primary Action Button
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 460.dp)
          .padding(top = 8.dp)
      ) {
        val countText = if (selectedPurposes.isNotEmpty()) {
          "पुढे जा (${ParikramaData.toDevanagariDigits(selectedPurposes.size)} निवडले)"
        } else {
          "पुढे जा"
        }

        Button(
          onClick = {
            if (selectedPurposes.isNotEmpty()) {
              onContinue(selectedPurposes)
            }
          },
          enabled = selectedPurposes.isNotEmpty() && !isSaving,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("purpose_continue_button"),
          shape = RoundedCornerShape(27.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = colors.goldenBorder.copy(alpha = 0.7f),
            disabledContentColor = colors.maroonHeading.copy(alpha = 0.5f)
          ),
          elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = Color.White,
              strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "माहिती जतन होत आहे...",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          } else {
            Text(
              text = countText,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PurposeOptionCard(
  purpose: OnboardingPurpose,
  icon: ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String
) {
  val colors = PratishthanThemeTokens.colors
  val containerColor by animateColorAsState(
    targetValue = if (selected) colors.saffronTint else colors.whiteCard,
    label = "purpose_card_bg"
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primary else colors.goldenBorder,
    label = "purpose_card_border"
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
    shadowElevation = if (selected) 3.dp else 1.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(
            if (selected) MaterialTheme.colorScheme.primary else colors.saffronTint
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) Color.White else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = purpose.labelMarathi,
          style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
          ),
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = purpose.subtitleMarathi,
          style = MaterialTheme.typography.bodySmall,
          color = colors.warmBrownBody
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      // Checkbox-style multi-select indicator
      Surface(
        modifier = Modifier.size(24.dp),
        shape = RoundedCornerShape(7.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        border = BorderStroke(
          width = 1.8.dp,
          color = if (selected) MaterialTheme.colorScheme.primary else colors.goldenBorder
        )
      ) {
        if (selected) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = "निवडलेले",
              tint = Color.White,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}
