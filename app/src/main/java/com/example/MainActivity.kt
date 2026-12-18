package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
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
import com.example.data.PratishthanFirestoreRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.components.SplashOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.ContactScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JoinUsScreen
import com.example.ui.screens.ParikramaRouteScreen
import com.example.ui.state.PratishthanViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.PratishthanTheme
import com.example.ui.theme.PratishthanThemeTokens
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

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
  )
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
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
  val auth = remember { Firebase.auth }
  val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  var showSplash by rememberSaveable { mutableStateOf(true) }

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
      key(user.uid) {
        PratishthanApp(
          currentUserId = user.uid,
          signedInName = user.displayName.orEmpty(),
          signedInEmail = user.email.orEmpty()
        )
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
  signedInEmail: String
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

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: AppTab.HOME.route

  val formState by viewModel.joinFormState.collectAsStateWithLifecycle()
  val registrationState by viewModel.registrationState.collectAsStateWithLifecycle()
  val visitedStopsState by viewModel.visitedStopsState.collectAsStateWithLifecycle()
  val selectedStop by viewModel.selectedStop.collectAsStateWithLifecycle()
  val stopActionMessage by viewModel.stopActionMessage.collectAsStateWithLifecycle()

  val visitedStopCount = (visitedStopsState as? UiState.Success)?.data?.values?.count { it.visited } ?: 0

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

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = colors.creamBackground,
    bottomBar = {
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
                  modifier = Modifier.size(22.dp)
                )
              },
              label = {
                Text(
                  text = tab.label,
                  fontSize = 10.5.sp,
                  lineHeight = 13.sp,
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
          onNavigateToContact = { navigateToTab(AppTab.CONTACT) }
        )
      }
      composable(AppTab.PARIKRAMA_ROUTE.route) {
        ParikramaRouteScreen(
          innerPadding = innerPadding,
          selectedStop = selectedStop,
          visitedStopsState = visitedStopsState,
          stopActionMessage = stopActionMessage,
          onSelectStop = viewModel::selectStop,
          onToggleStopVisited = viewModel::toggleStopVisited
        )
      }
      composable(AppTab.JOIN_US.route) {
        JoinUsScreen(
          innerPadding = innerPadding,
          formState = formState,
          registrationState = registrationState,
          onNameChanged = viewModel::onNameChanged,
          onEmailChanged = viewModel::onEmailChanged,
          onMobileChanged = viewModel::onMobileChanged,
          onSevaInterestChanged = viewModel::onSevaInterestChanged,
          onSubmit = viewModel::submitRegistration,
          onDismissSuccessModal = viewModel::dismissSuccessModal,
          onStartEdit = viewModel::startEditingRegistration,
          onCancelEdit = viewModel::cancelEditingRegistration,
          onResetRegistration = viewModel::resetRegistration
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
            signOutUser(
              credentialManager = credentialManager,
              scope = scope
            )
          },
          onNavigateToJoin = { navigateToTab(AppTab.JOIN_US) },
          onNavigateToRoute = { navigateToTab(AppTab.PARIKRAMA_ROUTE) }
        )
      }
    }
  }
}
