package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.TempleHindu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CommunityRepository
import com.example.data.DriveAuthOutcome
import com.example.data.GoogleDriveSyncService
import com.example.data.OnboardingPreferences
import com.example.data.OnboardingPurpose
import com.example.data.ParikramaAdminRepository
import com.example.data.PratishthanFirestoreRepository
import com.example.ui.ai.BhargavAiViewModel
import com.example.ui.ai.configureAppCheck
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.PurposeSelectionScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.components.SplashOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AiGuideScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoinUsScreen
import com.example.ui.screens.ParikramaRegistrationScreen
import com.example.ui.screens.ParikramaRouteScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.state.CommunityViewModel
import com.example.ui.state.ParikramaWorkflowViewModel
import com.example.ui.state.PratishthanViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.PratishthanTheme
import com.example.ui.theme.PratishthanThemeTokens
import com.google.android.gms.auth.api.identity.Identity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class AppTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
) {
  HOME(
    route = "home",
    label = "मुख्य",
    selectedIcon = Icons.Filled.Home,
    unselectedIcon = Icons.Outlined.Home,
    testTag = "nav_tab_home"
  ),
  PARIKRAMA_ROUTE(
    route = "parikrama_route",
    label = "परिक्रमा मार्ग",
    selectedIcon = Icons.Filled.Route,
    unselectedIcon = Icons.Outlined.Route,
    testTag = "nav_tab_route"
  ),
  JOIN_US(
    route = "join_us",
    label = "सहभागी व्हा",
    selectedIcon = Icons.Filled.GroupAdd,
    unselectedIcon = Icons.Outlined.GroupAdd,
    testTag = "nav_tab_join"
  ),
  ABOUT(
    route = "about",
    label = "प्रतिष्ठान",
    selectedIcon = Icons.Filled.TempleHindu,
    unselectedIcon = Icons.Outlined.TempleHindu,
    testTag = "nav_tab_about"
  ),
  CONTACT(
    route = "contact",
    label = "संपर्क",
    selectedIcon = Icons.Filled.Call,
    unselectedIcon = Icons.Outlined.Call,
    testTag = "nav_tab_contact"
  ),
  MY_PROFILE(
    route = "my_profile",
    label = "माझी प्रोफाइल",
    selectedIcon = Icons.Filled.Person,
    unselectedIcon = Icons.Outlined.Person,
    testTag = "nav_tab_profile"
  )
}

private const val ROUTE_AI_GUIDE = "ai_guide"
private const val ROUTE_PARIKRAMA_REGISTRATION = "parikrama_registration"
private const val ROUTE_ADMIN_PANEL = "admin_panel"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configure App Check with launch intent before any UI, ViewModels, or Firebase calls.
    configureAppCheck(this, intent)

    enableEdgeToEdge()
    setContent {
      PratishthanTheme {
        PratishthanRoot()
      }
    }
  }
}

@Composable
fun PratishthanRoot() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val auth = remember { Firebase.auth }
  val onboardingPrefs = remember(context) { OnboardingPreferences(context.applicationContext) }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  var showSplash by rememberSaveable { mutableStateOf(true) }
  var isSavingPurpose by remember { mutableStateOf(false) }
  var purposeSaveError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(showSplash) {
    if (showSplash) {
      delay(1400L)
      showSplash = false
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    val user = currentUser
    if (user == null) {
      AuthScreen(onAuthSuccess = {})
    } else {
      val storedProfile by remember(user.uid) {
        onboardingPrefs.observeProfile(user.uid)
      }.collectAsStateWithLifecycle(initialValue = null)

      val profile = storedProfile
      when {
        profile == null -> {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(PratishthanThemeTokens.colors.creamBackground)
          )
        }
        !profile.completed -> {
          val resolvedName = profile.fullName.ifBlank { user.displayName.orEmpty() }
          val resolvedEmail = profile.email.ifBlank { user.email.orEmpty() }

          PurposeSelectionScreen(
            userName = resolvedName,
            isSaving = isSavingPurpose,
            errorMessage = purposeSaveError,
            initialSelected = OnboardingPurpose.parseSet(profile.purposeCode),
            onContinue = { chosenPurposes ->
              isSavingPurpose = true
              purposeSaveError = null
              scope.launch {
                onboardingPrefs.completeOnboarding(
                  uid = user.uid,
                  purposes = chosenPurposes,
                  fullName = resolvedName,
                  mobileNumber = profile.mobileNumber,
                  email = resolvedEmail,
                  authMethod = "google"
                )
                val repo = PratishthanFirestoreRepository(context.applicationContext)
                repo.saveOnboardingProfile(
                  userId = user.uid,
                  fullName = resolvedName,
                  email = resolvedEmail,
                  mobileNumber = profile.mobileNumber.takeIf { it.length == 10 },
                  onboardingPurposes = chosenPurposes,
                  authMethod = "google"
                )
                isSavingPurpose = false
              }
            }
          )
        }
        else -> {
          val effectiveName = profile.fullName.ifBlank { user.displayName.orEmpty() }
          val effectiveEmail = profile.email.ifBlank { user.email.orEmpty() }
          key(user.uid) {
            PratishthanApp(
              currentUserId = user.uid,
              signedInName = effectiveName,
              signedInEmail = effectiveEmail,
              isEmailVerified = user.isEmailVerified
            )
          }
        }
      }
    }

    SplashOverlay(
      visible = showSplash,
      onDismiss = { showSplash = false }
    )
  }
}

