package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ParikramaAdminRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {
  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
  }

  suspend fun checkIsAdmin(userId: String, email: String?, emailVerified: Boolean): Boolean {
    if (emailVerified && email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
      return true
    }
    return try {
      val uid = requireUserId()
      if (uid != userId) return false
      val snap = db.collection("admins").document(uid).get().await()
      snap.exists() && snap.getString("role") == "admin"
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      false
    }
  }

  fun observeDriveConfig(): Flow<DriveConfigRecord?> = flow {
    requireUserId()
    val path = "app_config/drive_settings"
    emitAll(
      db.collection("app_config").document("drive_settings")
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              DriveConfigRecord::class.java,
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
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  suspend fun saveDriveConfig(
    folderId: String,
    spreadsheetId: String,
    spreadsheetName: String,
    spreadsheetUrl: String,
    headerConfigured: Boolean
  ): Result<Unit> {
    val path = "app_config/drive_settings"
    return try {
      val uid = requireUserId()
      val payload = mapOf(
        "folderId" to folderId.trim().take(128),
        "spreadsheetId" to spreadsheetId.trim().take(128),
        "spreadsheetName" to spreadsheetName.trim().take(120),
        "spreadsheetUrl" to spreadsheetUrl.trim().take(300),
        "headerConfigured" to headerConfigured,
        "updatedBy" to uid,
        "updatedAt" to FieldValue.serverTimestamp()
      )
      db.collection("app_config").document("drive_settings").set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun submitParikramaRegistration(
    userId: String,
    clientRequestId: String,
    registrationDateText: String,
    travellers: List<TravellerInputDraft>,
    initialSyncStatus: DriveSyncStatus = DriveSyncStatus.PENDING
  ): Result<Pair<ParikramaRegistrationRecord, List<ParikramaTravellerRecord>>> {
    val counterRef = db.collection("app_config").document("registration_counter")
    var assignedPath = "parikrama_registrations"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user registration write" }
      require(travellers.isNotEmpty() && travellers.size <= 20) { "Traveller count must be 1..20" }

      val first = travellers.first()
      val cleanPrimaryName = first.fullName.trim().take(100)
      val cleanPrimaryMobile = normalizeIndianDigits(first.mobileNumber).filter { it.isDigit() }

      val resultPair = db.runTransaction { transaction ->
        val counterSnap = transaction.get(counterRef)
        val lastNumber = if (counterSnap.exists()) {
          counterSnap.getLong("lastNumber") ?: 0L
        } else {
          0L
        }
        val nextNumber = lastNumber + 1L
        val registrationId = formatSequentialRegistrationId(nextNumber)
        assignedPath = "parikrama_registrations/$registrationId"

        val counterPayload = mapOf(
          "lastNumber" to nextNumber,
          "updatedBy" to uid,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        transaction.set(counterRef, counterPayload)

        val regPayload = mapOf(
          "registrationId" to registrationId,
          "userId" to uid,
          "primaryName" to cleanPrimaryName,
          "primaryMobile" to cleanPrimaryMobile,
          "totalTravellers" to travellers.size,
          "registrationDateText" to registrationDateText,
          "driveSyncStatus" to initialSyncStatus.code,
          "driveSyncedRowCount" to 0,
          "clientRequestId" to clientRequestId,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )

        val regRef = db.collection("parikrama_registrations").document(registrationId)
        transaction.set(regRef, regPayload)

        val travellerModels = travellers.mapIndexed { idx, draft ->
          val num = idx + 1
          val cleanName = draft.fullName.trim().take(100)
          val cleanMobile = normalizeIndianDigits(draft.mobileNumber).filter { it.isDigit() }
          val cleanAddress = draft.address.trim().take(300)
          val ageInt = normalizeIndianDigits(draft.age).filter { it.isDigit() }.toInt()
          val cleanAadhaar = normalizeIndianDigits(draft.aadhaarNumber).filter { it.isDigit() }
          val cleanMedDetails = draft.medicalDetails.trim().take(300)
          val medCode = resolveMedicalConditionCode(cleanMedDetails)

          val tPayload = buildMap<String, Any> {
            put("registrationId", registrationId)
            put("userId", uid)
            put("travellerNumber", num)
            put("fullName", cleanName)
            put("mobileNumber", cleanMobile)
            put("address", cleanAddress)
            put("age", ageInt)
            put("aadhaarNumber", cleanAadhaar)
            put("medicalCondition", medCode)
            if (cleanMedDetails.isNotEmpty()) {
              put("medicalDetails", cleanMedDetails)
            }
            put("totalTravellers", travellers.size)
            put("registrationDateText", registrationDateText)
            put("createdAt", FieldValue.serverTimestamp())
            put("updatedAt", FieldValue.serverTimestamp())
          }
          val tRef = regRef.collection("travellers").document("traveller_$num")
          transaction.set(tRef, tPayload)

          ParikramaTravellerRecord(
            registrationId = registrationId,
            userId = uid,
            travellerNumber = num.toLong(),
            fullName = cleanName,
            mobileNumber = cleanMobile,
            address = cleanAddress,
            age = ageInt.toLong(),
            aadhaarNumber = cleanAadhaar,
            medicalCondition = medCode,
            medicalDetails = cleanMedDetails.ifEmpty { null },
            totalTravellers = travellers.size.toLong(),
            registrationDateText = registrationDateText
          )
        }

        val regModel = ParikramaRegistrationRecord(
          registrationId = registrationId,
          userId = uid,
          primaryName = cleanPrimaryName,
          primaryMobile = cleanPrimaryMobile,
          totalTravellers = travellers.size.toLong(),
          registrationDateText = registrationDateText,
          driveSyncStatus = initialSyncStatus.code,
          driveSyncedRowCount = 0L,
          clientRequestId = clientRequestId
        )
        regModel to travellerModels
      }.await()

      Result.success(resultPair)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, assignedPath)
      Result.failure(e)
    }
  }

  suspend fun updateDriveSyncStatus(
    registrationId: String,
    status: DriveSyncStatus,
    spreadsheetId: String?,
    syncedRowCount: Int,
    errorMessage: String?
  ): Result<Unit> {
    val path = "parikrama_registrations/$registrationId"
    return try {
      requireUserId()
      val updates = mutableMapOf<String, Any>(
        "driveSyncStatus" to status.code,
        "driveSyncedRowCount" to syncedRowCount.coerceIn(0, 20),
        "updatedAt" to FieldValue.serverTimestamp()
      )
      if (!spreadsheetId.isNullOrBlank()) {
        updates["driveSpreadsheetId"] = spreadsheetId.take(128)
      }
      if (!errorMessage.isNullOrBlank()) {
        updates["driveSyncError"] = errorMessage.take(300)
      }
      db.collection("parikrama_registrations").document(registrationId).update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  fun observeMyParikramaRegistrations(userId: String): Flow<List<ParikramaRegistrationRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "parikrama_registrations"
    emitAll(
      db.collection("parikrama_registrations")
        .whereEqualTo("userId", uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ParikramaRegistrationRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          ).sortedByDescending { it.createdAt?.seconds ?: 0L }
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

  fun observeAllParikramaRegistrations(): Flow<List<ParikramaRegistrationRecord>> = flow {
    requireUserId()
    val path = "parikrama_registrations"
    emitAll(
      db.collection("parikrama_registrations")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ParikramaRegistrationRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun getTravellersForRegistration(
    registrationId: String
  ): Result<List<ParikramaTravellerRecord>> {
    val path = "parikrama_registrations/$registrationId/travellers"
    return try {
      requireUserId()
      val snapshot = db.collection("parikrama_registrations")
        .document(registrationId)
        .collection("travellers")
        .get()
        .await()
      val list = snapshot.toObjects(
        ParikramaTravellerRecord::class.java,
        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
      ).sortedBy { it.travellerNumber }
      Result.success(list)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, path)
      Result.failure(e)
    }
  }

  suspend fun submitParshuramSevak(
    userId: String,
    sevakId: String,
    fullName: String,
    mobileNumber: String,
    email: String?,
    address: String,
    district: String,
    city: String,
    contributionAreas: List<String>,
    otherContributionNote: String?
  ): Result<ParshuramSevakRecord> {
    val path = "parshuram_sevaks/$sevakId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user Sevak write" }

      val cleanName = fullName.trim().take(100)
      val cleanMobile = normalizeIndianDigits(mobileNumber).filter { it.isDigit() }
      val cleanEmail = email?.trim()?.takeIf { it.isNotEmpty() }?.take(150)
      val cleanAddress = address.trim().take(300)
      val cleanDistrict = district.trim().take(60)
      val cleanCity = city.trim().take(60)
      val cleanAreas = contributionAreas.filter { it.isNotBlank() }.distinct().take(6)
      val cleanOther = otherContributionNote?.trim()?.takeIf { it.isNotEmpty() }?.take(200)

      require(cleanName.length >= 2) { "नाव किमान २ अक्षरांचे असावे" }
      require(cleanMobile.matches(Regex("^[0-9]{10}$"))) { "१० अंकी वैध मोबाईल नंबर टाका" }
      require(cleanAddress.length >= 5) { "संपूर्ण पत्ता टाका" }
      require(cleanDistrict.length >= 2) { "जिल्ह्याचे नाव टाका" }
      require(cleanCity.length >= 2) { "शहराचे नाव टाका" }
      require(cleanAreas.isNotEmpty()) { "योगदानाचा किमान एक प्रकार निवडा" }

      val payload = buildMap<String, Any> {
        put("sevakId", sevakId)
        put("userId", uid)
        put("fullName", cleanName)
        put("mobileNumber", cleanMobile)
        if (cleanEmail != null) {
          put("email", cleanEmail)
        }
        put("address", cleanAddress)
        put("district", cleanDistrict)
        put("city", cleanCity)
        put("contributionAreas", cleanAreas)
        if (cleanOther != null) {
          put("otherContributionNote", cleanOther)
        }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }

      db.collection("parshuram_sevaks").document(sevakId).set(payload).await()

      Result.success(
        ParshuramSevakRecord(
          sevakId = sevakId,
          userId = uid,
          fullName = cleanName,
          mobileNumber = cleanMobile,
          email = cleanEmail,
          address = cleanAddress,
          district = cleanDistrict,
          city = cleanCity,
          contributionAreas = cleanAreas,
          otherContributionNote = cleanOther
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  fun observeMySevakRegistrations(userId: String): Flow<List<ParshuramSevakRecord>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Signed-in user mismatch" }
    val path = "parshuram_sevaks"
    emitAll(
      db.collection("parshuram_sevaks")
        .whereEqualTo("userId", uid)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ParshuramSevakRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          ).sortedByDescending { it.createdAt?.seconds ?: 0L }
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

  fun observeAllSevakRegistrations(): Flow<List<ParshuramSevakRecord>> = flow {
    requireUserId()
    val path = "parshuram_sevaks"
    emitAll(
      db.collection("parshuram_sevaks")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            ParshuramSevakRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeAdmins(): Flow<List<AdminMemberRecord>> = flow {
    requireUserId()
    val path = "admins"
    emitAll(
      db.collection("admins")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            AdminMemberRecord::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
          )
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun addAdmin(adminUid: String, email: String, displayName: String?): Result<Unit> {
    val cleanUid = adminUid.trim()
    val path = "admins/$cleanUid"
    return try {
      requireUserId()
      require(cleanUid.matches(Regex("^[a-zA-Z0-9_\\-]{4,128}$"))) {
        "वैध Firebase User UID टाका"
      }
      val cleanEmail = email.trim()
      require(cleanEmail.length in 3..150) { "वैध ईमेल पत्ता टाका" }
      val payload = buildMap<String, Any> {
        put("userId", cleanUid)
        put("email", cleanEmail)
        if (!displayName.isNullOrBlank()) {
          put("displayName", displayName.trim().take(100))
        }
        put("role", "admin")
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
      }
      db.collection("admins").document(cleanUid).set(payload).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun removeAdmin(adminUid: String): Result<Unit> {
    val path = "admins/$adminUid"
    return try {
      requireUserId()
      db.collection("admins").document(adminUid).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }
}
