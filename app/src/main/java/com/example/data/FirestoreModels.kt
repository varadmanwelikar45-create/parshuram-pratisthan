package com.example.data

import android.util.Log
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

const val BOOTSTRAPPED_ADMIN_EMAIL = "varadmanwelikar45@gmail.com"
const val CENTRAL_SPREADSHEET_NAME = "BHARGAV DARSHAN 2027"

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write")
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
    ?: causes.firstOrNull { it !is CancellationException }
    ?: exception

  val auth = FirebaseAuth.getInstance()
  val currentUser = auth.currentUser

  val providerInfoList = currentUser?.providerData?.map { provider ->
    JSONObject().apply {
      put("providerId", provider.providerId)
      put("email", provider.email)
    }
  } ?: emptyList()

  val authInfoJson = JSONObject().apply {
    put("userId", currentUser?.uid)
    put("email", currentUser?.email)
    put("emailVerified", currentUser?.isEmailVerified)
    put("tenantId", currentUser?.tenantId)
    put("providerInfo", JSONArray(providerInfoList))
  }

  val errorInfoJson = JSONObject().apply {
    put("error", rootError.message ?: rootError.toString())
    put("operationType", operationType.value)
    put("path", path)
    put("authInfo", authInfoJson)
  }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

fun normalizeIndianDigits(value: String): String {
  return value.map { ch ->
    when (ch) {
      in '०'..'९' -> ('0' + (ch - '०'))
      else -> ch
    }
  }.joinToString("")
}

fun formatSequentialRegistrationId(sequenceNumber: Long): String {
  require(sequenceNumber >= 1L) { "Registration sequence number must be >= 1" }
  return String.format(Locale.US, "BY%03d", sequenceNumber)
}

fun generateRegistrationId(): String {
  return formatSequentialRegistrationId(1L)
}

fun generateSevakId(): String {
  val token = UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.US)
  return "PSV-$token"
}

fun generateClientRequestId(): String {
  return "req_${UUID.randomUUID().toString().replace("-", "").take(20)}"
}

fun formatRegistrationDateNow(): String {
  val sdf = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US)
  return sdf.format(Date())
}

enum class MedicalConditionOption(val code: String, val labelMarathi: String) {
  NONE("NONE", "कोणताही आजार नाही"),
  BP("BP", "रक्तदाब (BP)"),
  DIABETES("DIABETES", "मधुमेह (Sugar)"),
  OTHER("OTHER", "इतर आरोग्यविषयक अडचण");

  companion object {
    fun fromCode(raw: String): MedicalConditionOption =
      entries.firstOrNull { it.code == raw } ?: NONE
  }
}

fun resolveMedicalConditionCode(details: String): String {
  val normalized = details.trim().lowercase(Locale.ROOT)
  val nonePhrases = setOf(
    "", "काही नाही", "काहीनाही", "नाही", "कोणताही नाही", "कोणताही आजार नाही",
    "निरोगी", "ok", "none", "no", "nil", "n/a", "na", "nothing", "healthy", "normal"
  )
  return if (normalized in nonePhrases) {
    MedicalConditionOption.NONE.code
  } else {
    MedicalConditionOption.OTHER.code
  }
}

fun formatMedicalDisplay(conditionCode: String, details: String?): String {
  val cleanDetails = details?.trim().orEmpty()
  if (cleanDetails.isNotEmpty()) {
    return cleanDetails
  }
  return MedicalConditionOption.fromCode(conditionCode).labelMarathi
}

enum class DriveSyncStatus(val code: String, val labelMarathi: String) {
  SYNCED("SYNCED", "Google Drive मध्ये जतन"),
  PENDING("PENDING", "सिंकसाठी प्रतीक्षेत"),
  FAILED("FAILED", "सिंक अपयशी"),
  NOT_CONFIGURED("NOT_CONFIGURED", "Drive जोडणे बाकी");

  companion object {
    fun fromCode(raw: String): DriveSyncStatus =
      entries.firstOrNull { it.code == raw } ?: PENDING
  }
}

val SEVAK_CONTRIBUTION_OPTIONS = listOf(
  "सामाजिक कार्य",
  "धार्मिक आणि सांस्कृतिक उपक्रम",
  "स्वयंसेवा",
  "जनजागृती",
  "संघटनात्मक कार्य",
  "इतर"
)

