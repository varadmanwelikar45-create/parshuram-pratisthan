package com.example.ui.state

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirestoreMemberRegistration
import com.example.data.ParikramaStop
import com.example.data.PratishthanFirestoreRepository
import com.example.data.VisitedStopRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

data class JoinFormState(
  val fullName: String = "",
  val email: String = "",
  val mobileNumber: String = "",
  val sevaInterest: String = "",
  val fullNameError: String? = null,
  val emailError: String? = null,
  val mobileError: String? = null,
  val isSubmitting: Boolean = false,
  val submitError: String? = null,
  val showSuccessModal: Boolean = false,
  val submittedName: String = "",
  val isEditingExisting: Boolean = false
)

class PratishthanViewModel(
  private val repository: PratishthanFirestoreRepository,
  private val currentUserId: String,
  private val initialDisplayName: String,
  private val initialEmail: String
) : ViewModel() {

  val registrationState: StateFlow<UiState<FirestoreMemberRegistration?>> =
    repository.observeMemberRegistration(currentUserId)
      .map<FirestoreMemberRegistration?, UiState<FirestoreMemberRegistration?>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing registration", rootError)
        emit(UiState.Error(rootError.message ?: "माहिती लोड करताना त्रुटी आली"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
      )

  val visitedStopsState: StateFlow<UiState<Map<Int, VisitedStopRecord>>> =
    repository.observeVisitedStops(currentUserId)
      .map<Map<Int, VisitedStopRecord>, UiState<Map<Int, VisitedStopRecord>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing visited stops", rootError)
        emit(UiState.Error(rootError.message ?: "परिक्रमा प्रगती लोड करताना त्रुटी आली"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
      )

  private val _joinFormState = MutableStateFlow(
    JoinFormState(
      fullName = initialDisplayName,
      email = initialEmail
    )
  )
  val joinFormState: StateFlow<JoinFormState> = _joinFormState.asStateFlow()

  private val _selectedStop = MutableStateFlow<ParikramaStop?>(null)
  val selectedStop: StateFlow<ParikramaStop?> = _selectedStop.asStateFlow()

  private val _stopActionMessage = MutableStateFlow<String?>(null)
  val stopActionMessage: StateFlow<String?> = _stopActionMessage.asStateFlow()

  fun selectStop(stop: ParikramaStop?) {
    _selectedStop.value = stop
    _stopActionMessage.value = null
  }

  fun onNameChanged(value: String) {
    _joinFormState.update { it.copy(fullName = value, fullNameError = null, submitError = null) }
  }

  fun onEmailChanged(value: String) {
    _joinFormState.update { it.copy(email = value, emailError = null, submitError = null) }
  }

  fun onMobileChanged(value: String) {
    val normalizedDigits = value.map { ch ->
      when (ch) {
        in '०'..'९' -> ('0' + (ch - '०'))
        else -> ch
      }
    }.filter { it.isDigit() }.take(10).joinToString("")

    _joinFormState.update {
      it.copy(mobileNumber = normalizedDigits, mobileError = null, submitError = null)
    }
  }

  fun onSevaInterestChanged(value: String) {
    _joinFormState.update { it.copy(sevaInterest = value.take(60), submitError = null) }
  }

  fun submitRegistration() {
    val current = _joinFormState.value
    val trimmedName = current.fullName.trim()
    val trimmedEmail = current.email.trim()
    val trimmedMobile = current.mobileNumber.trim()
    val trimmedInterest = current.sevaInterest.trim()

    val nameError = if (trimmedName.length < 2 || trimmedName.length > 100) {
      "कृपया तुमचे पूर्ण नाव टाका (किमान २ अक्षरे)"
    } else null

    val emailError = if (
      trimmedEmail.isEmpty() ||
      trimmedEmail.length > 150 ||
      !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()
    ) {
      "कृपया वैध ईमेल पत्ता टाका"
    } else null

    val mobileError = if (trimmedMobile.length != 10 || !trimmedMobile.all { it.isDigit() }) {
      "कृपया १० अंकी वैध मोबाईल नंबर टाका"
    } else null

    if (nameError != null || emailError != null || mobileError != null) {
      _joinFormState.update {
        it.copy(
          fullNameError = nameError,
          emailError = emailError,
          mobileError = mobileError
        )
      }
      return
    }

    _joinFormState.update { it.copy(isSubmitting = true, submitError = null) }
    viewModelScope.launch {
      val result = repository.saveMemberRegistration(
        userId = currentUserId,
        fullName = trimmedName,
        email = trimmedEmail,
        mobileNumber = trimmedMobile,
        sevaInterest = trimmedInterest.ifBlank { null }
      )
      result.fold(
        onSuccess = {
          _joinFormState.update {
            it.copy(
              isSubmitting = false,
              showSuccessModal = true,
              submittedName = trimmedName,
              isEditingExisting = false
            )
          }
        },
        onFailure = {
          _joinFormState.update {
            it.copy(
              isSubmitting = false,
              submitError = "नोंदणी जतन करताना त्रुटी आली. कृपया पुन्हा प्रयत्न करा."
            )
          }
        }
      )
    }
  }

  fun dismissSuccessModal() {
    _joinFormState.update { it.copy(showSuccessModal = false) }
  }

  fun startEditingRegistration(existing: FirestoreMemberRegistration) {
    _joinFormState.update {
      JoinFormState(
        fullName = existing.fullName,
        email = existing.email,
        mobileNumber = existing.mobileNumber,
        sevaInterest = existing.sevaInterest.orEmpty(),
        isEditingExisting = true
      )
    }
  }

  fun cancelEditingRegistration() {
    _joinFormState.update { it.copy(isEditingExisting = false, submitError = null) }
  }

  fun resetRegistration() {
    viewModelScope.launch {
      val result = repository.deleteMemberRegistration(currentUserId)
      result.fold(
        onSuccess = {
          _joinFormState.value = JoinFormState(
            fullName = initialDisplayName,
            email = initialEmail
          )
        },
        onFailure = {
          _joinFormState.update {
            it.copy(submitError = "नोंदणी रद्द करताना त्रुटी आली.")
          }
        }
      )
    }
  }

  fun toggleStopVisited(stop: ParikramaStop, visited: Boolean, note: String? = null) {
    viewModelScope.launch {
      val result = repository.saveVisitedStop(
        userId = currentUserId,
        stop = stop,
        visited = visited,
        personalNote = note
      )
      result.fold(
        onSuccess = {
          _stopActionMessage.value = if (visited) {
            "टप्पा ${stop.number} दर्शन पूर्ण म्हणून जतन केले"
          } else {
            "टप्पा ${stop.number} नोंद अद्ययावत केली"
          }
        },
        onFailure = {
          _stopActionMessage.value = "माहिती जतन करताना त्रुटी आली"
        }
      )
    }
  }

  private companion object {
    const val TAG = "PratishthanVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
