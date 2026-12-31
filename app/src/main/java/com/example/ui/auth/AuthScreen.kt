package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.ParikramaData
import com.example.ui.components.PratishthanLogoEmblem
import com.example.ui.components.TempleArchDivider
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun AuthScreen(
  onAuthSuccess: () -> Unit,
  enableAutoSignIn: Boolean = true
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showAddAccountAction by remember { mutableStateOf(false) }

  LaunchedEffect(enableAutoSignIn) {
    if (enableAutoSignIn) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = onAuthSuccess,
        onUnauthenticated = {},
        scope = scope
      )
    }
  }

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
      .padding(horizontal = 28.dp, vertical = 24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      PratishthanLogoEmblem(
        modifier = Modifier.fillMaxWidth(0.76f)
      )

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = ParikramaData.TRUST_REGISTRATION,
        style = MaterialTheme.typography.bodySmall,
        color = colors.mutedBrown,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("auth_trust_registration")
      )

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = ParikramaData.TRUST_NAME,
        style = MaterialTheme.typography.headlineMedium,
        color = colors.maroonHeading,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = ParikramaData.TRUST_TAGLINE,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(26.dp))

      Text(
        text = "भार्गव दर्शन परिक्रमा मार्गदर्शक व सहभागी नोंदणी अ‍ॅपमध्ये प्रवेश करण्यासाठी कृपया Google खात्याद्वारे साइन इन करा.",
        style = MaterialTheme.typography.bodyLarge,
        color = colors.warmBrownBody,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = {
          errorMessage = null
          showAddAccountAction = false
          isLoading = true
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              showAddAccountAction = false
              onAuthSuccess()
            },
            onAuthError = { msg ->
              isLoading = false
              showAddAccountAction = false
              errorMessage = msg
            },
            onNoCredential = { msg ->
              isLoading = false
              showAddAccountAction = true
              errorMessage = msg
            },
            onAuthCancelled = {
              isLoading = false
              showAddAccountAction = false
              errorMessage = "साइन इन रद्द केले गेले. पुढे जाण्यासाठी कृपया पुन्हा प्रयत्न करा."
            },
            scope = scope
          )
        },
        enabled = !isLoading,
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("google_sign_in_button"),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = Color.White
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = Color.White,
            strokeWidth = 2.5.dp
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "साइन इन सुरू आहे...",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
        } else {
          Icon(
            imageVector = Icons.Filled.AccountCircle,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Google ने साइन इन करा",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
        }
      }

      AnimatedVisibility(visible = errorMessage != null) {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .testTag("auth_error_banner"),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.errorContainer
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              textAlign = TextAlign.Center
            )
            if (showAddAccountAction) {
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedButton(
                onClick = { openAddGoogleAccountSettings(context) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("add_google_account_button"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
              ) {
                Icon(
                  imageVector = Icons.Filled.PersonAdd,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Google खाते जोडा",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(22.dp))

      TempleArchDivider(modifier = Modifier.fillMaxWidth(0.7f))

      Spacer(modifier = Modifier.height(14.dp))

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("auth_community_invite"),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "🕉️ एक समाज, एक विचार, एक परिवार!",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "ब्राह्मण समाजाच्या एकता, संस्कार आणि प्रगतीसाठी\nश्री परशुराम प्रतिष्ठान, अहिल्यानगर\nया परिवाराशी आजच जोडले जा!",
          style = MaterialTheme.typography.bodyLarge,
          color = colors.warmBrownBody,
          textAlign = TextAlign.Center
        )
      }
    }
  }
}
