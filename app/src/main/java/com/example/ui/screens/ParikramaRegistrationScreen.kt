package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ParikramaData
import com.example.data.ParikramaRegistrationRecord
import com.example.data.TravellerInputDraft
import com.example.ui.state.ParikramaRegFormState
import com.example.ui.theme.PratishthanThemeTokens

@Suppress("UNUSED_PARAMETER")
@Composable
fun ParikramaRegistrationScreen(
  formState: ParikramaRegFormState,
  myPreviousRegistrations: List<ParikramaRegistrationRecord>,
  onTravellerCountChanged: (Int) -> Unit,
  onUpdateTraveller: (Int, (TravellerInputDraft) -> TravellerInputDraft) -> Unit,
  onSubmit: () -> Unit,
  onStartNewRegistration: () -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
  ) {
    // Open Devotional Top Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              colors.saffronTint.copy(alpha = 0.92f),
              colors.creamBackground
            )
          )
        )
        .statusBarsPadding()
        .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp)
          .align(Alignment.Center),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("parikrama_reg_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "मागे जा",
            tint = colors.maroonHeading
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "भार्गव दर्शन यात्रा २०२७",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          Text(
            text = "नोंदणी लवकरच सुरू होत आहे",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }

    HorizontalDivider(thickness = 1.dp, color = colors.goldenBorder.copy(alpha = 0.55f))

    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .verticalScroll(scrollState)
        .navigationBarsPadding()
        .padding(horizontal = 20.dp, vertical = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .testTag("yatra_registration_coming_soon_card"),
        shape = RoundedCornerShape(26.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.5.dp, colors.goldenBorder),
        shadowElevation = 2.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Box(
            modifier = Modifier
              .size(76.dp)
              .clip(CircleShape)
              .background(colors.saffronTint),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.TempleHindu,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(38.dp)
            )
          }

          Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.maroonHeading
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(
                imageVector = Icons.Filled.EventAvailable,
                contentDescription = null,
                tint = colors.goldenHighlightTint,
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = "लवकरच येत आहे",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
              )
            }
          }

          Text(
            text = "भार्गव दर्शन यात्रा २०२७ नोंदणी लवकरच सुरू होत आहे.",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading,
            textAlign = TextAlign.Center
          )

          Text(
            text = "यात्रेच्या अधिकृत तारखा आणि नोंदणी प्रक्रियेची सविस्तर माहिती लवकरच येथे उपलब्ध होईल. अधिक माहितीसाठी प्रतिष्ठानशी संपर्क साधा.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.warmBrownBody,
            textAlign = TextAlign.Center
          )

          OutlinedButton(
            onClick = {
              val dialIntent = Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:${ParikramaData.CONTACT_PHONE_RAW}")
              )
              runCatching { context.startActivity(dialIntent) }.onFailure {
                Toast.makeText(context, "कॉलिंग अ‍ॅप उपलब्ध नाही.", Toast.LENGTH_SHORT).show()
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("yatra_coming_soon_call_button"),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.goldenBorder)
          ) {
            Icon(
              imageVector = Icons.Filled.Call,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "संपर्क: ${ParikramaData.CONTACT_PHONE_DISPLAY}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
              color = colors.maroonHeading
            )
          }

          Button(
            onClick = onBack,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("yatra_coming_soon_back_button"),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = Color.White
            )
          ) {
            Text(
              text = "मागे जा",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }
      }
    }
  }
}
