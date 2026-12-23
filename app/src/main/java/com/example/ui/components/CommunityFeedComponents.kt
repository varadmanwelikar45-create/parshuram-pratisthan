package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommunityPostRecord
import com.example.data.CommunityProfileRecord
import com.example.data.decodeBase64ToImageBitmap
import com.example.data.extractInitials
import com.example.data.formatRelativePostTime
import com.example.ui.state.PostComposerState
import com.example.ui.theme.PratishthanThemeTokens

@Composable
fun ProfileAvatar(
  fullName: String,
  photoBase64: String?,
  size: Dp,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val bitmap = remember(photoBase64) { decodeBase64ToImageBitmap(photoBase64) }
  val initials = remember(fullName) { extractInitials(fullName) }

  Box(
    modifier = modifier
      .size(size)
      .clip(CircleShape)
      .background(colors.saffronTint)
      .border(1.5.dp, colors.goldenBorder, CircleShape),
    contentAlignment = Alignment.Center
  ) {
    if (bitmap != null) {
      Image(
        bitmap = bitmap,
        contentDescription = fullName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
    } else {
      val fontSize = when {
        size >= 72.dp -> 26.sp
        size >= 52.dp -> 20.sp
        else -> 15.sp
      }
      Text(
        text = initials,
        fontSize = fontSize,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
  }
}

@Composable
fun CommunityPostCard(
  post: CommunityPostRecord,
  canDelete: Boolean,
  isDeleting: Boolean,
  onDeleteConfirmed: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors
  val postBitmap = remember(post.photoBase64) { decodeBase64ToImageBitmap(post.photoBase64) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("community_post_card_${post.postId}"),
    shape = RoundedCornerShape(20.dp),
    color = colors.whiteCard,
    border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.65f))
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Post Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ProfileAvatar(
          fullName = post.authorName,
          photoBase64 = post.authorPhotoBase64,
          size = 44.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = "${post.authorCity}, ${post.authorDistrict} • ${formatRelativePostTime(post.createdAt)}",
              style = MaterialTheme.typography.labelSmall,
              color = colors.mutedBrown,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        if (canDelete) {
          IconButton(
            onClick = { showDeleteDialog = true },
            enabled = !isDeleting,
            modifier = Modifier.testTag("delete_post_button_${post.postId}")
          ) {
            if (isDeleting) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.error
              )
            } else {
              Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "पोस्ट काढा",
                tint = colors.mutedBrown,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      }

      // Post Caption
      if (post.caption.isNotBlank()) {
        Text(
          text = post.caption,
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
        )
        Spacer(modifier = Modifier.height(if (postBitmap != null) 10.dp else 14.dp))
      }

      // Optional Post Photo
      if (postBitmap != null) {
        Image(
          bitmap = postBitmap,
          contentDescription = "पोस्ट फोटो",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp, max = 320.dp)
            .padding(horizontal = 10.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(14.dp))
        )
      }
    }
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      containerColor = colors.whiteCard,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = "पोस्ट काढून टाकायची का?",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = colors.maroonHeading
        )
      },
      text = {
        Text(
          text = "ही पोस्ट कायमची काढून टाकली जाईल आणि इतर सदस्यांनाही दिसणार नाही.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.warmBrownBody
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            onDeleteConfirmed(post.postId)
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = Color.White
          )
        ) {
          Text("काढून टाका")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text("रद्द करा", color = colors.maroonHeading)
        }
      }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommunityMemberCard(
  profile: CommunityProfileRecord,
  isCurrentUser: Boolean,
  onCallClick: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = PratishthanThemeTokens.colors

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("member_card_${profile.userId}"),
    shape = RoundedCornerShape(18.dp),
    color = colors.whiteCard,
    border = BorderStroke(
      width = if (isCurrentUser) 1.5.dp else 1.dp,
      color = if (isCurrentUser) MaterialTheme.colorScheme.primary else colors.goldenBorder.copy(alpha = 0.65f)
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ProfileAvatar(
          fullName = profile.fullName,
          photoBase64 = profile.photoBase64,
          size = 54.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = profile.fullName,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )
            if (isCurrentUser) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.saffronTint
              ) {
                Text(
                  text = "तुम्ही",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "शहर: ${profile.city} • जिल्हा: ${profile.district}",
              style = MaterialTheme.typography.bodySmall,
              color = colors.warmBrownBody
            )
          }
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Phone,
              contentDescription = null,
              tint = colors.mutedBrown,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = profile.mobileNumber,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = colors.maroonHeading
            )
          }
        }
        IconButton(
          onClick = { onCallClick(profile.mobileNumber) },
          modifier = Modifier.testTag("call_member_${profile.userId}")
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(colors.saffronTint),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Filled.Call,
              contentDescription = "${profile.fullName} यांना कॉल करा",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(19.dp)
            )
          }
        }
      }

      if (!profile.bio.isNullOrBlank()) {
        Text(
          text = profile.bio,
          style = MaterialTheme.typography.bodySmall,
          color = colors.mutedBrown
        )
      }

      if (profile.contributionAreas.isNotEmpty()) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          profile.contributionAreas.forEach { area ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = colors.saffronTint.copy(alpha = 0.65f)
            ) {
              Text(
                text = area,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = colors.maroonHeading,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostBottomSheet(
  composerState: PostComposerState,
  myProfile: CommunityProfileRecord,
  onCaptionChanged: (String) -> Unit,
  onPickPhotoClicked: () -> Unit,
  onClearPhotoClicked: () -> Unit,
  onSubmitClicked: () -> Unit,
  onDismiss: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val selectedBitmap = remember(composerState.selectedPhotoBase64) {
    decodeBase64ToImageBitmap(composerState.selectedPhotoBase64)
  }

  ModalBottomSheet(
    onDismissRequest = {
      if (!composerState.isSubmitting) onDismiss()
    },
    sheetState = sheetState,
    containerColor = colors.creamBackground,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ProfileAvatar(
          fullName = myProfile.fullName,
          photoBase64 = myProfile.photoBase64,
          size = 42.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "पोस्ट तयार करा",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.maroonHeading
          )
          Text(
            text = "${myProfile.fullName} • ${myProfile.city}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedBrown
          )
        }
        IconButton(
          onClick = { if (!composerState.isSubmitting) onDismiss() },
          modifier = Modifier.testTag("close_post_sheet_button")
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "बंद करा",
            tint = colors.mutedBrown
          )
        }
      }

      OutlinedTextField(
        value = composerState.caption,
        onValueChange = onCaptionChanged,
        label = { Text("माहिती / संदेश लिहा") },
        placeholder = { Text("तुम्हाला सदस्यांसोबत काय शेअर करायचे आहे?") },
        minLines = 4,
        maxLines = 8,
        supportingText = {
          Text("${composerState.caption.length} / 1000")
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = colors.goldenBorder,
          focusedLabelColor = MaterialTheme.colorScheme.primary,
          unfocusedLabelColor = colors.mutedBrown,
          focusedContainerColor = colors.whiteCard,
          unfocusedContainerColor = colors.whiteCard
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("post_caption_input")
      )

      if (composerState.isProcessingPhoto) {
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
            text = "फोटो तयार होत आहे...",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedBrown
          )
        }
      }

      if (selectedBitmap != null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, colors.goldenBorder, RoundedCornerShape(16.dp))
        ) {
          Image(
            bitmap = selectedBitmap,
            contentDescription = "निवडलेला पोस्ट फोटो",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 160.dp, max = 260.dp)
          )
          IconButton(
            onClick = onClearPhotoClicked,
            modifier = Modifier
              .align(Alignment.TopEnd)
              .padding(4.dp)
              .testTag("remove_post_photo_button")
          ) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "फोटो काढा",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      OutlinedButton(
        onClick = onPickPhotoClicked,
        enabled = !composerState.isProcessingPhoto && !composerState.isSubmitting,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp)
          .testTag("pick_post_photo_button"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.goldenBorder)
      ) {
        Icon(
          imageVector = Icons.Filled.AddPhotoAlternate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (selectedBitmap != null) "दुसरा फोटो निवडा" else "फोटो जोडा (ऐच्छिक)",
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = colors.maroonHeading
        )
      }

      if (composerState.errorMessage != null) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.errorContainer
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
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
              text = composerState.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }
      }

      Button(
        onClick = onSubmitClicked,
        enabled = !composerState.isSubmitting && !composerState.isProcessingPhoto,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("submit_post_button"),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = Color.White
        )
      ) {
        if (composerState.isSubmitting) {
          CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = Color.White,
            strokeWidth = 2.5.dp
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "पोस्ट शेअर होत आहे...",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
        } else {
          Icon(
            imageVector = Icons.Filled.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "पोस्ट शेअर करा",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
        }
      }
    }
  }
}
