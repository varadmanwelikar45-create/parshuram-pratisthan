package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Email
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.FirestoreMemberRegistration
import com.example.data.ParikramaData
import com.example.ui.state.JoinFormState
import com.example.ui.state.UiState
import com.example.ui.theme.PratishthanThemeTokens

private val sevaOptions = listOf(
  "भार्गव दर्शन परिक्रमा",
  "जन्मोत्सव नियोजन",
  "सामाजिक सेवा कार्य",
  "संस्कार व युवा संघटन"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JoinUsScreen(
  innerPadding: PaddingValues,
  formState: JoinFormState,
  registrationState: UiState<FirestoreMemberRegistration?>,
  onNameChanged: (String) -> Unit,
  onEmailChanged: (String) -> Unit,
  onMobileChanged: (String) -> Unit,
  onSevaInterestChanged: (String) -> Unit,
  onSubmit: () -> Unit,
  onDismissSuccessModal: () -> Unit,
  onStartEdit: (FirestoreMemberRegistration) -> Unit,
  onCancelEdit: () -> Unit,
  onResetRegistration: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val scrollState = rememberScrollState()
  val focusManager = LocalFocusManager.current

  val savedRegistration = (registrationState as? UiState.Success)?.data
  val showSavedState = savedRegistration != null && !formState.isEditingExisting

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
      // Open Devotional Header (No boxy card wrapper)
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
              .size(44.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.GroupAdd,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "आमच्या संकल्पनेत सहभागी व्हा",
              style = MaterialTheme.typography.headlineSmall,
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
          text = "सेवा, संस्कार आणि संघटन या त्रिसूत्रीवर चालणाऱ्या आमच्या उपक्रमांमध्ये सहभागी होण्यासाठी तुमची माहिती नोंदवा.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody
        )
      }

      when {
        registrationState is UiState.Loading -> {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(36.dp),
            contentAlignment = Alignment.Center
          ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        }

        registrationState is UiState.Error -> {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer
          ) {
            Text(
              text = registrationState.message,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(16.dp)
            )
          }
        }

        showSavedState && savedRegistration != null -> {
          RegisteredMemberOpenSummary(
            registration = savedRegistration,
            onEdit = { onStartEdit(savedRegistration) },
            onReset = onResetRegistration
          )
        }

        else -> {
          // Open Form directly on warm cream canvas
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp)
              .testTag("join_form_card"),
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
              unfocusedContainerColor = colors.whiteCard.copy(alpha = 0.78f)
            )

            OutlinedTextField(
              value = formState.fullName,
              onValueChange = onNameChanged,
              label = { Text("नाव") },
              placeholder = { Text("तुमचे पूर्ण नाव टाका") },
              leadingIcon = {
                Icon(imageVector = Icons.Outlined.Person, contentDescription = null)
              },
              isError = formState.fullNameError != null,
              supportingText = formState.fullNameError?.let { errorMsg ->
                { Text(text = errorMsg, color = MaterialTheme.colorScheme.error) }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
              ),
              keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
              ),
              shape = RoundedCornerShape(16.dp),
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("join_name_input")
            )

            OutlinedTextField(
              value = formState.email,
              onValueChange = onEmailChanged,
              label = { Text("ईमेल") },
              placeholder = { Text("तुमचा ईमेल पत्ता") },
              leadingIcon = {
                Icon(imageVector = Icons.Outlined.Email, contentDescription = null)
              },
              isError = formState.emailError != null,
              supportingText = formState.emailError?.let { errorMsg ->
                { Text(text = errorMsg, color = MaterialTheme.colorScheme.error) }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
              ),
              keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) }
              ),
              shape = RoundedCornerShape(16.dp),
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("join_email_input")
            )

            OutlinedTextField(
              value = formState.mobileNumber,
              onValueChange = onMobileChanged,
              label = { Text("मोबाईल नंबर") },
              placeholder = { Text("१० अंकी मोबाईल नंबर") },
              leadingIcon = {
                Icon(imageVector = Icons.Outlined.Phone, contentDescription = null)
              },
              isError = formState.mobileError != null,
              supportingText = formState.mobileError?.let { errorMsg ->
                { Text(text = errorMsg, color = MaterialTheme.colorScheme.error) }
              },
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
              ),
              keyboardActions = KeyboardActions(
                onDone = {
                  focusManager.clearFocus()
                  onSubmit()
                }
              ),
              shape = RoundedCornerShape(16.dp),
              colors = fieldColors,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("join_mobile_input")
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = "तुम्हाला कोणत्या उपक्रमात सहभागी व्हायचे आहे? (ऐच्छिक)",
              style = MaterialTheme.typography.labelLarge,
              color = colors.maroonHeading
            )

            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              sevaOptions.forEach { option ->
                val selected = formState.sevaInterest == option
                FilterChip(
                  selected = selected,
                  onClick = {
                    onSevaInterestChanged(if (selected) "" else option)
                  },
                  label = {
                    Text(
                      text = option,
                      style = MaterialTheme.typography.labelMedium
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

            if (formState.submitError != null) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
              ) {
                Text(
                  text = formState.submitError,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
              onClick = {
                focusManager.clearFocus()
                onSubmit()
              },
              enabled = !formState.isSubmitting,
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("join_submit_button"),
              shape = RoundedCornerShape(27.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
              )
            ) {
              if (formState.isSubmitting) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  color = Color.White,
                  strokeWidth = 2.5.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "जतन केले जात आहे...",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
              } else {
                Text(
                  text = "सहभागी व्हा",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
              }
            }

            if (formState.isEditingExisting) {
              OutlinedButton(
                onClick = onCancelEdit,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("join_cancel_edit_button"),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, colors.goldenBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
              ) {
                Text(text = "रद्द करा", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }
      }
    }
  }

  // Warm Marathi Confirmation Modal
  if (formState.showSuccessModal) {
    AlertDialog(
      onDismissRequest = onDismissSuccessModal,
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
          text = "${formState.submittedName}, आपले हार्दिक स्वागत!",
          style = MaterialTheme.typography.headlineSmall,
          color = colors.maroonHeading,
          textAlign = TextAlign.Center
        )
      },
      text = {
        Text(
          text = "श्री परशुराम प्रतिष्ठान, अहिल्यानगरच्या संकल्पनेत तुमचा सहभाग क्लाउडवर यशस्वीरित्या नोंदवला गेला आहे. सेवा, संस्कार आणि संघटनाच्या कार्यात जोडल्याबद्दल मनःपूर्वक धन्यवाद.",
          style = MaterialTheme.typography.bodyLarge,
          color = colors.warmBrownBody,
          textAlign = TextAlign.Center
        )
      },
      confirmButton = {
        Button(
          onClick = onDismissSuccessModal,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("join_success_confirm_button"),
          shape = RoundedCornerShape(24.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
          )
        ) {
          Text(text = "धन्यवाद", style = MaterialTheme.typography.labelLarge)
        }
      }
    )
  }
}

