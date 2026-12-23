package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ParikramaData
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun TempleDonationSection(
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
  var showFullQr by remember { mutableStateOf(false) }
  var copiedUpi by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            colors.saffronTint.copy(alpha = 0.72f),
            colors.creamBackground.copy(alpha = 0.9f),
            colors.saffronTint.copy(alpha = 0.55f)
          )
        )
      )
      .padding(horizontal = 20.dp, vertical = 22.dp)
      .testTag("mandir_donation_section"),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Filled.TempleHindu,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = ParikramaData.MANDIR_DONATION_TITLE,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = colors.maroonHeading,
        textAlign = TextAlign.Center
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    Text(
      text = ParikramaData.MANDIR_DONATION_APPEAL,
      style = MaterialTheme.typography.bodyLarge,
      color = colors.warmBrownBody,
      textAlign = TextAlign.Center
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Clean QR Frame keeping exact 1170:1600 aspect ratio and white background for reliable scanning
    Surface(
      modifier = Modifier
        .widthIn(max = 280.dp)
        .fillMaxWidth(0.78f)
        .clip(RoundedCornerShape(20.dp))
        .clickable { showFullQr = true }
        .testTag("mandir_donation_qr_image"),
      shape = RoundedCornerShape(20.dp),
      color = Color.White,
      shadowElevation = 6.dp,
      border = BorderStroke(1.5.dp, colors.goldenBorder)
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
          painter = painterResource(id = R.drawable.mandir_donation_qr),
          contentDescription = "श्री परशुराम मंदिर बांधकाम सहकार्य UPI QR कोड",
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1170f / 1600f)
            .padding(4.dp)
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(colors.creamBackground.copy(alpha = 0.75f))
            .padding(vertical = 6.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Filled.ZoomIn,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "मोठ्या आकारात पाहण्यासाठी टॅप करा",
            style = MaterialTheme.typography.labelSmall,
            color = colors.maroonHeading
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // UPI ID copy pill
    Surface(
      modifier = Modifier
        .clip(RoundedCornerShape(50))
        .clickable {
          val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
          clipboard?.setPrimaryClip(
            ClipData.newPlainText("UPI ID", ParikramaData.MANDIR_DONATION_UPI_ID)
          )
          copiedUpi = true
          Toast.makeText(context, "UPI आयडी कॉपी केला आहे", Toast.LENGTH_SHORT).show()
        }
        .testTag("copy_upi_button"),
      shape = RoundedCornerShape(50),
      color = colors.whiteCard,
      border = BorderStroke(1.dp, colors.goldenBorder)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "UPI: ${ParikramaData.MANDIR_DONATION_UPI_ID}",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = if (copiedUpi) Icons.Filled.Check else Icons.Filled.ContentCopy,
          contentDescription = "UPI आयडी कॉपी करा",
          tint = if (copiedUpi) colors.success else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
      }
    }

    AnimatedVisibility(visible = copiedUpi) {
      Text(
        text = "UPI आयडी कॉपी केला आहे",
        style = MaterialTheme.typography.labelSmall,
        color = colors.success,
        modifier = Modifier.padding(top = 6.dp)
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    Button(
      onClick = {
        val upiUri = Uri.parse(
          "upi://pay?pa=${Uri.encode(ParikramaData.MANDIR_DONATION_UPI_ID)}" +
            "&pn=${Uri.encode(ParikramaData.MANDIR_DONATION_PAYEE)}" +
            "&tn=${Uri.encode("Shri Parshuram Mandir Bandhkam Sahkarya")}" +
            "&cu=INR"
        )
        val upiIntent = Intent(Intent.ACTION_VIEW, upiUri)
        val started = runCatching {
          context.startActivity(upiIntent)
        }.isSuccess
        if (!started) {
          Toast.makeText(
            context,
            "कृपया QR कोड स्कॅन करा किंवा UPI आयडी कॉपी करा",
            Toast.LENGTH_SHORT
          ).show()
        }
      },
      modifier = Modifier
        .fillMaxWidth()
        .height(50.dp)
        .testTag("upi_pay_button"),
      shape = RoundedCornerShape(25.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
      )
    ) {
      Icon(
        imageVector = Icons.Filled.Payments,
        contentDescription = null,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "UPI द्वारे मदत पाठवा",
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
      )
    }
  }

  if (showFullQr) {
    Dialog(
      onDismissRequest = { showFullQr = false },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.88f))
          .clickable { showFullQr = false }
          .padding(20.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White
          ) {
            Image(
              painter = painterResource(id = R.drawable.mandir_donation_qr),
              contentDescription = "श्री परशुराम मंदिर बांधकाम सहकार्य UPI QR कोड",
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1170f / 1600f)
                .padding(8.dp)
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          IconButton(
            onClick = { showFullQr = false },
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.18f))
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = "बंद करा",
              tint = Color.White
            )
          }
        }
      }
    }
  }
}

@Composable
fun InstagramFollowStrip(
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .clickable {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ParikramaData.INSTAGRAM_URL))
        val opened = runCatching {
          context.startActivity(intent)
        }.isSuccess
        if (!opened) {
          Toast.makeText(context, "Instagram लिंक उघडता आली नाही", Toast.LENGTH_SHORT).show()
        }
      }
      .testTag("instagram_follow_button"),
    shape = RoundedCornerShape(22.dp),
    color = colors.whiteCard,
    border = BorderStroke(1.dp, colors.goldenBorder),
    shadowElevation = 2.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Image(
        painter = painterResource(id = R.drawable.ic_instagram),
        contentDescription = "Instagram लोगो",
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(10.dp))
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Instagram वर फॉलो करा",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
        Text(
          text = ParikramaData.INSTAGRAM_HANDLE,
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = "Instagram उघडा",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}

@Composable
fun FacebookFollowStrip(
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .clickable {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ParikramaData.FACEBOOK_URL))
        val opened = runCatching {
          context.startActivity(intent)
        }.isSuccess
        if (!opened) {
          Toast.makeText(context, "Facebook लिंक उघडता आली नाही", Toast.LENGTH_SHORT).show()
        }
      }
      .testTag("facebook_follow_button"),
    shape = RoundedCornerShape(22.dp),
    color = colors.whiteCard,
    border = BorderStroke(1.dp, colors.goldenBorder),
    shadowElevation = 2.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Image(
        painter = painterResource(id = R.drawable.ic_facebook),
        contentDescription = "Facebook लोगो",
        modifier = Modifier
          .size(42.dp)
          .clip(RoundedCornerShape(10.dp))
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Facebook वर फॉलो करा",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
        Text(
          text = ParikramaData.FACEBOOK_LABEL,
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = "Facebook उघडा",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp)
      )
    }
  }
}
