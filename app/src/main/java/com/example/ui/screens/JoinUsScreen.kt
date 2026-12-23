package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CommunityProfileRecord
import com.example.data.ParikramaData
import com.example.data.ParshuramSevakRecord
import com.example.data.SEVAK_CONTRIBUTION_OPTIONS
import com.example.data.decodeBase64ToImageBitmap
import com.example.data.extractInitials
import com.example.ui.state.SevakFormState
import com.example.ui.theme.PratishthanThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JoinUsScreen(
  innerPadding: PaddingValues,
  sevakFormState: SevakFormState,
  mySevakRegistrations: List<ParshuramSevakRecord>,
  myProfile: CommunityProfileRecord?,
  isUpdatingPhoto: Boolean,
  photoErrorMessage: String?,
  onNameChanged: (String) -> Unit,
  onMobileChanged: (String) -> Unit,
  onEmailChanged: (String) -> Unit,
  onAddressChanged: (String) -> Unit,
  onDistrictChanged: (String) -> Unit,
  onCityChanged: (String) -> Unit,
  onToggleContributionArea: (String) -> Unit,
  onOtherNoteChanged: (String) -> Unit,
  onSubmit: () -> Unit,
  onUploadProfilePhoto: (Uri, () -> Unit) -> Unit,
  onDismissSuccessAndOpenProfile: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val scrollState = rememberScrollState()
  val focusManager = LocalFocusManager.current

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onUploadProfilePhoto(uri) {
        onDismissSuccessAndOpenProfile()
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
      .padding(innerPadding)
      .imePadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 640.dp)
        .align(Alignment.TopCenter)
        .verticalScroll(scrollState)
        .padding(bottom = 28.dp)
    ) {
      // Open Devotional Header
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
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.GroupAdd,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (myProfile != null) {
                "प्रोफाइल माहिती अपडेट करा"
              } else {
                "परशुराम प्रतिष्ठानात सहभागी व्हा"
              },
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading
            )
            Text(
              text = ParikramaData.TRUST_NAME,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "एकदाच माहिती भरा — तुमची सहभागी नोंदणी पूर्ण होताच तुमची समुदाय प्रोफाइल आपोआप तयार होईल.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody
        )
      }

      // Separate Parshuram Sevak Registration Form
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("sevak_form_container"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        val fieldColors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = colors.goldenBorder,
          focusedLabelColor = MaterialTheme.colorScheme.primary,
          unfocusedLabelColor = colors.mutedBrown,
          cursorColor = MaterialTheme.colorScheme.primary,
          focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
          unfocusedLeadingIconColor = colors.mutedBrown,
          focusedContainerColor = colors.whiteCard,
          unfocusedContainerColor = colors.whiteCard.copy(alpha = 0.85f)
        )

        OutlinedTextField(
          value = sevakFormState.fullName,
          onValueChange = onNameChanged,
          label = { Text("पूर्ण नाव *") },
          placeholder = { Text("तुमचे पूर्ण नाव टाका") },
          leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
          isError = sevakFormState.fullNameError != null,
          supportingText = sevakFormState.fullNameError?.let { msg -> { Text(msg) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
          ),
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sevak_name_input")
        )

        OutlinedTextField(
          value = sevakFormState.mobileNumber,
          onValueChange = onMobileChanged,
          label = { Text("मोबाईल नंबर *") },
          placeholder = { Text("१० अंकी मोबाईल नंबर") },
          leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
          isError = sevakFormState.mobileError != null,
          supportingText = sevakFormState.mobileError?.let { msg -> { Text(msg) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
          ),
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sevak_mobile_input")
        )

        OutlinedTextField(
          value = sevakFormState.email,
          onValueChange = onEmailChanged,
          label = { Text("ई-मेल (ऐच्छिक)") },
          placeholder = { Text("उदा. name@example.com") },
          leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
          isError = sevakFormState.emailError != null,
          supportingText = sevakFormState.emailError?.let { msg -> { Text(msg) } },
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
          ),
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sevak_email_input")
        )

        OutlinedTextField(
          value = sevakFormState.address,
          onValueChange = onAddressChanged,
          label = { Text("संपूर्ण पत्ता *") },
          placeholder = { Text("घर क्र., परिसर, पिनकोड") },
          leadingIcon = { Icon(Icons.Outlined.Home, contentDescription = null) },
          isError = sevakFormState.addressError != null,
          supportingText = sevakFormState.addressError?.let { msg -> { Text(msg) } },
          maxLines = 3,
          keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Next
          ),
          shape = RoundedCornerShape(16.dp),
          colors = fieldColors,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("sevak_address_input")
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedTextField(
            value = sevakFormState.district,
            onValueChange = onDistrictChanged,
            label = { Text("जिल्हा *") },
            placeholder = { Text("उदा. अहिल्यानगर") },
            leadingIcon = { Icon(Icons.Outlined.Map, contentDescription = null) },
            isError = sevakFormState.districtError != null,
            supportingText = sevakFormState.districtError?.let { msg -> { Text(msg) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Next
            ),
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier
              .weight(1f)
              .testTag("sevak_district_input")
          )

          OutlinedTextField(
            value = sevakFormState.city,
            onValueChange = onCityChanged,
            label = { Text("शहर *") },
            placeholder = { Text("शहर / गाव") },
            leadingIcon = { Icon(Icons.Outlined.LocationCity, contentDescription = null) },
            isError = sevakFormState.cityError != null,
            supportingText = sevakFormState.cityError?.let { msg -> { Text(msg) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              capitalization = KeyboardCapitalization.Words,
              imeAction = ImeAction.Done
            ),
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier
              .weight(1f)
              .testTag("sevak_city_input")
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "आपण कोणत्या प्रकारे संस्थेच्या कार्यात योगदान देऊ इच्छिता? *",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          SEVAK_CONTRIBUTION_OPTIONS.forEachIndexed { idx, option ->
            val selected = option in sevakFormState.selectedAreas
            FilterChip(
              selected = selected,
              onClick = { onToggleContributionArea(option) },
              modifier = Modifier.testTag("sevak_area_chip_$idx"),
              label = {
                Text(
                  text = option,
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                  )
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = Color.White,
                containerColor = colors.whiteCard,
                labelColor = colors.maroonHeading
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = colors.goldenBorder
              )
            )
          }
        }

        if (sevakFormState.areasError != null) {
          Text(
            text = sevakFormState.areasError,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
          )
        }

        if ("इतर" in sevakFormState.selectedAreas) {
          OutlinedTextField(
            value = sevakFormState.otherNote,
            onValueChange = onOtherNoteChanged,
            label = { Text("इतर योगदानाविषयी माहिती (ऐच्छिक)") },
            placeholder = { Text("तुम्ही कोणत्या प्रकारे मदत करू इच्छिता ते लिहा") },
            maxLines = 2,
            shape = RoundedCornerShape(16.dp),
            colors = fieldColors,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("sevak_other_note_input")
          )
        }

        if (sevakFormState.submitError != null) {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = sevakFormState.submitError,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp),
          color = colors.saffronTint.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.6f))
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "इतर सदस्यांना तुमचे नाव, मोबाईल नंबर, जिल्हा, शहर आणि फोटो दिसेल. तुमचा ई-मेल व पूर्ण पत्ता खाजगी राहील.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.warmBrownBody
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Button(
          onClick = {
            focusManager.clearFocus()
            onSubmit()
          },
          enabled = !sevakFormState.isSubmitting,
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("sevak_submit_button"),
          shape = RoundedCornerShape(27.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
          )
        ) {
          if (sevakFormState.isSubmitting) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = Color.White,
              strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "प्रोफाइल तयार होत आहे...",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          } else {
            Text(
              text = if (myProfile != null) {
                "प्रोफाइल अपडेट करा"
              } else {
                "परशुराम प्रतिष्ठानात प्रोफाइल तयार करा"
              },
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              textAlign = TextAlign.Center
            )
          }
        }

        if (mySevakRegistrations.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = colors.goldenBorder.copy(alpha = 0.6f))
          Text(
            text = "तुमची जतन केलेली माहिती",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          mySevakRegistrations.take(1).forEach { record ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              color = colors.whiteCard,
              border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.7f))
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = record.fullName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.maroonHeading
                  )
                  Text(
                    text = "${record.city}, जि. ${record.district}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    text = record.contributionAreas.joinToString(", "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedBrown
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  // Post-Creation Optional Profile Photo Step (with Skip option)
  val savedSevak = sevakFormState.submittedSevak
  if (savedSevak != null) {
    val existingBitmap = remember(myProfile?.photoBase64) {
      decodeBase64ToImageBitmap(myProfile?.photoBase64)
    }
    AlertDialog(
      onDismissRequest = {
        if (!isUpdatingPhoto) {
          onDismissSuccessAndOpenProfile()
        }
      },
      containerColor = colors.whiteCard,
      shape = RoundedCornerShape(28.dp),
      icon = {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(colors.successTint),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = colors.success,
            modifier = Modifier.size(34.dp)
          )
        }
      },
      title = {
        Text(
          text = "तुमची प्रोफाइल तयार झाली!",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "${savedSevak.fullName}, तुम्हाला हवा असल्यास प्रोफाइल फोटो जोडू शकता किंवा थेट पुढे जाऊ शकता.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.warmBrownBody,
            textAlign = TextAlign.Center
          )

          Box(
            modifier = Modifier
              .size(84.dp)
              .clip(CircleShape)
              .background(colors.saffronTint)
              .border(2.dp, colors.goldenBorder, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            if (existingBitmap != null) {
              Image(
                bitmap = existingBitmap,
                contentDescription = "प्रोफाइल फोटो",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            } else {
              Text(
                text = extractInitials(savedSevak.fullName),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
              )
            }
          }

          if (photoErrorMessage != null) {
            Text(
              text = photoErrorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center
            )
          }

          if (isUpdatingPhoto) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
              )
              Text(
                text = "फोटो सेव्ह होत आहे...",
                style = MaterialTheme.typography.labelMedium,
                color = colors.mutedBrown
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            photoPickerLauncher.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          },
          enabled = !isUpdatingPhoto,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("profile_photo_pick_button"),
          shape = RoundedCornerShape(24.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
          )
        ) {
          Icon(
            imageVector = Icons.Filled.AddAPhoto,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (existingBitmap != null) "फोटो बदला" else "प्रोफाइल फोटो जोडा",
            style = MaterialTheme.typography.labelLarge
          )
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissSuccessAndOpenProfile,
          enabled = !isUpdatingPhoto,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("profile_photo_skip_button")
        ) {
          Text(
            text = "स्किप करा",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.maroonHeading
          )
        }
      }
    )
  }
}
