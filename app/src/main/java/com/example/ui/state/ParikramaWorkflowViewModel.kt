package com.example.ui.state

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminMemberRecord
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.CENTRAL_SPREADSHEET_NAME
import com.example.data.CommunityProfileRecord
import com.example.data.CommunityRepository
import com.example.data.DriveConfigRecord
import com.example.data.DriveSyncStatus
import com.example.data.GoogleDriveSyncService
import com.example.data.ParikramaAdminRepository
import com.example.data.ParikramaRegistrationRecord
import com.example.data.ParikramaTravellerRecord
import com.example.data.ParshuramSevakRecord
import com.example.data.TravellerInputDraft
import com.example.data.formatRegistrationDateNow
import com.example.data.generateClientRequestId
import com.example.data.generateSevakId
import com.example.data.normalizeIndianDigits
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ParikramaRegFormState(
  val travellerCount: Int = 1,
  val travellers: List<TravellerInputDraft> = listOf(TravellerInputDraft(travellerNumber = 1)),
  val draftClientRequestId: String = generateClientRequestId(),
  val isSubmitting: Boolean = false,
  val submitError: String? = null,
  val validationSummaryError: String? = null,
  val submittedRegistration: ParikramaRegistrationRecord? = null,
  val submittedTravellers: List<ParikramaTravellerRecord> = emptyList(),
  val submittedSyncMessage: String? = null
)

data class SevakFormState(
  val fullName: String = "",
  val mobileNumber: String = "",
  val email: String = "",
  val address: String = "",
  val district: String = "",
  val city: String = "",
  val selectedAreas: Set<String> = emptySet(),
  val otherNote: String = "",
  val fullNameError: String? = null,
  val mobileError: String? = null,
  val emailError: String? = null,
  val addressError: String? = null,
  val districtError: String? = null,
  val cityError: String? = null,
  val areasError: String? = null,
  val isSubmitting: Boolean = false,
  val submitError: String? = null,
  val submittedSevak: ParshuramSevakRecord? = null
)

data class AdminDashboardState(
  val isCheckingAdmin: Boolean = true,
  val isAdmin: Boolean = false,
  val isOwner: Boolean = false,
  val searchQuery: String = "",
  val allRegistrations: List<ParikramaRegistrationRecord> = emptyList(),
  val allSevaks: List<ParshuramSevakRecord> = emptyList(),
  val admins: List<AdminMemberRecord> = emptyList(),
  val selectedRegistration: ParikramaRegistrationRecord? = null,
  val selectedTravellers: List<ParikramaTravellerRecord> = emptyList(),
  val isLoadingTravellers: Boolean = false,
  val adminError: String? = null,
  val isSyncingDrive: Boolean = false,
  val isCreatingSheet: Boolean = false,
  val driveStatusMessage: String? = null,
  val driveErrorMessage: String? = null,
  val isExportingCsv: Boolean = false
)

