package com.example.ui.state

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommunityPostRecord
import com.example.data.CommunityProfileRecord
import com.example.data.CommunityRepository
import com.example.data.POST_PHOTO_JPEG_QUALITY
import com.example.data.POST_PHOTO_MAX_BASE64_CHARS
import com.example.data.POST_PHOTO_MAX_DIMENSION_PX
import com.example.data.PROFILE_PHOTO_JPEG_QUALITY
import com.example.data.PROFILE_PHOTO_MAX_BASE64_CHARS
import com.example.data.PROFILE_PHOTO_MAX_DIMENSION_PX
import com.example.data.encodeUriToCompressedBase64
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostComposerState(
  val caption: String = "",
  val selectedPhotoBase64: String? = null,
  val isProcessingPhoto: Boolean = false,
  val isSubmitting: Boolean = false,
  val errorMessage: String? = null,
  val postCreatedSuccess: Boolean = false
)

class CommunityViewModel(
  private val repository: CommunityRepository,
  val currentUserId: String
) : ViewModel() {

  private val _isLoadingMyProfile = MutableStateFlow(true)
  val isLoadingMyProfile: StateFlow<Boolean> = _isLoadingMyProfile.asStateFlow()

  private val _isLoadingProfiles = MutableStateFlow(true)
  val isLoadingProfiles: StateFlow<Boolean> = _isLoadingProfiles.asStateFlow()

  private val _isLoadingPosts = MutableStateFlow(true)
  val isLoadingPosts: StateFlow<Boolean> = _isLoadingPosts.asStateFlow()

  private val _memberSearchQuery = MutableStateFlow("")
  val memberSearchQuery: StateFlow<String> = _memberSearchQuery.asStateFlow()

  private val _isUpdatingPhoto = MutableStateFlow(false)
  val isUpdatingPhoto: StateFlow<Boolean> = _isUpdatingPhoto.asStateFlow()

  private val _statusMessage = MutableStateFlow<String?>(null)
  val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  private val _postComposer = MutableStateFlow(PostComposerState())
  val postComposer: StateFlow<PostComposerState> = _postComposer.asStateFlow()

  private val _deletingPostIds = MutableStateFlow<Set<String>>(emptySet())
  val deletingPostIds: StateFlow<Set<String>> = _deletingPostIds.asStateFlow()

  val myProfile: StateFlow<CommunityProfileRecord?> =
    repository.observeMyProfile(currentUserId)
      .onEach { _isLoadingMyProfile.value = false }
      .catch { error ->
        rethrowIfPureCancellation(error)
        _isLoadingMyProfile.value = false
        Log.w(TAG, "Error observing my community profile", error)
        emit(null)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
      )

  val allProfiles: StateFlow<List<CommunityProfileRecord>> =
    repository.observeAllProfiles()
      .onEach { _isLoadingProfiles.value = false }
      .catch { error ->
        rethrowIfPureCancellation(error)
        _isLoadingProfiles.value = false
        Log.w(TAG, "Error observing community profiles", error)
        _errorMessage.value = "सदस्य प्रोफाइल्स लोड करताना अडचण आली."
        emit(emptyList())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
      )

  val allPosts: StateFlow<List<CommunityPostRecord>> =
    repository.observeAllPosts()
      .onEach { _isLoadingPosts.value = false }
      .catch { error ->
        rethrowIfPureCancellation(error)
        _isLoadingPosts.value = false
        Log.w(TAG, "Error observing community posts", error)
        _errorMessage.value = "पोस्ट्स लोड करताना अडचण आली."
        emit(emptyList())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
      )

  val myPosts: StateFlow<List<CommunityPostRecord>> =
    allPosts
      .map { posts -> posts.filter { it.authorUserId == currentUserId } }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
      )

  fun onMemberSearchChanged(query: String) {
    _memberSearchQuery.value = query
  }

  fun clearMessages() {
    _statusMessage.value = null
    _errorMessage.value = null
  }

  fun updateProfilePhotoFromUri(context: Context, uri: Uri, onDone: ((Boolean) -> Unit)? = null) {
    if (_isUpdatingPhoto.value) return
    _isUpdatingPhoto.value = true
    _errorMessage.value = null
    _statusMessage.value = null

    viewModelScope.launch {
      val encodeResult = encodeUriToCompressedBase64(
        context = context.applicationContext,
        uri = uri,
        maxDimensionPx = PROFILE_PHOTO_MAX_DIMENSION_PX,
        jpegQuality = PROFILE_PHOTO_JPEG_QUALITY,
        maxBase64Chars = PROFILE_PHOTO_MAX_BASE64_CHARS,
        squareCrop = true
      )

      encodeResult.fold(
        onSuccess = { base64 ->
          val saveResult = repository.updateProfilePhoto(currentUserId, base64)
          saveResult.fold(
            onSuccess = {
              _isUpdatingPhoto.value = false
              _statusMessage.value = "प्रोफाइल फोटो यशस्वीरित्या अपडेट झाला!"
              onDone?.invoke(true)
            },
            onFailure = { e ->
              _isUpdatingPhoto.value = false
              _errorMessage.value = "फोटो सेव्ह करताना त्रुटी: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
              onDone?.invoke(false)
            }
          )
        },
        onFailure = { e ->
          _isUpdatingPhoto.value = false
          _errorMessage.value = e.localizedMessage ?: "फोटो तयार करताना अडचण आली."
          onDone?.invoke(false)
        }
      )
    }
  }

  fun removeProfilePhoto() {
    if (_isUpdatingPhoto.value) return
    _isUpdatingPhoto.value = true
    _errorMessage.value = null

    viewModelScope.launch {
      val res = repository.updateProfilePhoto(currentUserId, null)
      _isUpdatingPhoto.value = false
      res.fold(
        onSuccess = { _statusMessage.value = "प्रोफाइल फोटो काढला गेला." },
        onFailure = { e ->
          _errorMessage.value = "फोटो काढताना त्रुटी: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
        }
      )
    }
  }

  // --- Post Composer Handlers ---
  fun onPostCaptionChanged(value: String) {
    _postComposer.update {
      it.copy(
        caption = value.take(1000),
        errorMessage = null,
        postCreatedSuccess = false
      )
    }
  }

  fun onPostPhotoSelected(context: Context, uri: Uri) {
    _postComposer.update { it.copy(isProcessingPhoto = true, errorMessage = null) }
    viewModelScope.launch {
      val encodeResult = encodeUriToCompressedBase64(
        context = context.applicationContext,
        uri = uri,
        maxDimensionPx = POST_PHOTO_MAX_DIMENSION_PX,
        jpegQuality = POST_PHOTO_JPEG_QUALITY,
        maxBase64Chars = POST_PHOTO_MAX_BASE64_CHARS,
        squareCrop = false
      )
      encodeResult.fold(
        onSuccess = { base64 ->
          _postComposer.update {
            it.copy(
              selectedPhotoBase64 = base64,
              isProcessingPhoto = false,
              errorMessage = null
            )
          }
        },
        onFailure = { e ->
          _postComposer.update {
            it.copy(
              isProcessingPhoto = false,
              errorMessage = e.localizedMessage ?: "फोटो जोडताना अडचण आली."
            )
          }
        }
      )
    }
  }

  fun clearPostPhoto() {
    _postComposer.update { it.copy(selectedPhotoBase64 = null, errorMessage = null) }
  }

  fun resetPostComposer() {
    _postComposer.value = PostComposerState()
  }

  fun submitPost(onSuccess: () -> Unit) {
    val profile = myProfile.value
    if (profile == null) {
      _postComposer.update {
        it.copy(errorMessage = "पोस्ट तयार करण्यासाठी कृपया आधी आपली प्रोफाइल तयार करा.")
      }
      return
    }
    val state = _postComposer.value
    if (state.isSubmitting || state.isProcessingPhoto) return

    val cleanCaption = state.caption.trim()
    val hasPhoto = !state.selectedPhotoBase64.isNullOrBlank()
    if (cleanCaption.isEmpty() && !hasPhoto) {
      _postComposer.update {
        it.copy(errorMessage = "कृपया पोस्टसाठी काही माहिती लिहा किंवा फोटो जोडा.")
      }
      return
    }

    _postComposer.update { it.copy(isSubmitting = true, errorMessage = null) }
    viewModelScope.launch {
      val res = repository.createCommunityPost(
        authorProfile = profile,
        caption = cleanCaption,
        photoBase64 = state.selectedPhotoBase64
      )
      res.fold(
        onSuccess = {
          _postComposer.value = PostComposerState(postCreatedSuccess = true)
          _statusMessage.value = "तुमची पोस्ट यशस्वीरित्या शेअर झाली!"
          onSuccess()
        },
        onFailure = { e ->
          _postComposer.update {
            it.copy(
              isSubmitting = false,
              errorMessage = "पोस्ट शेअर करताना त्रुटी: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
            )
          }
        }
      )
    }
  }

  fun deletePost(postId: String) {
    if (postId in _deletingPostIds.value) return
    _deletingPostIds.update { it + postId }
    _errorMessage.value = null

    viewModelScope.launch {
      val res = repository.deleteCommunityPost(postId)
      _deletingPostIds.update { it - postId }
      res.fold(
        onSuccess = { _statusMessage.value = "पोस्ट काढून टाकली." },
        onFailure = { e ->
          _errorMessage.value = "पोस्ट काढताना त्रुटी: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
        }
      )
    }
  }

  private fun rethrowIfPureCancellation(error: Throwable) {
    val firestoreError = generateSequence(error) { it.cause }
      .filterIsInstance<FirebaseFirestoreException>()
      .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
  }

  private companion object {
    const val TAG = "CommunityVM"
  }
}
