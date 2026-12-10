package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.StudentProfile
import com.example.ui.CampusViewModel
import com.example.ui.NavTab
import com.example.ui.OnboardingStep
import com.example.ui.components.CampusBottomBar
import com.example.ui.components.CampusTopBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
          contentAlignment = Alignment.TopCenter
        ) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .widthIn(max = 640.dp)
          ) {
            MainAppRoot()
          }
        }
      }
    }
  }
}

@Composable
fun MainAppRoot() {
  val context = LocalContext.current
  var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var authenticatedProfile by remember { mutableStateOf<StudentProfile?>(null) }
  var isAuthFlowCompleted by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    val authListener = FirebaseAuth.AuthStateListener { auth ->
      val user = auth.currentUser
      firebaseUser = user
      if (user == null) {
        authenticatedProfile = null
        isAuthFlowCompleted = false
      }
    }
    Firebase.auth.addAuthStateListener(authListener)
    onDispose {
      Firebase.auth.removeAuthStateListener(authListener)
    }
  }

  val activeUser = firebaseUser
  if (activeUser == null || !isAuthFlowCompleted) {
    AuthScreen(
      onAuthCompleted = { profile ->
        authenticatedProfile = profile
        isAuthFlowCompleted = true
      }
    )
  } else {
    val uid = activeUser.uid
    key(uid) {
      val scopedViewModel: CampusViewModel = viewModel(
        key = uid,
        factory = CampusViewModel.factory(
          context = context,
          initialProfile = authenticatedProfile
        )
      )
      CampusVibeApp(viewModel = scopedViewModel)
    }
  }
}

@Composable
fun CampusVibeApp(viewModel: CampusViewModel = viewModel()) {
  val currentUser by viewModel.currentUser.collectAsState()
  val currentTab by viewModel.currentTab.collectAsState()
  val onboardingStep by viewModel.onboardingStep.collectAsState()
  val selectedCampus by viewModel.selectedCampus.collectAsState()
  val showMessagesList by viewModel.showMessagesList.collectAsState()
  val showNotificationsSheet by viewModel.showNotificationsSheet.collectAsState()
  val showCampusPicker by viewModel.showCampusPicker.collectAsState()
  val showCreateModal by viewModel.showCreateModal.collectAsState()
  val notifications by viewModel.notifications.collectAsState()
  val conversations by viewModel.conversations.collectAsState()

  val unreadNotifications = notifications.count { !it.isRead }
  val unreadMessages = conversations.sumOf { it.unreadCount }

  // Handle system back navigation
  BackHandler(enabled = currentTab != NavTab.HOME && !showMessagesList) {
    viewModel.setTab(NavTab.HOME)
  }

  if (onboardingStep != OnboardingStep.COMPLETED) {
    OnboardingScreens(viewModel = viewModel)
  } else {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      topBar = {
        if (!showMessagesList) {
          CampusTopBar(
            studentName = currentUser.name,
            campusName = selectedCampus,
            unreadNotifications = unreadNotifications,
            unreadMessages = unreadMessages,
            onCampusClick = { viewModel.setShowCampusPicker(true) },
            onNotificationsClick = { viewModel.setShowNotificationsSheet(true) },
            onMessagesClick = { viewModel.setShowMessagesList(true) }
          )
        }
      },
      bottomBar = {
        if (!showMessagesList) {
          CampusBottomBar(
            currentTab = currentTab,
            onTabSelected = { viewModel.setTab(it) }
          )
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.TopCenter
      ) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
        ) {
          when (currentTab) {
            NavTab.HOME -> HomeFeedScreen(viewModel = viewModel)
            NavTab.DISCOVER -> DiscoverScreen(viewModel = viewModel)
            NavTab.EVENTS -> EventsScreen(viewModel = viewModel)
            NavTab.PROFILE -> ProfileScreen(viewModel = viewModel)
            NavTab.CREATE -> {
              CreatePostScreen(
                viewModel = viewModel,
                onPostCreated = { viewModel.setTab(NavTab.HOME) },
                onCancel = { viewModel.setTab(NavTab.HOME) }
              )
            }
          }

          // Full-screen Messages overlay
          if (showMessagesList) {
            MessagesScreen(viewModel = viewModel)
          }
        }
      }

      // Modals and sheets
      if (showNotificationsSheet) {
        NotificationsScreen(viewModel = viewModel)
      }

      if (showCampusPicker) {
        CampusSelectorDialog(viewModel = viewModel)
      }

      if (showCreateModal) {
        CreatePostModal(viewModel = viewModel)
      }
    }
  }
}