class ParikramaWorkflowViewModel(
  private val repository: ParikramaAdminRepository,
  private val communityRepository: CommunityRepository,
  private val currentUserId: String,
  private val currentUserEmail: String?,
  private val isEmailVerified: Boolean,
  initialDisplayName: String
) : ViewModel() {

  val driveConfigState: StateFlow<DriveConfigRecord?> =
    repository.observeDriveConfig()
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing Drive config", error)
        emit(null)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
      )

  val myParikramaRegistrations: StateFlow<List<ParikramaRegistrationRecord>> =
    repository.observeMyParikramaRegistrations(currentUserId)
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing own Parikrama registrations", error)
        emit(emptyList())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
      )

  val mySevakRegistrations: StateFlow<List<ParshuramSevakRecord>> =
    repository.observeMySevakRegistrations(currentUserId)
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Error observing own Sevak registrations", error)
        emit(emptyList())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
      )

  private val _parikramaForm = MutableStateFlow(ParikramaRegFormState())
  val parikramaForm: StateFlow<ParikramaRegFormState> = _parikramaForm.asStateFlow()

  private val _sevakForm = MutableStateFlow(
    SevakFormState(
      fullName = initialDisplayName,
      email = currentUserEmail.orEmpty()
    )
  )
  val sevakForm: StateFlow<SevakFormState> = _sevakForm.asStateFlow()

  private val _adminState = MutableStateFlow(AdminDashboardState())
  val adminState: StateFlow<AdminDashboardState> = _adminState.asStateFlow()

  // OAuth access token is kept strictly in memory and never persisted to disk or Firestore.
  private val _driveAccessToken = MutableStateFlow<String?>(null)
  val driveAccessToken: StateFlow<String?> = _driveAccessToken.asStateFlow()

  private var adminJobs: MutableList<Job> = mutableListOf()

  init {
    viewModelScope.launch {
      val owner = isEmailVerified &&
        currentUserEmail.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)
      val admin = repository.checkIsAdmin(currentUserId, currentUserEmail, isEmailVerified)
      _adminState.update {
        it.copy(
          isCheckingAdmin = false,
          isAdmin = admin,
          isOwner = owner
        )
      }
      if (admin) {
        startAdminObservers(includeAdminList = owner)
      }
    }
  }

  private fun startAdminObservers(includeAdminList: Boolean) {
    adminJobs.forEach { it.cancel() }
    adminJobs.clear()

    adminJobs += viewModelScope.launch {
      repository.observeAllParikramaRegistrations()
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          _adminState.update {
            it.copy(adminError = "परिक्रमा नोंदण्या लोड करताना त्रुटी: ${error.localizedMessage.orEmpty()}")
          }
        }
        .collect { list ->
          _adminState.update { it.copy(allRegistrations = list) }
        }
    }

    adminJobs += viewModelScope.launch {
      repository.observeAllSevakRegistrations()
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          _adminState.update {
            it.copy(adminError = "सेवक नोंदण्या लोड करताना त्रुटी: ${error.localizedMessage.orEmpty()}")
          }
        }
        .collect { list ->
          _adminState.update { it.copy(allSevaks = list) }
        }
    }

    if (includeAdminList) {
      adminJobs += viewModelScope.launch {
        repository.observeAdmins()
          .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
          }
          .collect { list ->
            _adminState.update { it.copy(admins = list) }
          }
      }
    }
  }

  // --- Drive OAuth Token Management (in-memory only) ---
  fun setDriveAccessToken(token: String?, autoSyncIfAdmin: Boolean = true) {
    val cleanToken = token?.takeIf { it.isNotBlank() }
    _driveAccessToken.value = cleanToken
    if (cleanToken != null) {
      _adminState.update {
        it.copy(
          driveErrorMessage = null,
          driveStatusMessage = "Google Sheets यशस्वीरित्या जोडले गेले आहे."
        )
      }
      val hasPending = _adminState.value.allRegistrations.any {
        it.driveSyncStatus != DriveSyncStatus.SYNCED.code
      }
      val hasLinkedSheet = !driveConfigState.value?.spreadsheetId.isNullOrBlank()
      if (autoSyncIfAdmin && _adminState.value.isAdmin && hasLinkedSheet && hasPending && !_adminState.value.isSyncingDrive) {
        syncAllPendingToGoogleDrive()
      }
    }
  }

  fun setDriveError(message: String) {
    _adminState.update {
      it.copy(
        isCreatingSheet = false,
        isSyncingDrive = false,
        driveErrorMessage = message
      )
    }
  }

  // --- Multi-Person Parikrama Registration Handlers ---
  fun setTravellerCount(newCount: Int) {
    val clamped = newCount.coerceIn(1, 20)
    _parikramaForm.update { state ->
      val currentList = state.travellers
      val resized = (1..clamped).map { num ->
        currentList.getOrNull(num - 1) ?: TravellerInputDraft(travellerNumber = num)
      }
      state.copy(
        travellerCount = clamped,
        travellers = resized,
        validationSummaryError = null,
        submitError = null
      )
    }
  }

  fun updateTraveller(index: Int, transform: (TravellerInputDraft) -> TravellerInputDraft) {
    _parikramaForm.update { state ->
      val updated = state.travellers.mapIndexed { idx, draft ->
        if (idx == index) transform(draft) else draft
      }
      state.copy(
        travellers = updated,
        validationSummaryError = null,
        submitError = null
      )
    }
  }

  fun submitParikramaRegistration() {
    val current = _parikramaForm.value
    if (current.isSubmitting || current.submittedRegistration != null) return

    var hasAnyError = false
    val validated = current.travellers.map { draft ->
      val cleanName = draft.fullName.trim()
      val cleanMobile = normalizeIndianDigits(draft.mobileNumber).filter { it.isDigit() }
      val cleanAddress = draft.address.trim()
      val ageDigits = normalizeIndianDigits(draft.age).filter { it.isDigit() }
      val ageInt = ageDigits.toIntOrNull()
      val cleanAadhaar = normalizeIndianDigits(draft.aadhaarNumber).filter { it.isDigit() }

      val nameErr = if (cleanName.length < 2) "पूर्ण नाव टाका (किमान २ अक्षरे)" else null
      val mobErr = if (cleanMobile.length != 10) "१० अंकी वैध मोबाईल नंबर टाका" else null
      val addrErr = if (cleanAddress.length < 5) "संपूर्ण पत्ता टाका" else null
      val ageErr = if (ageInt == null || ageInt !in 1..120) "वैध वय टाका (१ ते १२०)" else null
      val aadhErr = if (cleanAadhaar.length != 12) "१२ अंकी वैध आधार क्रमांक टाका" else null
      val medErr = if (draft.medicalDetails.trim().length < 2) {
        "कृपया आरोग्यविषयक माहिती लिहा (काही आजार नसल्यास 'काही नाही' लिहा)"
      } else null

      if (nameErr != null || mobErr != null || addrErr != null ||
        ageErr != null || aadhErr != null || medErr != null
      ) {
        hasAnyError = true
      }

      draft.copy(
        fullNameError = nameErr,
        mobileError = mobErr,
        addressError = addrErr,
        ageError = ageErr,
        aadhaarError = aadhErr,
        medicalDetailsError = medErr
      )
    }

    if (hasAnyError) {
      _parikramaForm.update {
        it.copy(
          travellers = validated,
          validationSummaryError = "कृपया सर्व प्रवाशांची अनिवार्य माहिती अचूक भरा."
        )
      }
      return
    }

    val driveCfg = driveConfigState.value
    val activeToken = _driveAccessToken.value
    val initialStatus = if (driveCfg == null || driveCfg.spreadsheetId.isBlank()) {
      DriveSyncStatus.NOT_CONFIGURED
    } else {
      DriveSyncStatus.PENDING
    }

    val regDateText = formatRegistrationDateNow()
    _parikramaForm.update { it.copy(isSubmitting = true, submitError = null, validationSummaryError = null) }

    viewModelScope.launch {
      val dbResult = repository.submitParikramaRegistration(
        userId = currentUserId,
        clientRequestId = current.draftClientRequestId,
        registrationDateText = regDateText,
        travellers = validated,
        initialSyncStatus = initialStatus
      )

      dbResult.fold(
        onSuccess = { (savedReg, savedTravellers) ->
          var finalReg = savedReg
          var syncNote = ""

          if (driveCfg != null && driveCfg.spreadsheetId.isNotBlank() && !activeToken.isNullOrBlank()) {
            val appendRes = GoogleDriveSyncService.appendRegistrationRows(
              accessToken = activeToken,
              spreadsheetId = driveCfg.spreadsheetId,
              registration = savedReg,
              travellers = savedTravellers
            )
            appendRes.fold(
              onSuccess = { outcome ->
                repository.updateDriveSyncStatus(
                  registrationId = savedReg.registrationId,
                  status = DriveSyncStatus.SYNCED,
                  spreadsheetId = driveCfg.spreadsheetId,
                  syncedRowCount = outcome.appendedRows + outcome.skippedDuplicates,
                  errorMessage = null
                )
                finalReg = savedReg.copy(
                  driveSyncStatus = DriveSyncStatus.SYNCED.code,
                  driveSpreadsheetId = driveCfg.spreadsheetId,
                  driveSyncedRowCount = (outcome.appendedRows + outcome.skippedDuplicates).toLong()
                )
                syncNote = "सर्व ${savedTravellers.size} प्रवाशांची माहिती थेट '${driveCfg.spreadsheetName}' Google Sheet मध्ये यशस्वीरित्या जोडली गेली."
              },
              onFailure = { driveErr ->
                val msg = driveErr.localizedMessage ?: "Google Sheets सिंक अपयशी"
                repository.updateDriveSyncStatus(
                  registrationId = savedReg.registrationId,
                  status = DriveSyncStatus.FAILED,
                  spreadsheetId = driveCfg.spreadsheetId,
                  syncedRowCount = 0,
                  errorMessage = msg
                )
                finalReg = savedReg.copy(
                  driveSyncStatus = DriveSyncStatus.FAILED.code,
                  driveSyncError = msg
                )
                syncNote = "नोंदणी सुरक्षित जतन झाली आहे. Google Sheet सिंक पुन्हा करावे लागेल: $msg"
              }
            )
          } else {
            syncNote = if (driveCfg == null || driveCfg.spreadsheetId.isBlank()) {
              "नोंदणी सुरक्षित जतन झाली आहे. प्रशासक '$CENTRAL_SPREADSHEET_NAME' Google Sheet जोडल्यानंतर ही नोंद शीटमध्ये सिंक होईल."
            } else {
              "नोंदणी सुरक्षित जतन झाली आहे आणि '${driveCfg.spreadsheetName}' Google Sheet मध्ये ऑटो-सिंकसाठी रांगेत आहे."
            }
          }

          _parikramaForm.update {
            it.copy(
              isSubmitting = false,
              submittedRegistration = finalReg,
              submittedTravellers = savedTravellers,
              submittedSyncMessage = syncNote
            )
          }
        },
        onFailure = { e ->
          _parikramaForm.update {
            it.copy(
              isSubmitting = false,
              submitError = "नोंदणी जतन करताना त्रुटी आली: ${e.localizedMessage ?: "कृपया पुन्हा प्रयत्न करा."}"
            )
          }
        }
      )
    }
  }

  fun startNewParikramaRegistration() {
    _parikramaForm.value = ParikramaRegFormState()
  }

  // --- Separate Parshuram Sevak Registration Handlers ---
  fun onSevakNameChanged(v: String) = _sevakForm.update { it.copy(fullName = v, fullNameError = null, submitError = null) }
  fun onSevakMobileChanged(v: String) {
    val digits = normalizeIndianDigits(v).filter { it.isDigit() }.take(10)
    _sevakForm.update { it.copy(mobileNumber = digits, mobileError = null, submitError = null) }
  }
  fun onSevakEmailChanged(v: String) = _sevakForm.update { it.copy(email = v, emailError = null, submitError = null) }
  fun onSevakAddressChanged(v: String) = _sevakForm.update { it.copy(address = v, addressError = null, submitError = null) }
  fun onSevakDistrictChanged(v: String) = _sevakForm.update { it.copy(district = v, districtError = null, submitError = null) }
  fun onSevakCityChanged(v: String) = _sevakForm.update { it.copy(city = v, cityError = null, submitError = null) }
  fun onSevakOtherNoteChanged(v: String) = _sevakForm.update { it.copy(otherNote = v.take(200), submitError = null) }
  fun toggleSevakArea(area: String) {
    _sevakForm.update { state ->
      val updated = if (area in state.selectedAreas) state.selectedAreas - area else state.selectedAreas + area
      state.copy(selectedAreas = updated, areasError = null, submitError = null)
    }
  }

  fun submitParshuramSevak() {
    val s = _sevakForm.value
    if (s.isSubmitting) return

    val nameErr = if (s.fullName.trim().length < 2) "कृपया पूर्ण नाव टाका" else null
    val mobErr = if (s.mobileNumber.length != 10) "कृपया १० अंकी वैध मोबाईल नंबर टाका" else null
    val emailTrim = s.email.trim()
    val emailErr = if (emailTrim.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(emailTrim).matches()) {
      "वैध ईमेल पत्ता टाका किंवा रिकामा ठेवा"
    } else null
    val addrErr = if (s.address.trim().length < 5) "कृपया संपूर्ण पत्ता टाका" else null
    val distErr = if (s.district.trim().length < 2) "कृपया जिल्ह्याचे नाव टाका" else null
    val cityErr = if (s.city.trim().length < 2) "कृपया शहराचे नाव टाका" else null
    val areasErr = if (s.selectedAreas.isEmpty()) "योगदानाचा किमान एक प्रकार निवडा" else null

    if (listOf(nameErr, mobErr, emailErr, addrErr, distErr, cityErr, areasErr).any { it != null }) {
      _sevakForm.update {
        it.copy(
          fullNameError = nameErr,
          mobileError = mobErr,
          emailError = emailErr,
          addressError = addrErr,
          districtError = distErr,
          cityError = cityErr,
          areasError = areasErr
        )
      }
      return
    }

    _sevakForm.update { it.copy(isSubmitting = true, submitError = null) }
    val sevakId = generateSevakId()

    viewModelScope.launch {
      val cleanAreas = s.selectedAreas.toList()
      val cleanNote = s.otherNote.ifBlank { null }
      val result = repository.submitParshuramSevak(
        userId = currentUserId,
        sevakId = sevakId,
        fullName = s.fullName,
        mobileNumber = s.mobileNumber,
        email = emailTrim.ifEmpty { null },
        address = s.address,
        district = s.district,
        city = s.city,
        contributionAreas = cleanAreas,
        otherContributionNote = cleanNote
      )
      result.fold(
        onSuccess = { saved ->
          val profileResult = communityRepository.upsertCommunityProfile(
            userId = currentUserId,
            fullName = saved.fullName,
            mobileNumber = saved.mobileNumber,
            district = saved.district,
            city = saved.city,
            contributionAreas = saved.contributionAreas,
            bio = saved.otherContributionNote,
            updatePhoto = false
          )
          profileResult.fold(
            onSuccess = {
              _sevakForm.update {
                it.copy(
                  isSubmitting = false,
                  submittedSevak = saved
                )
              }
            },
            onFailure = { profileErr ->
              Log.w(TAG, "Failed to upsert community profile after sevak registration", profileErr)
              _sevakForm.update {
                it.copy(
                  isSubmitting = false,
                  submitError = "माहिती जतन झाली, पण प्रोफाइल तयार करताना अडचण आली: ${profileErr.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
                )
              }
            }
          )
        },
        onFailure = { e ->
          _sevakForm.update {
            it.copy(
              isSubmitting = false,
              submitError = "नोंदणी जतन करताना त्रुटी: ${e.localizedMessage ?: "पुन्हा प्रयत्न करा."}"
            )
          }
        }
      )
    }
  }

  fun prefillSevakFormFromExisting(
    profile: CommunityProfileRecord?,
    latestSevak: ParshuramSevakRecord?
  ) {
    _sevakForm.update { state ->
      state.copy(
        fullName = latestSevak?.fullName?.ifBlank { null } ?: profile?.fullName?.ifBlank { null } ?: state.fullName,
        mobileNumber = latestSevak?.mobileNumber?.ifBlank { null } ?: profile?.mobileNumber?.ifBlank { null } ?: state.mobileNumber,
        email = latestSevak?.email?.ifBlank { null } ?: state.email,
        address = latestSevak?.address?.ifBlank { null } ?: state.address,
        district = latestSevak?.district?.ifBlank { null } ?: profile?.district?.ifBlank { null } ?: state.district,
        city = latestSevak?.city?.ifBlank { null } ?: profile?.city?.ifBlank { null } ?: state.city,
        selectedAreas = latestSevak?.contributionAreas?.toSet()?.ifEmpty { null }
          ?: profile?.contributionAreas?.toSet()?.ifEmpty { null }
          ?: state.selectedAreas,
        otherNote = latestSevak?.otherContributionNote ?: profile?.bio ?: state.otherNote,
        fullNameError = null,
        mobileError = null,
        emailError = null,
        addressError = null,
        districtError = null,
        cityError = null,
        areasError = null,
        submitError = null
      )
    }
  }

  fun activateProfileFromExistingSevak(
    record: ParshuramSevakRecord,
    onComplete: (Boolean, String?) -> Unit
  ) {
    viewModelScope.launch {
      val res = communityRepository.upsertCommunityProfile(
        userId = currentUserId,
        fullName = record.fullName,
        mobileNumber = record.mobileNumber,
        district = record.district,
        city = record.city,
        contributionAreas = record.contributionAreas,
        bio = record.otherContributionNote,
        updatePhoto = false
      )
      res.fold(
        onSuccess = { onComplete(true, null) },
        onFailure = { e -> onComplete(false, e.localizedMessage) }
      )
    }
  }

  fun dismissSevakSuccess() {
    _sevakForm.update {
      SevakFormState(
        fullName = it.fullName,
        email = it.email
      )
    }
  }

  // --- Admin Panel Actions ---
  fun onAdminSearchChanged(query: String) {
    _adminState.update { it.copy(searchQuery = query) }
  }

  fun selectRegistrationForInspection(reg: ParikramaRegistrationRecord?) {
    if (reg == null) {
      _adminState.update { it.copy(selectedRegistration = null, selectedTravellers = emptyList()) }
      return
    }
    _adminState.update {
      it.copy(
        selectedRegistration = reg,
        selectedTravellers = emptyList(),
        isLoadingTravellers = true,
        adminError = null
      )
    }
    viewModelScope.launch {
      val res = repository.getTravellersForRegistration(reg.registrationId)
      res.fold(
        onSuccess = { list ->
          _adminState.update {
            it.copy(selectedTravellers = list, isLoadingTravellers = false)
          }
        },
        onFailure = { e ->
          _adminState.update {
            it.copy(
              isLoadingTravellers = false,
              adminError = "प्रवासी तपशील लोड करताना त्रुटी: ${e.localizedMessage.orEmpty()}"
            )
          }
        }
      )
    }
  }

  fun findAndConnectExistingSpreadsheet() {
    val token = _driveAccessToken.value
    if (token.isNullOrBlank()) {
      _adminState.update {
        it.copy(driveErrorMessage = "कृपया आधी 'Google Sheets परवानगी द्या' बटणावर टॅप करा.")
      }
      return
    }

    _adminState.update { it.copy(isCreatingSheet = true, driveErrorMessage = null, driveStatusMessage = null) }
    viewModelScope.launch {
      val res = GoogleDriveSyncService.findExistingSpreadsheetByName(
        accessToken = token,
        targetName = CENTRAL_SPREADSHEET_NAME
      )
      handleLinkedSpreadsheetResult(res)
    }
  }

  fun connectExistingSpreadsheetByLinkOrId(spreadsheetInput: String) {
    val token = _driveAccessToken.value
    if (token.isNullOrBlank()) {
      _adminState.update {
        it.copy(driveErrorMessage = "कृपया आधी 'Google Sheets परवानगी द्या' बटणावर टॅप करा.")
      }
      return
    }
    val spreadsheetId = GoogleDriveSyncService.extractSpreadsheetId(spreadsheetInput)
    if (spreadsheetId.length < 15) {
      _adminState.update {
        it.copy(driveErrorMessage = "कृपया विद्यमान '$CENTRAL_SPREADSHEET_NAME' Google Sheet ची वैध लिंक किंवा Spreadsheet ID टाका.")
      }
      return
    }

    _adminState.update { it.copy(isCreatingSheet = true, driveErrorMessage = null, driveStatusMessage = null) }
    viewModelScope.launch {
      val res = GoogleDriveSyncService.connectExistingSpreadsheet(
        accessToken = token,
        spreadsheetInput = spreadsheetId
      )
      handleLinkedSpreadsheetResult(res)
    }
  }

  private suspend fun handleLinkedSpreadsheetResult(res: Result<com.example.data.LinkedSpreadsheetInfo>) {
    res.fold(
      onSuccess = { linked ->
        val saveRes = repository.saveDriveConfig(
          folderId = linked.folderId,
          spreadsheetId = linked.spreadsheetId,
          spreadsheetName = linked.spreadsheetName,
          spreadsheetUrl = linked.spreadsheetUrl,
          headerConfigured = true
        )
        saveRes.fold(
          onSuccess = {
            val headerNote = if (linked.headerInitialized) {
              "आवश्यक ७ कॉलम हेडर्स (Row 1) तयार केले."
            } else {
              "विद्यमान हेडर्स व डेटा सुरक्षित ठेवले."
            }
            _adminState.update {
              it.copy(
                isCreatingSheet = false,
                driveErrorMessage = null,
                driveStatusMessage = "विद्यमान शीट '${linked.spreadsheetName}' (टॅब: ${linked.firstSheetTitle}) यशस्वीरित्या जोडली गेली! $headerNote"
              )
            }
            val hasPending = _adminState.value.allRegistrations.any {
              it.driveSyncStatus != DriveSyncStatus.SYNCED.code
            }
            if (hasPending) {
              syncAllPendingToGoogleDrive(
                overrideSpreadsheetId = linked.spreadsheetId,
                overrideSheetTitle = linked.firstSheetTitle
              )
            }
          },
          onFailure = { e ->
            _adminState.update {
              it.copy(
                isCreatingSheet = false,
                driveErrorMessage = "शीट सापडली, परंतु Firestore मध्ये लिंक जतन करता आली नाही: ${e.localizedMessage.orEmpty()}"
              )
            }
          }
        )
      },
      onFailure = { e ->
        _adminState.update {
          it.copy(
            isCreatingSheet = false,
            driveErrorMessage = e.localizedMessage ?: "विद्यमान Google Sheet जोडताना त्रुटी आली."
          )
        }
      }
    )
  }

  fun syncAllPendingToGoogleDrive(
    overrideSpreadsheetId: String? = null,
    overrideSheetTitle: String? = null
  ) {
    val token = _driveAccessToken.value
    if (token.isNullOrBlank()) {
      _adminState.update {
        it.copy(driveErrorMessage = "सिंक करण्यासाठी कृपया आधी 'Google Sheets परवानगी द्या'.")
      }
      return
    }
    val spreadsheetId = overrideSpreadsheetId ?: driveConfigState.value?.spreadsheetId.orEmpty()
    if (spreadsheetId.isBlank()) {
      _adminState.update {
        it.copy(driveErrorMessage = "कृपया आधी विद्यमान '$CENTRAL_SPREADSHEET_NAME' Google Sheet जोडा.")
      }
      return
    }

    val pendingRegs = _adminState.value.allRegistrations.filter {
      it.driveSyncStatus != DriveSyncStatus.SYNCED.code
    }
    if (pendingRegs.isEmpty()) {
      _adminState.update {
        it.copy(
          driveErrorMessage = null,
          driveStatusMessage = "सर्व नोंदण्या आधीच '$CENTRAL_SPREADSHEET_NAME' Google Sheet मध्ये सिंक केलेल्या आहेत."
        )
      }
      return
    }

    if (_adminState.value.isSyncingDrive) return

    _adminState.update {
      it.copy(isSyncingDrive = true, driveErrorMessage = null, driveStatusMessage = null)
    }

    viewModelScope.launch {
      var syncedGroups = 0
      var failedGroups = 0
      var totalNewRows = 0
      var skippedDupes = 0
      var lastError: String? = null
      var cachedSheetTitle: String? = overrideSheetTitle

      for (reg in pendingRegs) {
        val travsRes = repository.getTravellersForRegistration(reg.registrationId)
        val travs = travsRes.getOrElse {
          failedGroups += 1
          lastError = it.localizedMessage
          continue
        }

        val appendRes = GoogleDriveSyncService.appendRegistrationRows(
          accessToken = token,
          spreadsheetId = spreadsheetId,
          registration = reg,
          travellers = travs,
          knownSheetTitle = cachedSheetTitle
        )
        appendRes.fold(
          onSuccess = { outcome ->
            if (outcome.sheetTitle.isNotBlank()) {
              cachedSheetTitle = outcome.sheetTitle
            }
            repository.updateDriveSyncStatus(
              registrationId = reg.registrationId,
              status = DriveSyncStatus.SYNCED,
              spreadsheetId = spreadsheetId,
              syncedRowCount = outcome.appendedRows + outcome.skippedDuplicates,
              errorMessage = null
            )
            syncedGroups += 1
            totalNewRows += outcome.appendedRows
            skippedDupes += outcome.skippedDuplicates
          },
          onFailure = { err ->
            val msg = err.localizedMessage ?: "सिंक त्रुटी"
            repository.updateDriveSyncStatus(
              registrationId = reg.registrationId,
              status = DriveSyncStatus.FAILED,
              spreadsheetId = spreadsheetId,
              syncedRowCount = 0,
              errorMessage = msg
            )
            failedGroups += 1
            lastError = msg
          }
        )
      }

      _adminState.update {
        it.copy(
          isSyncingDrive = false,
          driveStatusMessage = if (syncedGroups > 0) {
            val dupeNote = if (skippedDupes > 0) " ($skippedDupes डुप्लिकेट ओळी वगळल्या)" else ""
            "$syncedGroups नोंदण्या यशस्वीरित्या सिंक झाल्या ($totalNewRows नवीन प्रवासी ओळी जोडल्या)$dupeNote."
          } else null,
          driveErrorMessage = if (failedGroups > 0) {
            "$failedGroups नोंदण्या सिंक होऊ शकल्या नाहीत. ${lastError.orEmpty()}"
          } else null
        )
      }
    }
  }

  fun exportAllRegistrationsAsCsv(onReady: (String) -> Unit) {
    val regs = _adminState.value.allRegistrations
    if (regs.isEmpty()) {
      _adminState.update { it.copy(driveErrorMessage = "निर्यात करण्यासाठी कोणतीही नोंदणी नाही.") }
      return
    }
    _adminState.update { it.copy(isExportingCsv = true, driveErrorMessage = null) }
    viewModelScope.launch {
      val collected = mutableListOf<Pair<ParikramaRegistrationRecord, List<ParikramaTravellerRecord>>>()
      for (reg in regs) {
        val travs = repository.getTravellersForRegistration(reg.registrationId).getOrDefault(emptyList())
        collected.add(reg to travs)
      }
      val csv = GoogleDriveSyncService.buildCsvExport(collected)
      _adminState.update { it.copy(isExportingCsv = false) }
      onReady(csv)
    }
  }

  fun addInstituteAdmin(uid: String, email: String, name: String) {
    viewModelScope.launch {
      val res = repository.addAdmin(uid, email, name.ifBlank { null })
      res.fold(
        onSuccess = {
          _adminState.update {
            it.copy(driveStatusMessage = "प्रशासक यशस्वीरित्या जोडला गेला.", driveErrorMessage = null)
          }
        },
        onFailure = { e ->
          _adminState.update {
            it.copy(driveErrorMessage = e.localizedMessage ?: "प्रशासक जोडताना त्रुटी आली.")
          }
        }
      )
    }
  }

  fun removeInstituteAdmin(uid: String) {
    viewModelScope.launch {
      repository.removeAdmin(uid)
    }
  }

  private companion object {
    const val TAG = "ParikramaWorkflowVM"
  }
}
