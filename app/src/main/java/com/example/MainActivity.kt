package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.FriendMapTheme
import com.example.viewmodel.FriendMapViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: FriendMapViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val userProfile by viewModel.userProfile.collectAsState()
      val toastMessage by viewModel.toastMessage.collectAsState()
      val snackbarHostState = remember { SnackbarHostState() }
      val scope = rememberCoroutineScope()

      // Observe toast messages
      LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
          scope.launch {
            snackbarHostState.showSnackbar(msg)
            viewModel.setToastMessage(null)
          }
        }
      }

      FriendMapTheme(darkTheme = userProfile.isDarkTheme) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          if (!userProfile.isOnboarded) {
            OnboardingScreen(
              onFinish = { viewModel.completeOnboarding() }
            )
          } else {
            MainAppScaffold(viewModel = viewModel, snackbarHostState = snackbarHostState)
          }
        }
      }
    }
  }
}

@Composable
fun MainAppScaffold(
  viewModel: FriendMapViewModel,
  snackbarHostState: SnackbarHostState
) {
  var currentTab by remember { mutableIntStateOf(0) } // 0: Map, 1: Friends, 2: Profile
  var currentSubScreen by remember { mutableStateOf<String?>(null) } // "radar"
  var showShareModal by remember { mutableStateOf(false) }
  var showAddModal by remember { mutableStateOf(false) }

  Scaffold(
    snackbarHost = { SnackbarHost(snackbarHostState) },
    bottomBar = {
      if (currentSubScreen == null) {
        NavigationBar(
          containerColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.testTag("bottom_navigation_bar")
        ) {
          NavigationBarItem(
            selected = currentTab == 0,
            onClick = { currentTab = 0 },
            icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
            label = { Text("Map") },
            modifier = Modifier.testTag("nav_tab_map")
          )
          NavigationBarItem(
            selected = currentTab == 1,
            onClick = { currentTab = 1 },
            icon = { Icon(Icons.Default.Group, contentDescription = "Friends") },
            label = { Text("Friends") },
            modifier = Modifier.testTag("nav_tab_friends")
          )
          NavigationBarItem(
            selected = currentTab == 2,
            onClick = { currentTab = 2 },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            modifier = Modifier.testTag("nav_tab_profile")
          )
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      if (currentSubScreen == "radar") {
        RadarScreen(
          viewModel = viewModel,
          onNavigateBack = { currentSubScreen = null }
        )
      } else {
        when (currentTab) {
          0 -> MapScreen(
            viewModel = viewModel,
            onNavigateToRadar = { currentSubScreen = "radar" },
            onOpenShareLocation = { showShareModal = true },
            onNavigateToFriends = { currentTab = 1 }
          )
          1 -> FriendsScreen(
            viewModel = viewModel,
            onOpenAddFriend = { showAddModal = true },
            onOpenRadar = { currentSubScreen = "radar" }
          )
          2 -> ProfileScreen(
            viewModel = viewModel,
            onOpenShareLocation = { showShareModal = true }
          )
        }
      }

      // Modals
      if (showShareModal) {
        ShareLocationModal(
          viewModel = viewModel,
          onDismiss = { showShareModal = false }
        )
      }

      if (showAddModal) {
        AddFriendModal(
          viewModel = viewModel,
          onDismiss = { showAddModal = false }
        )
      }
    }
  }
}
