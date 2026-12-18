package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ParikramaData
import com.example.ui.components.EditorialQuoteBand
import com.example.ui.components.MilestoneBadge
import com.example.ui.components.PratishthanLogoEmblem
import com.example.ui.components.TempleArchDivider
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun AboutScreen(innerPadding: PaddingValues) {
  val colors = PratishthanThemeTokens.colors
  val scrollState = rememberScrollState()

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
        .padding(bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Open Centerpiece Header with Transparent Emblem Logo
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
          .padding(horizontal = 24.dp, vertical = 22.dp)
          .testTag("about_header_card"),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "आमच्याबद्दल",
          style = MaterialTheme.typography.headlineMedium,
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.height(16.dp))
        PratishthanLogoEmblem(
          modifier = Modifier.width(220.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = ParikramaData.TRUST_NAME,
          style = MaterialTheme.typography.titleLarge,
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        MilestoneBadge()
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = ParikramaData.TRUST_REGISTRATION,
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown,
          textAlign = TextAlign.Center
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Editorial Flow Content (No stacked card blocks)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
      ) {
        EditorialQuoteBand(
          heading = "प्रवास आणि ध्येय",
          body = ParikramaData.ABOUT_PARAGRAPH_1,
          modifier = Modifier.testTag("about_paragraph_1_card")
        )

        TempleArchDivider()

        EditorialQuoteBand(
          heading = "आदर्श व उपक्रम",
          body = ParikramaData.ABOUT_PARAGRAPH_2,
          modifier = Modifier.testTag("about_paragraph_2_card")
        )
      }

      Spacer(modifier = Modifier.height(26.dp))

      // Open Three Pillars Band (Circular Medallions on Soft Saffron Tint)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.saffronTint.copy(alpha = 0.6f))
          .padding(horizontal = 16.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "प्रतिष्ठानची त्रिसूत्री",
          style = MaterialTheme.typography.titleLarge,
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          PillarMedallion(
            title = "सेवा",
            subtitle = "गरजूंपर्यंत मदत",
            icon = Icons.Filled.Favorite,
            modifier = Modifier.weight(1f)
          )
          PillarMedallion(
            title = "संस्कार",
            subtitle = "सांस्कृतिक मूल्ये",
            icon = Icons.Filled.TempleHindu,
            modifier = Modifier.weight(1f)
          )
          PillarMedallion(
            title = "संघटन",
            subtitle = "ऐक्य व सुसंवाद",
            icon = Icons.Filled.Diversity3,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
private fun PillarMedallion(
  title: String,
  subtitle: String,
  icon: ImageVector,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  Column(
    modifier = modifier.padding(horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Surface(
      modifier = Modifier.size(56.dp),
      shape = CircleShape,
      color = colors.whiteCard,
      border = BorderStroke(1.5.dp, colors.goldenBorder),
      shadowElevation = 2.dp
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(24.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = colors.maroonHeading,
      textAlign = TextAlign.Center
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = colors.mutedBrown,
      textAlign = TextAlign.Center
    )
  }
}