@Composable
private fun RegisteredMemberOpenSummary(
  registration: FirestoreMemberRegistration,
  onEdit: () -> Unit,
  onReset: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .testTag("join_registered_card")
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(colors.successTint),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Filled.CloudDone,
          contentDescription = null,
          tint = colors.success,
          modifier = Modifier.size(24.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "तुमचा सहभाग नोंदवला आहे",
          style = MaterialTheme.typography.titleLarge,
          color = colors.maroonHeading
        )
        Text(
          text = "तुमची माहिती Firebase क्लाउडवर सुरक्षित जतन आहे",
          style = MaterialTheme.typography.bodySmall,
          color = colors.success
        )
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    SavedDetailRow(label = "नाव", value = registration.fullName)
    HorizontalDivider(
      modifier = Modifier.padding(vertical = 10.dp),
      color = colors.goldenBorder.copy(alpha = 0.55f)
    )
    SavedDetailRow(label = "ईमेल", value = registration.email)
    HorizontalDivider(
      modifier = Modifier.padding(vertical = 10.dp),
      color = colors.goldenBorder.copy(alpha = 0.55f)
    )
    SavedDetailRow(label = "मोबाईल नंबर", value = registration.mobileNumber)
    if (!registration.sevaInterest.isNullOrBlank()) {
      HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        color = colors.goldenBorder.copy(alpha = 0.55f)
      )
      SavedDetailRow(label = "निवडलेला उपक्रम", value = registration.sevaInterest)
    }

    Spacer(modifier = Modifier.height(22.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      OutlinedButton(
        onClick = onEdit,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("join_edit_button"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.goldenBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.maroonHeading)
      ) {
        Icon(
          imageVector = Icons.Filled.Edit,
          contentDescription = null,
          modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "माहिती बदला", style = MaterialTheme.typography.labelLarge)
      }

      OutlinedButton(
        onClick = onReset,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("join_reset_button"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.goldenBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = null,
          modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "नोंदणी रद्द करा", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun SavedDetailRow(label: String, value: String) {
  val colors = PratishthanThemeTokens.colors
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = colors.mutedBrown
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
      color = colors.maroonHeading
    )
  }
}
