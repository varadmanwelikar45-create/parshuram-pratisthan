package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ParikramaData
import com.example.ui.components.EditorialQuoteBand
import com.example.ui.components.FacebookFollowStrip
import com.example.ui.components.InstagramFollowStrip
import com.example.ui.components.PratishthanLogoEmblem
import com.example.ui.components.TempleArchDivider
import com.example.ui.components.TempleDonationSection
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun HomeScreen(
  innerPadding: PaddingValues,
  visitedStopCount: Int,
  onNavigateToRoute: () -> Unit,
  onNavigateToAbout: () -> Unit,
  onNavigateToJoin: () -> Unit,
  onNavigateToContact: () -> Unit,
  onNavigateToAiGuide: () -> Unit
) {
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
        .padding(bottom = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      // Open Sanctuary Header (No black box, no rectangular card wrapper)
      Box(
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
          .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          PratishthanLogoEmblem(
            modifier = Modifier.width(196.dp)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = ParikramaData.TRUST_REGISTRATION,
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedBrown,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("home_trust_registration")
          )
          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = ParikramaData.TRUST_NAME,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.maroonHeading,
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = ParikramaData.TRUST_TAGLINE,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
          )
        }
      }

      // Flowing Temple-Arch Hero Banner for Bhargav Darshan Parikrama
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
          .background(
            Brush.linearGradient(
              colors = listOf(
                colors.maroonHeading,
                MaterialTheme.colorScheme.primary
              )
            )
          )
          .testTag("hero_parikrama_card")
      ) {
        val rayColor = colors.goldenHighlightTint.copy(alpha = 0.14f)
        Canvas(modifier = Modifier.matchParentSize()) {
          val origin = Offset(size.width * 0.88f, size.height * 0.18f)
          listOf(56.dp, 96.dp, 140.dp).forEach { radius ->
            drawCircle(
              color = rayColor,
              radius = radius.toPx(),
              center = origin,
              style = Stroke(width = 1.5.dp.toPx())
            )
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(22.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.55f))
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Filled.TempleHindu,
                  contentDescription = null,
                  tint = colors.goldenHighlightTint,
                  modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "अक्षय्यतृतीया पावन यात्रा",
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.goldenHighlightTint
                )
              }
            }

            if (visitedStopCount > 0) {
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.2f)
              ) {
                Text(
                  text = "${ParikramaData.toDevanagariDigits(visitedStopCount)} / १७ दर्शन",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = ParikramaData.PARIKRAMA_TITLE,
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(verticalAlignment = Alignment.Top) {
            Icon(
              imageVector = Icons.Filled.Place,
              contentDescription = null,
              tint = colors.goldenHighlightTint,
              modifier = Modifier
                .padding(top = 3.dp)
                .size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = ParikramaData.PARIKRAMA_ROUTE_SUMMARY,
              style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
              color = colors.saffronTint
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = onNavigateToRoute,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("home_view_route_button"),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = colors.creamBackground,
              contentColor = colors.maroonHeading
            )
          ) {
            Icon(
              imageVector = Icons.Filled.Route,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "परिक्रमा मार्ग पहा",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      // Open Circular Quick Action Medallions (Replaces stacked boxy cards)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
      ) {
        QuickMedallionAction(
          title = "प्रतिष्ठान",
          subtitle = "ओळख व कार्य",
          icon = Icons.Filled.TempleHindu,
          onClick = onNavigateToAbout,
          testTag = "home_about_button",
          modifier = Modifier.weight(1f)
        )
        QuickMedallionAction(
          title = "सहभागी व्हा",
          subtitle = "संकल्प नोंदणी",
          icon = Icons.Filled.GroupAdd,
          onClick = onNavigateToJoin,
          testTag = "home_join_button",
          highlighted = true,
          modifier = Modifier.weight(1f)
        )
        QuickMedallionAction(
          title = "संपर्क",
          subtitle = "स्थान व माहिती",
          icon = Icons.Filled.Call,
          onClick = onNavigateToContact,
          testTag = "home_contact_strip",
          modifier = Modifier.weight(1f)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Open AI Guide Strip
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .clip(RoundedCornerShape(22.dp))
          .clickable(onClick = onNavigateToAiGuide)
          .testTag("home_ai_guide_button"),
        shape = RoundedCornerShape(22.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.2.dp, colors.goldenBorder),
        shadowElevation = 1.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            color = colors.saffronTint
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "परिक्रमा मार्गदर्शक",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "परिक्रमा व श्री परशुराम मार्गदर्शक",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading
            )
            Text(
              text = "१७ टप्पे, मंदिर व परिक्रमेविषयी प्रश्न विचारा",
              style = MaterialTheme.typography.bodySmall,
              color = colors.mutedBrown,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      TempleArchDivider(modifier = Modifier.padding(horizontal = 24.dp))

      Spacer(modifier = Modifier.height(16.dp))

      // Flowing Editorial Story Band directly on cream canvas
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
      ) {
        EditorialQuoteBand(
          heading = "प्रतिष्ठानची ओळख",
          body = ParikramaData.ABOUT_PARAGRAPH_1
        )
        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
          onClick = onNavigateToAbout,
          modifier = Modifier
            .align(Alignment.End)
            .testTag("home_read_more_about"),
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
          Text(
            text = "संपूर्ण माहिती वाचा",
            style = MaterialTheme.typography.labelLarge
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Shri Parshuram Mandir Construction Donation QR Section
      TempleDonationSection()

      Spacer(modifier = Modifier.height(16.dp))

      // Instagram Follow Strip
      InstagramFollowStrip(
        modifier = Modifier.padding(horizontal = 20.dp)
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Facebook Follow Strip
      FacebookFollowStrip(
        modifier = Modifier.padding(horizontal = 20.dp)
      )

      Spacer(modifier = Modifier.height(18.dp))

      // Soft Tinted Full-Width Invitation Strip (No hard card border)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.saffronTint.copy(alpha = 0.72f))
          .clickable(onClick = onNavigateToJoin)
          .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "आमच्या संकल्पनेत सहभागी व्हा",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "भार्गव दर्शन परिक्रमा आणि सेवा कार्यात तुमचा सहभाग नोंदवा.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.warmBrownBody,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "सहभागी व्हा",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun QuickMedallionAction(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false
) {
  val colors = PratishthanThemeTokens.colors
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp, horizontal = 4.dp)
      .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Surface(
      modifier = Modifier.size(58.dp),
      shape = CircleShape,
      color = if (highlighted) MaterialTheme.colorScheme.primary else colors.saffronTint,
      border = if (highlighted) null else BorderStroke(1.2.dp, colors.goldenBorder),
      shadowElevation = if (highlighted) 4.dp else 0.dp
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (highlighted) Color.White else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(26.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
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
