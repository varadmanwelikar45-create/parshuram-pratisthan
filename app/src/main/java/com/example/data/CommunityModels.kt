package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val PROFILE_PHOTO_MAX_DIMENSION_PX = 256
const val PROFILE_PHOTO_JPEG_QUALITY = 68
const val PROFILE_PHOTO_MAX_BASE64_CHARS = 180_000

const val POST_PHOTO_MAX_DIMENSION_PX = 720
const val POST_PHOTO_JPEG_QUALITY = 70
const val POST_PHOTO_MAX_BASE64_CHARS = 550_000

fun generateCommunityPostId(): String {
  return "post_${UUID.randomUUID().toString().replace("-", "").take(20)}"
}

@Keep
@IgnoreExtraProperties
data class CommunityProfileRecord(
  val userId: String = "",
  val fullName: String = "",
  val mobileNumber: String = "",
  val district: String = "",
  val city: String = "",
  val contributionAreas: List<String> = emptyList(),
  val bio: String? = null,
  val photoBase64: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPostRecord(
  val postId: String = "",
  val authorUserId: String = "",
  val authorName: String = "",
  val authorCity: String = "",
  val authorDistrict: String = "",
  val authorPhotoBase64: String? = null,
  val caption: String = "",
  val photoBase64: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

fun formatRelativePostTime(timestamp: Timestamp?): String {
  val date = timestamp?.toDate() ?: return "आत्ताच"
  val nowMs = System.currentTimeMillis()
  val diffMs = (nowMs - date.time).coerceAtLeast(0L)
  val minutes = diffMs / 60_000L
  val hours = diffMs / 3_600_000L
  val days = diffMs / 86_400_000L

  return when {
    minutes < 1L -> "आत्ताच"
    minutes < 60L -> "$minutes मिनिटांपूर्वी"
    hours < 24L -> "$hours तासांपूर्वी"
    days == 1L -> "काल"
    days < 7L -> "$days दिवसांपूर्वी"
    else -> SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(date.time))
  }
}

fun extractInitials(fullName: String): String {
  val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
  return when {
    parts.isEmpty() -> "प्र"
    parts.size == 1 -> parts[0].take(1)
    else -> parts[0].take(1) + parts.last().take(1)
  }
}
