package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PratishthanFirestoreRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
  }

  fun observeMemberRegistration(userId: String): Flow<FirestoreMemberRegistration?> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val docPath = "users/$uid"
    emitAll(
      db.collection("users").document(uid)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              FirestoreMemberRegistration::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
          }
          throw error
        }
    )
  }

  suspend fun saveMemberRegistration(
    userId: String,
    fullName: String,
    email: String,
    mobileNumber: String,
    sevaInterest: String?
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user registration write" }
      val cleanName = fullName.trim()
      val cleanEmail = email.trim()
      val cleanMobile = mobileNumber.trim()
      val cleanInterest = sevaInterest?.trim()?.takeIf { it.isNotEmpty() }

      require(cleanName.length in 2..100) { "Full name length out of bounds" }
      require(cleanEmail.length in 3..150) { "Email length out of bounds" }
      require(cleanMobile.matches(Regex("^[0-9]{10}$"))) { "Mobile must be 10 digits" }
      if (cleanInterest != null) {
        require(cleanInterest.length <= 60) { "Seva interest too long" }
      }

      val docRef = db.collection("users").document(uid)
      val existingSnapshot = docRef.get().await()

      if (existingSnapshot.exists()) {
        val updates = mutableMapOf<String, Any>(
          "fullName" to cleanName,
          "email" to cleanEmail,
          "mobileNumber" to cleanMobile,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanInterest != null) {
          updates["sevaInterest"] = cleanInterest
        }
        docRef.update(updates).await()
      } else {
        val payload = buildMap<String, Any> {
          put("userId", uid)
          put("fullName", cleanName)
          put("email", cleanEmail)
          put("mobileNumber", cleanMobile)
          if (cleanInterest != null) {
            put("sevaInterest", cleanInterest)
          }
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun saveOnboardingProfile(
    userId: String,
    fullName: String,
    email: String,
    mobileNumber: String?,
    onboardingPurposes: Set<OnboardingPurpose>,
    authMethod: String
  ): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user onboarding profile write" }

      val cleanName = fullName.trim().ifEmpty { "भाविक सदस्य" }.take(100)
      val cleanEmail = email.trim().ifEmpty { auth.currentUser?.email.orEmpty().ifEmpty { "not-provided@example.com" } }.take(150)
      val cleanMobile = mobileNumber?.let { normalizeIndianDigits(it).filter { ch -> ch.isDigit() } }
        ?.takeIf { it.matches(Regex("^[0-9]{10}$")) }
      val normalizedMethod = if (authMethod == "phone") "phone" else "google"
      val serializedPurposes = OnboardingPurpose.serializeSet(onboardingPurposes).take(80)

      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()

      if (existing.exists()) {
        val updates = mutableMapOf<String, Any>(
          "fullName" to cleanName,
          "email" to cleanEmail,
          "onboardingPurpose" to serializedPurposes,
          "authMethod" to normalizedMethod,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanMobile != null) {
          updates["mobileNumber"] = cleanMobile
        }
        docRef.update(updates).await()
      } else {
        val payload = buildMap<String, Any> {
          put("userId", uid)
          put("fullName", cleanName)
          put("email", cleanEmail)
          if (cleanMobile != null) {
            put("mobileNumber", cleanMobile)
          }
          put("onboardingPurpose", serializedPurposes)
          put("authMethod", normalizedMethod)
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteMemberRegistration(userId: String): Result<Unit> {
    val docPath = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user delete" }
      db.collection("users").document(uid).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  fun observeVisitedStops(userId: String): Flow<Map<Int, VisitedStopRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "users/$uid/visited_stops"
    emitAll(
      db.collection("users").document(uid).collection("visited_stops")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            VisitedStopRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          ).associateBy { it.stopNumber.toInt() }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveVisitedStop(
    userId: String,
    stop: ParikramaStop,
    visited: Boolean,
    personalNote: String?
  ): Result<Unit> {
    val docId = "stop_${stop.number}"
    val docPath = "users/$userId/visited_stops/$docId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user stop write" }
      require(stop.number in 1..17) { "Stop number out of range" }
      val cleanNote = personalNote?.trim()?.takeIf { it.isNotEmpty() }
      if (cleanNote != null) {
        require(cleanNote.length <= 300) { "Note exceeds 300 characters" }
      }

      val docRef = db.collection("users").document(uid)
        .collection("visited_stops").document(docId)
      val existing = docRef.get().await()

      if (existing.exists()) {
        val updates = mutableMapOf<String, Any>(
          "stopName" to stop.name.take(120),
          "visited" to visited,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanNote != null) {
          updates["personalNote"] = cleanNote
        }
        docRef.update(updates).await()
      } else {
        val payload = buildMap<String, Any> {
          put("userId", uid)
          put("stopNumber", stop.number)
          put("stopName", stop.name.take(120))
          put("visited", visited)
          if (cleanNote != null) {
            put("personalNote", cleanNote)
          }
          put("createdAt", FieldValue.serverTimestamp())
          put("updatedAt", FieldValue.serverTimestamp())
        }
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }
}
