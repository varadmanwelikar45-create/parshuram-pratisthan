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

class CommunityRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth
) {
  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("Google Sign-In required before accessing Firestore.")
  }

  fun observeMyProfile(userId: String): Flow<CommunityProfileRecord?> = flow {
    requireUserId()
    val path = "community_profiles/$userId"
    emitAll(
      db.collection("community_profiles").document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(
              CommunityProfileRecord::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
          } else {
            null
          }
        }
        .catch { error ->
          logFlowError(error, OperationType.GET, path)
          throw error
        }
    )
  }

  fun observeAllProfiles(): Flow<List<CommunityProfileRecord>> = flow {
    requireUserId()
    val path = "community_profiles"
    emitAll(
      db.collection("community_profiles")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .limit(300)
        .snapshots()
        .map { querySnapshot ->
          querySnapshot.documents.mapNotNull { doc ->
            doc.toObject(
              CommunityProfileRecord::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
          }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path)
          throw error
        }
    )
  }

  fun observeAllPosts(): Flow<List<CommunityPostRecord>> = flow {
    requireUserId()
    val path = "community_posts"
    emitAll(
      db.collection("community_posts")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(200)
        .snapshots()
        .map { querySnapshot ->
          querySnapshot.documents.mapNotNull { doc ->
            doc.toObject(
              CommunityPostRecord::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
          }
        }
        .catch { error ->
          logFlowError(error, OperationType.LIST, path)
          throw error
        }
    )
  }

  suspend fun upsertCommunityProfile(
    userId: String,
    fullName: String,
    mobileNumber: String,
    district: String,
    city: String,
    contributionAreas: List<String>,
    bio: String?,
    photoBase64: String? = null,
    updatePhoto: Boolean = false
  ): Result<CommunityProfileRecord> {
    val path = "community_profiles/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user profile write" }

      val cleanName = fullName.trim().take(100)
      val cleanMobile = normalizeIndianDigits(mobileNumber).filter { it.isDigit() }.take(10)
      val cleanDistrict = district.trim().take(60)
      val cleanCity = city.trim().take(60)
      val cleanAreas = contributionAreas.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
      val cleanBio = bio?.trim()?.take(200)?.ifEmpty { null }
      val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 250_000 }

      val docRef = db.collection("community_profiles").document(uid)
      val existing = docRef.get().await()

      if (existing.exists()) {
        val updates = mutableMapOf<String, Any>(
          "fullName" to cleanName,
          "mobileNumber" to cleanMobile,
          "district" to cleanDistrict,
          "city" to cleanCity,
          "contributionAreas" to cleanAreas,
          "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanBio != null) {
          updates["bio"] = cleanBio
        } else {
          updates["bio"] = FieldValue.delete()
        }
        if (updatePhoto) {
          if (cleanPhoto != null) {
            updates["photoBase64"] = cleanPhoto
          } else {
            updates["photoBase64"] = FieldValue.delete()
          }
        }
        docRef.update(updates).await()
      } else {
        val payload = mutableMapOf<String, Any>(
          "userId" to uid,
          "fullName" to cleanName,
          "mobileNumber" to cleanMobile,
          "district" to cleanDistrict,
          "city" to cleanCity,
          "contributionAreas" to cleanAreas,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp()
        )
        if (cleanBio != null) {
          payload["bio"] = cleanBio
        }
        if (cleanPhoto != null) {
          payload["photoBase64"] = cleanPhoto
        }
        docRef.set(payload).await()
      }

      val persistedPhoto = if (updatePhoto) cleanPhoto else existing.getString("photoBase64")
      Result.success(
        CommunityProfileRecord(
          userId = uid,
          fullName = cleanName,
          mobileNumber = cleanMobile,
          district = cleanDistrict,
          city = cleanCity,
          contributionAreas = cleanAreas,
          bio = cleanBio,
          photoBase64 = persistedPhoto
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateProfilePhoto(
    userId: String,
    photoBase64: String?
  ): Result<Unit> {
    val path = "community_profiles/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Refusing cross-user photo update" }

      val docRef = db.collection("community_profiles").document(uid)
      val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() }
      if (cleanPhoto != null) {
        require(cleanPhoto.length <= 250_000) { "फोटोचा आकार मर्यादेपेक्षा जास्त आहे." }
      }

      val updates = mutableMapOf<String, Any>(
        "updatedAt" to FieldValue.serverTimestamp()
      )
      updates["photoBase64"] = cleanPhoto ?: FieldValue.delete()
      docRef.update(updates).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun createCommunityPost(
    authorProfile: CommunityProfileRecord,
    caption: String,
    photoBase64: String?
  ): Result<CommunityPostRecord> {
    val postId = generateCommunityPostId()
    val path = "community_posts/$postId"
    return try {
      val uid = requireUserId()
      check(uid == authorProfile.userId) { "Refusing post creation for another user" }

      val cleanCaption = caption.trim().take(1000)
      val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() }
      require(cleanCaption.isNotEmpty() || cleanPhoto != null) {
        "कृपया पोस्टमध्ये माहिती लिहा किंवा फोटो जोडा."
      }
      if (cleanPhoto != null) {
        require(cleanPhoto.length <= 700_000) { "पोस्ट फोटोचा आकार मर्यादेपेक्षा जास्त आहे." }
      }

      val payload = mutableMapOf<String, Any>(
        "postId" to postId,
        "authorUserId" to uid,
        "authorName" to authorProfile.fullName.trim().take(100),
        "authorCity" to authorProfile.city.trim().take(60),
        "authorDistrict" to authorProfile.district.trim().take(60),
        "caption" to cleanCaption,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )
      val cleanAuthorPhoto = authorProfile.photoBase64?.takeIf { it.isNotBlank() && it.length <= 250_000 }
      if (cleanAuthorPhoto != null) {
        payload["authorPhotoBase64"] = cleanAuthorPhoto
      }
      if (cleanPhoto != null) {
        payload["photoBase64"] = cleanPhoto
      }

      db.collection("community_posts").document(postId).set(payload).await()

      Result.success(
        CommunityPostRecord(
          postId = postId,
          authorUserId = uid,
          authorName = authorProfile.fullName.trim().take(100),
          authorCity = authorProfile.city.trim().take(60),
          authorDistrict = authorProfile.district.trim().take(60),
          authorPhotoBase64 = cleanAuthorPhoto,
          caption = cleanCaption,
          photoBase64 = cleanPhoto
        )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteCommunityPost(postId: String): Result<Unit> {
    val path = "community_posts/$postId"
    return try {
      requireUserId()
      db.collection("community_posts").document(postId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private fun logFlowError(error: Throwable, op: OperationType, path: String) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val exceptionToLog = firestoreError ?: (error as? Exception)
    if (exceptionToLog != null && auth.currentUser != null) {
      handleFirestoreError(exceptionToLog, op, path)
    }
  }
}