enum class OnboardingPurpose(val code: String, val labelMarathi: String, val subtitleMarathi: String) {
  HELP_COMMUNITY(
    code = "HELP_COMMUNITY",
    labelMarathi = "समाजसेवेसाठी",
    subtitleMarathi = "स्वयंसेवा, उपक्रम व सामाजिक कार्यात योगदान द्या"
  ),
  GET_HELP(
    code = "GET_HELP",
    labelMarathi = "संपर्कासाठी",
    subtitleMarathi = "प्रतिष्ठानशी संपर्क, मार्गदर्शन व सहकार्य मिळवा"
  ),
  BHARGAV_DARSHAN_YATRA(
    code = "BHARGAV_DARSHAN_YATRA",
    labelMarathi = "भार्गव दर्शन यात्रासाठी",
    subtitleMarathi = "परिक्रमा मार्ग, टप्पे व यात्रा माहिती पहा"
  ),
  CONNECT_COMMUNITY(
    code = "CONNECT_COMMUNITY",
    labelMarathi = "समाजासोबत जोडण्यासाठी",
    subtitleMarathi = "संस्कार, संघटन व विविध कार्यक्रमांशी जोडले जा"
  );

  companion object {
    fun fromCode(raw: String?): OnboardingPurpose? =
      entries.firstOrNull { it.code == raw }

    fun serializeSet(purposes: Set<OnboardingPurpose>): String =
      entries.filter { it in purposes }.joinToString(",") { it.code }

    fun parseSet(raw: String?): Set<OnboardingPurpose> {
      if (raw.isNullOrBlank()) return emptySet()
      return raw.split(",")
        .mapNotNull { token -> fromCode(token.trim()) }
        .toSet()
    }
  }
}

@Keep
@IgnoreExtraProperties
data class FirestoreMemberRegistration(
  val userId: String = "",
  val fullName: String = "",
  val email: String = "",
  val mobileNumber: String = "",
  val sevaInterest: String? = null,
  val onboardingPurpose: String? = null,
  val authMethod: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisitedStopRecord(
  val userId: String = "",
  val stopNumber: Long = 0L,
  val stopName: String = "",
  val visited: Boolean = false,
  val personalNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMemberRecord(
  val userId: String = "",
  val email: String = "",
  val displayName: String? = null,
  val role: String = "admin",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DriveConfigRecord(
  val folderId: String = "",
  val spreadsheetId: String = "",
  val spreadsheetName: String = CENTRAL_SPREADSHEET_NAME,
  val spreadsheetUrl: String = "",
  val headerConfigured: Boolean = false,
  val updatedBy: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ParikramaRegistrationRecord(
  val registrationId: String = "",
  val userId: String = "",
  val primaryName: String = "",
  val primaryMobile: String = "",
  val totalTravellers: Long = 0L,
  val registrationDateText: String = "",
  val driveSyncStatus: String = DriveSyncStatus.PENDING.code,
  val driveSyncError: String? = null,
  val driveSpreadsheetId: String? = null,
  val driveSyncedRowCount: Long = 0L,
  val clientRequestId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ParikramaTravellerRecord(
  val registrationId: String = "",
  val userId: String = "",
  val travellerNumber: Long = 0L,
  val fullName: String = "",
  val mobileNumber: String = "",
  val address: String = "",
  val age: Long = 0L,
  val aadhaarNumber: String = "",
  val medicalCondition: String = MedicalConditionOption.NONE.code,
  val medicalDetails: String? = null,
  val totalTravellers: Long = 0L,
  val registrationDateText: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ParshuramSevakRecord(
  val sevakId: String = "",
  val userId: String = "",
  val fullName: String = "",
  val mobileNumber: String = "",
  val email: String? = null,
  val address: String = "",
  val district: String = "",
  val city: String = "",
  val contributionAreas: List<String> = emptyList(),
  val otherContributionNote: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

data class TravellerInputDraft(
  val travellerNumber: Int,
  val fullName: String = "",
  val mobileNumber: String = "",
  val address: String = "",
  val age: String = "",
  val aadhaarNumber: String = "",
  val medicalCondition: MedicalConditionOption = MedicalConditionOption.NONE,
  val medicalDetails: String = "",
  val fullNameError: String? = null,
  val mobileError: String? = null,
  val addressError: String? = null,
  val ageError: String? = null,
  val aadhaarError: String? = null,
  val medicalDetailsError: String? = null
) {
  fun formattedMedicalSummary(): String {
    val detail = medicalDetails.trim()
    return if (detail.isNotEmpty()) detail else medicalCondition.labelMarathi
  }
}

fun maskAadhaarForDisplay(aadhaar: String): String {
  val digits = aadhaar.filter { it.isDigit() }
  return if (digits.length == 12) {
    "${digits.substring(0, 4)} ${digits.substring(4, 8)} ${digits.substring(8, 12)}"
  } else {
    aadhaar
  }
}
