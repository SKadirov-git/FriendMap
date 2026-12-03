package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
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
import com.example.model.SharingStatus
import com.example.viewmodel.FriendMapViewModel

@Composable
fun MapScreen(
  viewModel: FriendMapViewModel,
  onNavigateToRadar: () -> Unit,
  onOpenShareLocation: () -> Unit,
  onNavigateToFriends: () -> Unit
) {
  val userProfile by viewModel.userProfile.collectAsState()
  val friends by viewModel.friends.collectAsState()
  val selectedFriend by viewModel.selectedFriend.collectAsState()

  var zoomLevel by remember { mutableStateOf(1f) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Interactive Map Simulation Canvas
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .testTag("map_canvas")
    ) {
      val canvasWidth = size.width
      val canvasHeight = size.height

      // Draw map grid lines
      val step = 120f * zoomLevel
      var x = 0f
      while (x < canvasWidth) {
        drawLine(
          color = Color.White.copy(alpha = 0.04f),
          start = androidx.compose.ui.geometry.Offset(x, 0f),
          end = androidx.compose.ui.geometry.Offset(x, canvasHeight),
          strokeWidth = 1f
        )
        x += step
      }
      var y = 0f
      while (y < canvasHeight) {
        drawLine(
          color = Color.White.copy(alpha = 0.04f),
          start = androidx.compose.ui.geometry.Offset(0f, y),
          end = androidx.compose.ui.geometry.Offset(canvasWidth, y),
          strokeWidth = 1f
        )
        y += step
      }
    }

    // Current User Center GPS Pulse Dot
    Box(
      modifier = Modifier
        .align(Alignment.Center)
        .size(32.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
      contentAlignment = Alignment.Center
    ) {
      Box(
        modifier = Modifier
          .size(16.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
      )
    }

    // Friend Markers Placed Around using BoxWithConstraints or fixed arrangement
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize()
    ) {
      val w = maxWidth
      val h = maxHeight
      val markerOffsets = listOf(
        Pair(-120f, -150f),
        Pair(140f, -80f),
        Pair(-90f, 180f),
        Pair(110f, 130f)
      )

      friends.forEachIndexed { index, friend ->
        if (index < markerOffsets.size) {
          val offset = markerOffsets[index]
          val statusColor = when (friend.status) {
            SharingStatus.LIVE -> Color(0xFF35C98A)
            SharingStatus.LAST_KNOWN -> Color(0xFFFFB547)
            SharingStatus.PAUSED -> Color(0xFF95A3B5)
            SharingStatus.UNAVAILABLE -> Color(0xFFFF626D)
          }

          Box(
            modifier = Modifier
              .align(Alignment.Center)
              .offset(x = offset.first.dp, y = offset.second.dp)
              .size(48.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceVariant)
              .clickable { viewModel.setSelectedFriend(friend) }
              .testTag("friend_marker_${friend.id}"),
            contentAlignment = Alignment.Center
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = friend.name.take(2),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
            }
          }
        }
      }
    }

    // Top Floating Bar: Status Pill, Ghost Mode quick toggle, Radar Button
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .systemBarsPadding()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Sharing Status Pill
        Surface(
          onClick = onOpenShareLocation,
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
          modifier = Modifier.testTag("sharing_status_pill")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (userProfile.ghostMode) Color(0xFFFF626D) else Color(0xFF35C98A))
            )
            Text(
              text = if (userProfile.ghostMode) "Ghost Mode" else "Live · 3 friends · ${userProfile.expiryTimeString}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Medium
            )
          }
        }

        // Radar Button
        FloatingActionButton(
          onClick = onNavigateToRadar,
          modifier = Modifier
            .size(48.dp)
            .testTag("radar_button"),
          shape = CircleShape,
          containerColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
          Icon(
            imageVector = Icons.Default.Radar,
            contentDescription = "Friend Radar",
            tint = MaterialTheme.colorScheme.primary
          )
        }
      }

      // Quick Ghost Mode Toggle Pill
      Surface(
        onClick = { viewModel.toggleGhostMode() },
        shape = RoundedCornerShape(20.dp),
        color = if (userProfile.ghostMode) Color(0xFFFF626D).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.testTag("ghost_mode_toggle_pill")
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.VisibilityOff,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (userProfile.ghostMode) Color(0xFFFF626D) else MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = if (userProfile.ghostMode) "Ghost Mode Active (Tap to Resume)" else "Tap to Enable Ghost Mode",
            style = MaterialTheme.typography.bodySmall,
            color = if (userProfile.ghostMode) Color(0xFFFF626D) else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    // Bottom-Right Map Controls
    Column(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 16.dp, bottom = 100.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.End
    ) {
      FloatingActionButton(
        onClick = { zoomLevel = (zoomLevel + 0.2f).coerceAtMost(2f) },
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
      ) {
        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = MaterialTheme.colorScheme.onSurface)
      }
      FloatingActionButton(
        onClick = { zoomLevel = (zoomLevel - 0.2f).coerceAtLeast(0.6f) },
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.surfaceVariant
      ) {
        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = MaterialTheme.colorScheme.onSurface)
      }
      FloatingActionButton(
        onClick = { viewModel.setToastMessage("Centered on current location.") },
        modifier = Modifier
          .size(48.dp)
          .testTag("recenter_button"),
        shape = CircleShape,
        containerColor = MaterialTheme.colorScheme.primary
      ) {
        Icon(Icons.Default.MyLocation, contentDescription = "Re-center GPS", tint = MaterialTheme.colorScheme.onPrimary)
      }
    }

    // Bottom Friend Detail Card (When a marker is tapped)
    AnimatedVisibility(
      visible = selectedFriend != null,
      enter = slideInVertically(initialOffsetY = { it }),
      exit = slideOutVertically(targetOffsetY = { it }),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 80.dp, start = 16.dp, end = 16.dp)
    ) {
      selectedFriend?.let { friend ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("friend_detail_card")
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = friend.name.take(2),
                    color = MaterialTheme.colorScheme.primary,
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
                    text = "@${friend.username} · ${friend.distance} away",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              TextButton(
                onClick = { viewModel.setSelectedFriend(null) }
              ) {
                Text("Close", color = MaterialTheme.colorScheme.primary)
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = friend.lastUpdated,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Button(
                onClick = {
                  viewModel.setSelectedFriend(null)
                  onNavigateToFriends()
                },
                modifier = Modifier.testTag("view_in_friends_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
              ) {
                Text("View in Friends", color = MaterialTheme.colorScheme.onPrimary, fontSize = 13.sp)
              }
            }
          }
        }
      }
    }
  }
}