@Composable
fun PratishthanApp(
  currentUserId: String,
  signedInName: String,
  signedInEmail: String,
  isEmailVerified: Boolean
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val viewModel: PratishthanViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        val repository = PratishthanFirestoreRepository(db = firestore)
        PratishthanViewModel(
          repository = repository,
          currentUserId = currentUserId,
          initialDisplayName = signedInName,
          initialEmail = signedInEmail
        )
      }
    }
  )

  val workflowViewModel: ParikramaWorkflowViewModel = viewModel(
    key = "workflow_$currentUserId",
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        val repository = ParikramaAdminRepository(db = firestore)
        val communityRepository = CommunityRepository(db = firestore)
        ParikramaWorkflowViewModel(
          repository = repository,
          communityRepository = communityRepository,
          currentUserId = currentUserId,
          currentUserEmail = signedInEmail,
          isEmailVerified = isEmailVerified,
          initialDisplayName = signedInName
        )
      }
    }
  )

  val communityViewModel: CommunityViewModel = viewModel(
    key = "community_$currentUserId",
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(databaseId)
        CommunityViewModel(
          repository = CommunityRepository(db = firestore),
          currentUserId = currentUserId
        )
      }
    }
  )

  val aiViewModel: BhargavAiViewModel = viewModel(
    key = "ai_$currentUserId",
    factory = viewModelFactory {
      initializer { BhargavAiViewModel() }
    }
  )

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.HOME.route

  val visitedStopsState by viewModel.visitedStopsState.collectAsStateWithLifecycle()
  val selectedStop by viewModel.selectedStop.collectAsStateWithLifecycle()
  val stopActionMessage by viewModel.stopActionMessage.collectAsStateWithLifecycle()
  val aiMessages by aiViewModel.messages.collectAsStateWithLifecycle()
  val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()

  val driveConfig by workflowViewModel.driveConfigState.collectAsStateWithLifecycle()
  val myParikramaRegs by workflowViewModel.myParikramaRegistrations.collectAsStateWithLifecycle()
  val mySevakRegs by workflowViewModel.mySevakRegistrations.collectAsStateWithLifecycle()
  val parikramaForm by workflowViewModel.parikramaForm.collectAsStateWithLifecycle()
  val sevakForm by workflowViewModel.sevakForm.collectAsStateWithLifecycle()
  val adminState by workflowViewModel.adminState.collectAsStateWithLifecycle()
  val driveAccessToken by workflowViewModel.driveAccessToken.collectAsStateWithLifecycle()

  val myCommunityProfile by communityViewModel.myProfile.collectAsStateWithLifecycle()
  val allCommunityProfiles by communityViewModel.allProfiles.collectAsStateWithLifecycle()
  val myCommunityPosts by communityViewModel.myPosts.collectAsStateWithLifecycle()
  val isLoadingMyProfile by communityViewModel.isLoadingMyProfile.collectAsStateWithLifecycle()
  val isLoadingProfiles by communityViewModel.isLoadingProfiles.collectAsStateWithLifecycle()
  val isLoadingPosts by communityViewModel.isLoadingPosts.collectAsStateWithLifecycle()
  val isUpdatingPhoto by communityViewModel.isUpdatingPhoto.collectAsStateWithLifecycle()
  val memberSearchQuery by communityViewModel.memberSearchQuery.collectAsStateWithLifecycle()
  val communityStatusMessage by communityViewModel.statusMessage.collectAsStateWithLifecycle()
  val communityErrorMessage by communityViewModel.errorMessage.collectAsStateWithLifecycle()
  val postComposerState by communityViewModel.postComposer.collectAsStateWithLifecycle()
  val deletingPostIds by communityViewModel.deletingPostIds.collectAsStateWithLifecycle()

  val visitedStopCount = (visitedStopsState as? UiState.Success)?.data?.values?.count { it.visited } ?: 0

  // Silently restore already-granted Google Sheets authorization for admins and auto-sync pending rows
  LaunchedEffect(adminState.isAdmin, driveConfig?.spreadsheetId) {
    if (adminState.isAdmin && !driveConfig?.spreadsheetId.isNullOrBlank() && driveAccessToken.isNullOrBlank()) {
      val silentToken = GoogleDriveSyncService.requestSilentDriveAuthorization(context)
      if (!silentToken.isNullOrBlank()) {
        workflowViewModel.setDriveAccessToken(silentToken, autoSyncIfAdmin = true)
      }
    }
  }

  val driveAuthLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartIntentSenderForResult()
  ) { activityResult ->
    val data = activityResult.data
    if (activityResult.resultCode == Activity.RESULT_OK && data != null) {
      runCatching {
        Identity.getAuthorizationClient(context).getAuthorizationResultFromIntent(data)
      }.onSuccess { authResult ->
        val token = authResult.accessToken
        if (!token.isNullOrBlank()) {
          workflowViewModel.setDriveAccessToken(token)
        } else {
          workflowViewModel.setDriveError("Google Drive टोकन प्राप्त झाले नाही.")
        }
      }.onFailure { err ->
        workflowViewModel.setDriveError("Google Drive परवानगी त्रुटी: ${err.localizedMessage.orEmpty()}")
      }
    } else {
      workflowViewModel.setDriveError("Google Drive परवानगी रद्द केली गेली.")
    }
  }

  fun connectDrive() {
    scope.launch {
      when (val outcome = GoogleDriveSyncService.requestDriveAuthorization(context)) {
        is DriveAuthOutcome.Authorized -> {
          workflowViewModel.setDriveAccessToken(outcome.accessToken)
        }
        is DriveAuthOutcome.NeedsResolution -> {
          runCatching {
            val senderRequest = IntentSenderRequest.Builder(outcome.pendingIntent.intentSender).build()
            driveAuthLauncher.launch(senderRequest)
          }.onFailure { err ->
            workflowViewModel.setDriveError("परवानगी संवाद उघडताना त्रुटी: ${err.localizedMessage.orEmpty()}")
          }
        }
        is DriveAuthOutcome.Failure -> {
          workflowViewModel.setDriveError(outcome.message)
        }
      }
    }
  }

  fun openAiGuide(initialPrompt: String? = null) {
    if (!initialPrompt.isNullOrBlank()) {
      aiViewModel.sendMessage(initialPrompt)
    }
    if (currentRoute != ROUTE_AI_GUIDE) {
      navController.navigate(ROUTE_AI_GUIDE) {
        launchSingleTop = true
      }
    }
  }

  fun navigateToTab(tab: AppTab) {
    if (currentRoute == tab.route) return
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) {
        saveState = true
      }
      launchSingleTop = true
      restoreState = true
    }
  }

  val colors = PratishthanThemeTokens.colors
  val hideBottomBar = currentRoute == ROUTE_AI_GUIDE ||
    currentRoute == ROUTE_PARIKRAMA_REGISTRATION ||
    currentRoute == ROUTE_ADMIN_PANEL

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = colors.creamBackground,
    bottomBar = {
      if (!hideBottomBar) {
        Column {
          HorizontalDivider(thickness = 1.dp, color = colors.goldenBorder.copy(alpha = 0.7f))
          NavigationBar(
          containerColor = colors.whiteCard,
          tonalElevation = 0.dp,
          windowInsets = WindowInsets.navigationBars
        ) {
          AppTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
              selected = selected,
              onClick = { navigateToTab(tab) },
              modifier = Modifier.testTag(tab.testTag),
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                  modifier = Modifier.size(20.dp)
                )
              },
              label = {
                Text(
                  text = tab.label,
                  fontSize = 9.5.sp,
                  lineHeight = 11.5.sp,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center
                )
              },
              alwaysShowLabel = true,
              colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = colors.saffronTint,
                unselectedIconColor = colors.mutedBrown,
                unselectedTextColor = colors.mutedBrown
              )
            )
          }
        }
      }
    }
  }
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = AppTab.HOME.route,
      enterTransition = { fadeIn(animationSpec = tween(220)) },
      exitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
      composable(AppTab.HOME.route) {
        HomeScreen(
          innerPadding = innerPadding,
          visitedStopCount = visitedStopCount,
          onNavigateToRoute = { navigateToTab(AppTab.PARIKRAMA_ROUTE) },
          onNavigateToAbout = { navigateToTab(AppTab.ABOUT) },
          onNavigateToJoin = { navigateToTab(AppTab.JOIN_US) },
          onNavigateToContact = { navigateToTab(AppTab.CONTACT) },
          onNavigateToAiGuide = { openAiGuide() }
        )
      }
      composable(AppTab.PARIKRAMA_ROUTE.route) {
        ParikramaRouteScreen(
          innerPadding = innerPadding,
          selectedStop = selectedStop,
          visitedStopsState = visitedStopsState,
          stopActionMessage = stopActionMessage,
          onSelectStop = viewModel::selectStop,
          onToggleStopVisited = viewModel::toggleStopVisited,
          onOpenAiGuide = { openAiGuide() },
          onAskAboutStop = { stop ->
            viewModel.selectStop(null)
            openAiGuide("${stop.name} या परिक्रमेतील टप्प्याचे धार्मिक व ऐतिहासिक महत्त्व सांगा.")
          },
          onOpenParikramaRegistration = {
            navController.navigate(ROUTE_PARIKRAMA_REGISTRATION) {
              launchSingleTop = true
            }
          }
        )
      }
      composable(AppTab.JOIN_US.route) {
        JoinUsScreen(
          innerPadding = innerPadding,
          sevakFormState = sevakForm,
          mySevakRegistrations = mySevakRegs,
          myProfile = myCommunityProfile,
          isUpdatingPhoto = isUpdatingPhoto,
          photoErrorMessage = communityErrorMessage,
          onNameChanged = workflowViewModel::onSevakNameChanged,
          onMobileChanged = workflowViewModel::onSevakMobileChanged,
          onEmailChanged = workflowViewModel::onSevakEmailChanged,
          onAddressChanged = workflowViewModel::onSevakAddressChanged,
          onDistrictChanged = workflowViewModel::onSevakDistrictChanged,
          onCityChanged = workflowViewModel::onSevakCityChanged,
          onToggleContributionArea = workflowViewModel::toggleSevakArea,
          onOtherNoteChanged = workflowViewModel::onSevakOtherNoteChanged,
          onSubmit = workflowViewModel::submitParshuramSevak,
          onUploadProfilePhoto = { uri, onDone ->
            communityViewModel.updateProfilePhotoFromUri(context, uri) { ok ->
              if (ok) onDone()
            }
          },
          onDismissSuccessAndOpenProfile = {
            workflowViewModel.dismissSevakSuccess()
            communityViewModel.clearMessages()
            navigateToTab(AppTab.MY_PROFILE)
          }
        )
      }
      composable(AppTab.ABOUT.route) {
        AboutScreen(innerPadding = innerPadding)
      }
      composable(AppTab.CONTACT.route) {
        ContactScreen(
          innerPadding = innerPadding,
          signedInEmail = signedInEmail,
          signedInName = signedInName,
          onSignOut = {
            workflowViewModel.setDriveAccessToken(null)
            signOutUser(
              credentialManager = credentialManager,
              scope = scope
            )
          },
          onNavigateToJoin = { navigateToTab(AppTab.JOIN_US) },
          onNavigateToRoute = { navigateToTab(AppTab.PARIKRAMA_ROUTE) },
          isAdmin = adminState.isAdmin,
          onOpenAdminPanel = {
            navController.navigate(ROUTE_ADMIN_PANEL) {
              launchSingleTop = true
            }
          }
        )
      }
      composable(AppTab.MY_PROFILE.route) {
        ProfileScreen(
          innerPadding = innerPadding,
          currentUserId = currentUserId,
          myProfile = myCommunityProfile,
          mySevakRegistrations = mySevakRegs,
          allProfiles = allCommunityProfiles,
          myPosts = myCommunityPosts,
          isLoadingMyProfile = isLoadingMyProfile,
          isLoadingProfiles = isLoadingProfiles,
          isLoadingPosts = isLoadingPosts,
          isUpdatingPhoto = isUpdatingPhoto,
          memberSearchQuery = memberSearchQuery,
          statusMessage = communityStatusMessage,
          errorMessage = communityErrorMessage,
          postComposer = postComposerState,
          deletingPostIds = deletingPostIds,
          onMemberSearchChanged = communityViewModel::onMemberSearchChanged,
          onClearMessages = communityViewModel::clearMessages,
          onUpdateProfilePhoto = { uri ->
            communityViewModel.updateProfilePhotoFromUri(context, uri)
          },
          onRemoveProfilePhoto = communityViewModel::removeProfilePhoto,
          onCreateOrEditProfileClick = {
            workflowViewModel.prefillSevakFormFromExisting(
              profile = myCommunityProfile,
              latestSevak = mySevakRegs.firstOrNull()
            )
            navigateToTab(AppTab.JOIN_US)
          },
          onActivateFromExistingSevak = { record ->
            workflowViewModel.activateProfileFromExistingSevak(record) { ok, err ->
              if (!ok && !err.isNullOrBlank()) {
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
              }
            }
          },
          onPostCaptionChanged = communityViewModel::onPostCaptionChanged,
          onPostPhotoSelected = { uri ->
            communityViewModel.onPostPhotoSelected(context, uri)
          },
          onClearPostPhoto = communityViewModel::clearPostPhoto,
          onResetPostComposer = communityViewModel::resetPostComposer,
          onSubmitPost = communityViewModel::submitPost,
          onDeletePost = communityViewModel::deletePost
        )
      }
      composable(ROUTE_PARIKRAMA_REGISTRATION) {
        ParikramaRegistrationScreen(
          formState = parikramaForm,
          myPreviousRegistrations = myParikramaRegs,
          onTravellerCountChanged = workflowViewModel::setTravellerCount,
          onUpdateTraveller = workflowViewModel::updateTraveller,
          onSubmit = workflowViewModel::submitParikramaRegistration,
          onStartNewRegistration = workflowViewModel::startNewParikramaRegistration,
          onBack = { navController.popBackStack() }
        )
      }
      composable(ROUTE_ADMIN_PANEL) {
        AdminPanelScreen(
          adminState = adminState,
          driveConfig = driveConfig,
          isDriveConnected = !driveAccessToken.isNullOrBlank(),
          currentUserId = currentUserId,
          onSearchChanged = workflowViewModel::onAdminSearchChanged,
          onSelectRegistration = workflowViewModel::selectRegistrationForInspection,
          onConnectDriveClicked = ::connectDrive,
          onFindExistingSheetClicked = workflowViewModel::findAndConnectExistingSpreadsheet,
          onConnectExistingSheetByUrlClicked = workflowViewModel::connectExistingSpreadsheetByLinkOrId,
          onSyncPendingClicked = { workflowViewModel.syncAllPendingToGoogleDrive() },
          onExportCsvClicked = {
            workflowViewModel.exportAllRegistrationsAsCsv { csvContent ->
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "BHARGAV_DARSHAN_2027_REGISTRATIONS.csv")
                putExtra(Intent.EXTRA_TEXT, csvContent)
              }
              runCatching {
                context.startActivity(
                  Intent.createChooser(shareIntent, "नोंदणी CSV निर्यात करा")
                )
              }.onFailure {
                Toast.makeText(
                  context,
                  "CSV शेअर करण्यासाठी कोणतेही अ‍ॅप उपलब्ध नाही.",
                  Toast.LENGTH_SHORT
                ).show()
              }
            }
          },
          onAddAdmin = workflowViewModel::addInstituteAdmin,
          onRemoveAdmin = workflowViewModel::removeInstituteAdmin,
          onBack = { navController.popBackStack() }
        )
      }
      composable(ROUTE_AI_GUIDE) {
        AiGuideScreen(
          messages = aiMessages,
          uiState = aiUiState,
          starterPrompts = aiViewModel.starterPrompts,
          onSendMessage = aiViewModel::sendMessage,
          onRetry = aiViewModel::retryLastMessage,
          onClearConversation = aiViewModel::clearConversation,
          onBack = { navController.popBackStack() }
        )
      }
    }
  }
}
