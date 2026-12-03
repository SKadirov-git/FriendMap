package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Friend
import com.example.model.FriendRequest
import com.example.model.RequestType
import com.example.model.SharingStatus
import com.example.viewmodel.FriendMapViewModel

@Composable
fun FriendsScreen(
  viewModel: FriendMapViewModel,
  onOpenAddFriend: () -> Unit,
  onOpenRadar: () -> Unit
) {
  val friends by viewModel.friends.collectAsState()
  val requests by viewModel.requests.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Nearby, 2: Requests
  var friendToRemove by remember { mutableStateOf<Friend?>(null) }

  val incomingRequestsCount = requests.count { it.type == RequestType.INCOMING }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .systemBarsPadding()
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Friends",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )

      Button(
        onClick = onOpenAddFriend,
        modifier = Modifier.testTag("add_friend_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
      ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Friend")
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Segmented Control Tab Row
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = MaterialTheme.colorScheme.surfaceVariant,
      contentColor = MaterialTheme.colorScheme.primary,
      indicator = {},
      divider = {},
      modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .testTag("friends_tab_row")
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("All (${friends.size})", fontWeight = FontWeight.SemiBold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Nearby", fontWeight = FontWeight.SemiBold) }
      )
      Tab(
        selected = selectedTab == 2,
        onClick = { selectedTab = 2 },
        text = {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Requests", fontWeight = FontWeight.SemiBold)
            if (incomingRequestsCount > 0) {
              Badge(containerColor = MaterialTheme.colorScheme.primary) {
                Text("$incomingRequestsCount", color = MaterialTheme.colorScheme.onPrimary)
              }
            }
          }
        }
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Content List based on Tab
    when (selectedTab) {
      0 -> {
        // All Friends
        if (friends.isEmpty()) {
          EmptyFriendsState(onOpenAddFriend)
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(friends, key = { it.id }) { friend ->
              FriendRowItem(
                friend = friend,
                onToggleSharing = { viewModel.toggleFriendSharing(friend.id) },
                onRemove = { friendToRemove = friend }
              )
            }
          }
        }
      }
      1 -> {
        // Nearby
        val liveFriends = friends.filter { it.status == SharingStatus.LIVE }
        if (liveFriends.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("No friends sharing live location nearby", color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(modifier = Modifier.height(8.dp))
              TextButton(onClick = onOpenRadar) {
                Text("Open Friend Radar")
              }
            }
          }
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(liveFriends, key = { it.id }) { friend ->
              FriendRowItem(
                friend = friend,
                onToggleSharing = { viewModel.toggleFriendSharing(friend.id) },
                onRemove = { friendToRemove = friend }
              )
            }
          }
        }
      }
      2 -> {
        // Requests
        if (requests.isEmpty()) {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No pending friend requests", color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(requests, key = { it.id }) { req ->
              RequestRowItem(
                request = req,
                onAccept = { viewModel.acceptRequest(req.id) },
                onDecline = { viewModel.declineRequest(req.id) }
              )
            }
          }
        }
      }
    }
  }

  // Remove Friend Confirmation Dialog
  if (friendToRemove != null) {
    AlertDialog(
      onDismissRequest = { friendToRemove = null },
      title = { Text("Remove Friend") },
      text = { Text("Are you sure you want to remove ${friendToRemove?.name} from your friends? They will no longer be able to see your location.") },
      confirmButton = {
        TextButton(
          onClick = {
            friendToRemove?.let { viewModel.removeFriend(it.id) }
            friendToRemove = null
          }
        ) {
          Text("Remove", color = Color(0xFFFF626D))
        }
      },
      dismissButton = {
        TextButton(onClick = { friendToRemove = null }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
fun FriendRowItem(
  friend: Friend,
  onToggleSharing: () -> Unit,
  onRemove: () -> Unit
) {
  val statusColor = when (friend.status) {
    SharingStatus.LIVE -> Color(0xFF35C98A)
    SharingStatus.LAST_KNOWN -> Color(0xFFFFB547)
    SharingStatus.PAUSED -> Color(0xFF95A3B5)
    SharingStatus.UNAVAILABLE -> Color(0xFFFF626D)
  }

  val statusText = when (friend.status) {
    SharingStatus.LIVE -> "Live · ${friend.distance}"
    SharingStatus.LAST_KNOWN -> "Last known · ${friend.distance}"
    SharingStatus.PAUSED -> "Paused"
    SharingStatus.UNAVAILABLE -> "Unavailable"
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(statusColor.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = friend.name.take(2),
            color = statusColor,
            fontWeight = FontWeight.Bold
          )
        }

        Column {
          Text(
            text = friend.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "@${friend.username} · $statusText",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Switch(
          checked = friend.isSharingWithYou,
          onCheckedChange = { onToggleSharing() },
          colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
        )

        IconButton(onClick = onRemove) {
          Icon(Icons.Default.Delete, contentDescription = "Remove Friend", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
fun RequestRowItem(
  request: FriendRequest,
  onAccept: () -> Unit,
  onDecline: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = request.name.take(2),
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          )
        }

        Column {
          Text(
            text = request.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (request.type == RequestType.INCOMING) "Incoming request · ${request.timestamp}" else "Outgoing pending",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (request.type == RequestType.INCOMING) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          IconButton(
            onClick = onAccept,
            modifier = Modifier
              .size(36.dp)
              .background(Color(0xFF35C98A), CircleShape)
          ) {
            Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color.White)
          }
          IconButton(
            onClick = onDecline,
            modifier = Modifier
              .size(36.dp)
              .background(Color(0xFFFF626D), CircleShape)
          ) {
            Icon(Icons.Default.Close, contentDescription = "Decline", tint = Color.White)
          }
        }
      } else {
        TextButton(onClick = onDecline) {
          Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
fun EmptyFriendsState(onOpenAddFriend: () -> Unit) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.padding(32.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Person,
        contentDescription = null,
        modifier = Modifier.size(64.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
      )
      Text(
        text = "No Friends Added Yet",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = "Connect with friends using their FriendMap ID or username to share locations.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
      )
      Spacer(modifier = Modifier.height(8.dp))
      Button(onClick = onOpenAddFriend) {
        Text("Add Your First Friend")
      }
    }
  }
}
