package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CommunityPostRecord
import com.example.data.CommunityProfileRecord
import com.example.data.ParshuramSevakRecord
import com.example.ui.components.CommunityMemberCard
import com.example.ui.components.CommunityPostCard
import com.example.ui.components.CreatePostBottomSheet
import com.example.ui.components.ProfileAvatar
import com.example.ui.state.PostComposerState
import com.example.ui.theme.PratishthanThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  innerPadding: PaddingValues,
  currentUserId: String,
  myProfile: CommunityProfileRecord?,
  mySevakRegistrations: List<ParshuramSevakRecord>,
  allProfiles: List<CommunityProfileRecord>,
  myPosts: List<CommunityPostRecord>,
  isLoadingMyProfile: Boolean,
  isLoadingProfiles: Boolean,
  isLoadingPosts: Boolean,
  isUpdatingPhoto: Boolean,
  memberSearchQuery: String,
  statusMessage: String?,
  errorMessage: String?,
  postComposer: PostComposerState,
  deletingPostIds: Set<String>,
  onMemberSearchChanged: (String) -> Unit,
  onClearMessages: () -> Unit,
  onUpdateProfilePhoto: (Uri) -> Unit,
  onRemoveProfilePhoto: () -> Unit,
  onCreateOrEditProfileClick: () -> Unit,
  onActivateFromExistingSevak: (ParshuramSevakRecord) -> Unit,
  onPostCaptionChanged: (String) -> Unit,
  onPostPhotoSelected: (Uri) -> Unit,
  onClearPostPhoto: () -> Unit,
  onResetPostComposer: () -> Unit,
  onSubmitPost: (() -> Unit) -> Unit,
  onDeletePost: (String) -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  val context = LocalContext.current
  var showPostSheet by rememberSaveable { mutableStateOf(false) }

  val profilePhotoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onUpdateProfilePhoto(uri)
    }
  }

  val postPhotoLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onPostPhotoSelected(uri)
    }
  }

  fun dialNumber(mobile: String) {
    val clean = mobile.filter { it.isDigit() }
    if (clean.length == 10) {
      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$clean"))
      runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "कॉलिंग अ‍ॅप उपलब्ध नाही.", Toast.LENGTH_SHORT).show()
      }
    }
  }

  val trimmedQuery = memberSearchQuery.trim()
  val isSearching = trimmedQuery.isNotEmpty()

  val filteredProfiles = remember(allProfiles, trimmedQuery) {
    if (trimmedQuery.isEmpty()) {
      emptyList()
    } else {
      val q = trimmedQuery.lowercase()
      allProfiles.filter { p ->
        p.fullName.lowercase().contains(q) ||
          p.city.lowercase().contains(q) ||
          p.district.lowercase().contains(q) ||
          p.mobileNumber.contains(q)
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
      .padding(innerPadding)
  ) {
    if (isLoadingMyProfile && myProfile == null) {
      Column(
        modifier = Modifier.align(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(
          text = "प्रोफाइल लोड होत आहे...",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.mutedBrown
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp)
          .align(Alignment.TopCenter),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Screen Header with Top Search Bar
        item {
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
              .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Column {
              Text(
                text = "माझी प्रोफाइल",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.maroonHeading
              )
              Text(
                text = "श्री परशुराम प्रतिष्ठान",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
              )
            }

            OutlinedTextField(
              value = memberSearchQuery,
              onValueChange = onMemberSearchChanged,
              placeholder = { Text("सदस्याचे नाव शोधा...") },
              leadingIcon = {
                Icon(
                  imageVector = Icons.Filled.Search,
                  contentDescription = "शोधा",
                  tint = MaterialTheme.colorScheme.primary
                )
              },
              trailingIcon = {
                if (memberSearchQuery.isNotEmpty()) {
                  IconButton(
                    onClick = { onMemberSearchChanged("") },
                    modifier = Modifier.testTag("clear_member_search_button")
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Close,
                      contentDescription = "शोध साफ करा",
                      tint = colors.mutedBrown
                    )
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = colors.goldenBorder,
                focusedContainerColor = colors.whiteCard,
                unfocusedContainerColor = colors.whiteCard
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("member_search_input")
            )
          }
        }

        // Status / Error Banner
        if (statusMessage != null || errorMessage != null) {
          item {
            val isError = errorMessage != null
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(14.dp),
              color = if (isError) MaterialTheme.colorScheme.errorContainer else colors.successTint
            ) {
              Row(
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = if (isError) MaterialTheme.colorScheme.error else colors.success,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = errorMessage ?: statusMessage.orEmpty(),
                  style = MaterialTheme.typography.bodySmall,
                  color = if (isError) MaterialTheme.colorScheme.onErrorContainer else colors.maroonHeading,
                  modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClearMessages) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "बंद करा",
                    tint = colors.mutedBrown,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }
        }

        // Active Search Results directly beneath the top search bar
        if (isSearching) {
          item {
            Text(
              text = "शोध निकाल (${filteredProfiles.size})",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading,
              modifier = Modifier.padding(horizontal = 20.dp)
            )
          }
          if (isLoadingProfiles && allProfiles.isEmpty()) {
            item {
              CenteredProgress(label = "सदस्य शोधत आहोत...")
            }
          } else if (filteredProfiles.isEmpty()) {
            item {
              EmptySectionCard(
                icon = Icons.Filled.Group,
                title = "या नावाचा सदस्य आढळला नाही",
                subtitle = "कृपया वेगळ्या नावाने, शहराने किंवा मोबाईल नंबरने पुन्हा शोधून पहा."
              )
            }
          } else {
            items(items = filteredProfiles, key = { it.userId }) { profile ->
              CommunityMemberCard(
                profile = profile,
                isCurrentUser = profile.userId == currentUserId,
                onCallClick = ::dialNumber,
                modifier = Modifier.padding(horizontal = 16.dp)
              )
            }
          }
        } else {
          // Profile Card OR Onboarding Empty State
        item {
          if (myProfile == null) {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("empty_profile_card"),
              shape = RoundedCornerShape(22.dp),
              color = colors.whiteCard,
              border = BorderStroke(1.dp, colors.goldenBorder)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.saffronTint),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                  )
                }
                Text(
                  text = "अजून तुमची प्रोफाइल तयार झालेली नाही",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = colors.maroonHeading,
                  textAlign = TextAlign.Center
                )
                Text(
                  text = "परशुराम प्रतिष्ठानात सहभागी व्हा — तुमची माहिती भरताच तुमची प्रोफाइल तयार होईल, इतर सदस्य दिसतील आणि तुम्ही पोस्ट तयार करू शकाल.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.warmBrownBody,
                  textAlign = TextAlign.Center
                )

                val existingSevak = mySevakRegistrations.firstOrNull()
                if (existingSevak != null) {
                  Button(
                    onClick = { onActivateFromExistingSevak(existingSevak) },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(50.dp)
                      .testTag("activate_existing_profile_button"),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = Color.White
                    )
                  ) {
                    Text(
                      text = "विद्यमान माहितीवरून प्रोफाइल तयार करा",
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                  }
                } else {
                  Button(
                    onClick = onCreateOrEditProfileClick,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(50.dp)
                      .testTag("go_create_profile_button"),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.primary,
                      contentColor = Color.White
                    )
                  ) {
                    Text(
                      text = "प्रोफाइल तयार करा",
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                  }
                }
              }
            }
          } else {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("my_profile_header_card"),
              shape = RoundedCornerShape(22.dp),
              color = colors.whiteCard,
              border = BorderStroke(1.dp, colors.goldenBorder)
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .clickable(enabled = !isUpdatingPhoto) {
                        profilePhotoLauncher.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                      }
                      .testTag("change_profile_photo_button")
                  ) {
                    ProfileAvatar(
                      fullName = myProfile.fullName,
                      photoBase64 = myProfile.photoBase64,
                      size = 76.dp
                    )
                    Box(
                      modifier = Modifier
                        .size(26.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                      contentAlignment = Alignment.Center
                    ) {
                      if (isUpdatingPhoto) {
                        CircularProgressIndicator(
                          modifier = Modifier.size(14.dp),
                          strokeWidth = 2.dp,
                          color = Color.White
                        )
                      } else {
                        Icon(
                          imageVector = Icons.Filled.CameraAlt,
                          contentDescription = "फोटो बदला",
                          tint = Color.White,
                          modifier = Modifier.size(14.dp)
                        )
                      }
                    }
                  }
                  Spacer(modifier = Modifier.width(14.dp))
                  Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                  ) {
                    Text(
                      text = myProfile.fullName,
                      style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                      color = colors.maroonHeading,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(
                        text = myProfile.mobileNumber,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.warmBrownBody
                      )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text(
                        text = "${myProfile.city}, जि. ${myProfile.district}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warmBrownBody
                      )
                    }
                  }
                }

                if (!myProfile.bio.isNullOrBlank()) {
                  Text(
                    text = myProfile.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedBrown
                  )
                }

                if (myProfile.contributionAreas.isNotEmpty()) {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    myProfile.contributionAreas.forEach { area ->
                      Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.saffronTint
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

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  OutlinedButton(
                    onClick = onCreateOrEditProfileClick,
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("edit_profile_button"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, colors.goldenBorder)
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Edit,
                      contentDescription = null,
                      tint = colors.maroonHeading,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "माहिती बदला",
                      style = MaterialTheme.typography.labelLarge,
                      color = colors.maroonHeading
                    )
                  }
                  if (!myProfile.photoBase64.isNullOrBlank()) {
                    TextButton(
                      onClick = onRemoveProfilePhoto,
                      enabled = !isUpdatingPhoto,
                      modifier = Modifier
                        .height(48.dp)
                        .testTag("remove_profile_photo_button")
                    ) {
                      Text(
                        text = "फोटो काढा",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.mutedBrown
                      )
                    }
                  }
                }

                // Primary Create a Post action (NO business promotion text!)
                Button(
                  onClick = {
                    onResetPostComposer()
                    showPostSheet = true
                  },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_post_button"),
                  shape = RoundedCornerShape(25.dp),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                  )
                ) {
                  Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "पोस्ट तयार करा",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                  )
                }
              }
            }
          }
        }

          // User's Own Posts Section (no 'पोस्ट्स' or 'सदस्य' tabs)
          if (myProfile != null) {
            item {
              Text(
                text = "माझ्या पोस्ट्स (${myPosts.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.maroonHeading,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
              )
            }

            if (isLoadingPosts && myPosts.isEmpty()) {
              item {
                CenteredProgress(label = "पोस्ट्स लोड होत आहेत...")
              }
            } else if (myPosts.isEmpty()) {
              item {
                EmptySectionCard(
                  icon = Icons.Outlined.DynamicFeed,
                  title = "तुम्ही अजून कोणतीही पोस्ट केलेली नाही",
                  subtitle = "आपले फोटो किंवा माहिती शेअर करण्यासाठी वरील 'पोस्ट तयार करा' बटणावर टॅप करा."
                )
              }
            } else {
              items(items = myPosts, key = { it.postId }) { post ->
                CommunityPostCard(
                  post = post,
                  canDelete = true,
                  isDeleting = post.postId in deletingPostIds,
                  onDeleteConfirmed = onDeletePost,
                  modifier = Modifier.padding(horizontal = 16.dp)
                )
              }
            }
          }
        }
      }
    }
  }

  if (showPostSheet && myProfile != null) {
    CreatePostBottomSheet(
      composerState = postComposer,
      myProfile = myProfile,
      onCaptionChanged = onPostCaptionChanged,
      onPickPhotoClicked = {
        postPhotoLauncher.launch(
          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
      },
      onClearPhotoClicked = onClearPostPhoto,
      onSubmitClicked = {
        onSubmitPost {
          showPostSheet = false
        }
      },
      onDismiss = {
        showPostSheet = false
      }
    )
  }
}

@Composable
private fun CenteredProgress(label: String) {
  val colors = PratishthanThemeTokens.colors
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(24.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically
  ) {
    CircularProgressIndicator(
      modifier = Modifier.size(20.dp),
      strokeWidth = 2.dp,
      color = MaterialTheme.colorScheme.primary
    )
    Spacer(modifier = Modifier.width(10.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = colors.mutedBrown
    )
  }
}

@Composable
private fun EmptySectionCard(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String
) {
  val colors = PratishthanThemeTokens.colors
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp),
    shape = RoundedCornerShape(18.dp),
    color = colors.whiteCard,
    border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.6f))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
        modifier = Modifier.size(34.dp)
      )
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
}
