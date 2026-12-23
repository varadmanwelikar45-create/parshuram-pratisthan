package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import com.example.data.ParikramaData
import com.example.ui.components.FacebookFollowStrip
import com.example.ui.components.InstagramFollowStrip
import com.example.ui.components.TempleArchDivider
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun ContactScreen(
  innerPadding: PaddingValues,
  signedInEmail: String?,
  signedInName: String?,
  onSignOut: () -> Unit,
  onNavigateToJoin: () -> Unit,
  onNavigateToRoute: () -> Unit,
  isAdmin: Boolean = false,
  onOpenAdminPanel: () -> Unit = {}
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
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
        .padding(bottom = 28.dp)
    ) {
      // Open Gradient Header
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
          .padding(horizontal = 20.dp, vertical = 20.dp)
      ) {
        Text(
          text = "संपर्क व कार्यालय माहिती",
          style = MaterialTheme.typography.headlineMedium,
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "${ParikramaData.TRUST_NAME} • ${ParikramaData.TRUST_TAGLINE}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary
        )
      }

      // Open Hairline-Separated Trust Information List (Removed नोंदणी क्रमांक & परिक्रमा आरंभस्थान; added phone contact)
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("contact_details_card")
      ) {
        ContactInfoRow(
          icon = Icons.Filled.TempleHindu,
          label = "संस्था",
          value = ParikramaData.TRUST_NAME
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = colors.goldenBorder.copy(alpha = 0.55f)
        )
        ContactInfoRow(
          icon = Icons.Filled.Call,
          label = "संपर्क",
          value = ParikramaData.CONTACT_PHONE_DISPLAY,
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              val dialIntent = Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:${ParikramaData.CONTACT_PHONE_RAW}")
              )
              runCatching { context.startActivity(dialIntent) }
            }
            .padding(vertical = 4.dp)
            .testTag("contact_phone_row")
        )
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 12.dp),
          color = colors.goldenBorder.copy(alpha = 0.55f)
        )
        ContactInfoRow(
          icon = Icons.Filled.Flag,
          label = "अंतिम तीर्थक्षेत्र",
          value = "श्री क्षेत्र जानापाव (मध्य प्रदेश) — भगवान श्री परशुराम जन्मस्थान"
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Instagram Link with Logo
      InstagramFollowStrip(
        modifier = Modifier.padding(horizontal = 20.dp)
      )

      Spacer(modifier = Modifier.height(10.dp))

      // Facebook Link with Logo
      FacebookFollowStrip(
        modifier = Modifier.padding(horizontal = 20.dp)
      )

      Spacer(modifier = Modifier.height(22.dp))

      // Open Pill Action Cluster for Call & Share
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(colors.saffronTint.copy(alpha = 0.6f))
          .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = "संपर्क व माहिती प्रसार",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
        Text(
          text = "अधिक माहितीसाठी थेट कॉल करा किंवा इतर भक्तांना परिक्रमेची माहिती शेअर करा.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody
        )

        Button(
          onClick = {
            val dialIntent = Intent(
              Intent.ACTION_DIAL,
              Uri.parse("tel:${ParikramaData.CONTACT_PHONE_RAW}")
            )
            runCatching { context.startActivity(dialIntent) }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("contact_call_button"),
          shape = RoundedCornerShape(25.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
          )
        ) {
          Icon(
            imageVector = Icons.Filled.Call,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "कॉल करा: ${ParikramaData.CONTACT_PHONE_DISPLAY}",
            style = MaterialTheme.typography.labelLarge
          )
        }

        OutlinedButton(
          onClick = {
            val shareText = buildString {
              appendLine("🙏 ${ParikramaData.TRUST_NAME}")
              appendLine(ParikramaData.TRUST_MILESTONE)
              appendLine()
              appendLine("🚩 ${ParikramaData.PARIKRAMA_TITLE}")
              appendLine("मार्ग: ${ParikramaData.PARIKRAMA_ROUTE_SUMMARY}")
              appendLine("📞 संपर्क: ${ParikramaData.CONTACT_PHONE_DISPLAY}")
              appendLine("Instagram: ${ParikramaData.INSTAGRAM_URL}")
              appendLine("Facebook: ${ParikramaData.FACEBOOK_URL}")
              appendLine()
              append(ParikramaData.TRUST_TAGLINE)
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
              type = "text/plain"
              putExtra(Intent.EXTRA_SUBJECT, ParikramaData.PARIKRAMA_TITLE)
              putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "माहिती शेअर करा"))
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("contact_share_button"),
          shape = RoundedCornerShape(25.dp),
          border = BorderStroke(1.dp, colors.goldenBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
        ) {
          Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "परिक्रमा माहिती शेअर करा", style = MaterialTheme.typography.labelLarge)
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      TempleArchDivider(modifier = Modifier.padding(horizontal = 24.dp))

      Spacer(modifier = Modifier.height(16.dp))

      // Quick Navigation Pill Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        OutlinedButton(
          onClick = onNavigateToRoute,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("contact_route_button"),
          shape = RoundedCornerShape(24.dp),
          border = BorderStroke(1.dp, colors.goldenBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
        ) {
          Icon(
            imageVector = Icons.Filled.Route,
            contentDescription = null,
            modifier = Modifier.size(17.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "परिक्रमा मार्ग", style = MaterialTheme.typography.labelMedium)
        }

        Button(
          onClick = onNavigateToJoin,
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("contact_join_button"),
          shape = RoundedCornerShape(24.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
          )
        ) {
          Icon(
            imageVector = Icons.Filled.GroupAdd,
            contentDescription = null,
            modifier = Modifier.size(17.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "सहभागी व्हा", style = MaterialTheme.typography.labelMedium)
        }
      }

      // Restricted Admin Panel entry (visible ONLY to authorized administrators)
      if (isAdmin) {
        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = onOpenAdminPanel,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(50.dp)
            .testTag("open_admin_panel_button"),
          shape = RoundedCornerShape(25.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = colors.maroonHeading,
            contentColor = Color.White
          )
        ) {
          Icon(
            imageVector = Icons.Filled.AdminPanelSettings,
            contentDescription = null,
            tint = colors.goldenHighlightTint,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "प्रशासन पॅनेल (Admin) उघडा",
            style = MaterialTheme.typography.labelLarge
          )
        }
      }

      // Signed-In Account Strip with Sign Out
      if (!signedInEmail.isNullOrBlank() || !signedInName.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
          shape = RoundedCornerShape(20.dp),
          color = colors.whiteCard.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.65f))
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Filled.AccountCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              if (!signedInName.isNullOrBlank()) {
                Text(
                  text = signedInName,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  color = colors.maroonHeading
                )
              }
              if (!signedInEmail.isNullOrBlank()) {
                Text(
                  text = signedInEmail,
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.mutedBrown
                )
              }
            }
            OutlinedButton(
              onClick = onSignOut,
              modifier = Modifier
                .height(48.dp)
                .testTag("sign_out_button"),
              shape = RoundedCornerShape(24.dp),
              border = BorderStroke(1.dp, colors.goldenBorder),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = "बाहेर पडा", style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ContactInfoRow(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(colors.saffronTint),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = colors.mutedBrown
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.maroonHeading
      )
    }
  }
}
