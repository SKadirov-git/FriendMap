package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
fun RadarScreen(
  viewModel: FriendMapViewModel,
  onNavigateBack: () -> Unit
) {
  val friends by viewModel.friends.collectAsState()
  val liveFriends = friends.filter { it.status == SharingStatus.LIVE }

  var selectedRadiusIndex by remember { mutableIntStateOf(1) } // 0: 500m, 1: 1km, 2: 2km, 3: 5km
  val radiusLabels = listOf("500 m", "1 km", "2 km", "5 km")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .systemBarsPadding()
      .padding(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      IconButton(
        onClick = onNavigateBack,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .testTag("radar_back_button")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
      }
      Text(
        text = "Friend Radar",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Radar Canvas Area
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .testTag("radar_canvas_box"),
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2.2f

        // Draw concentric rings
        for (i in 1..4) {
          val r = maxRadius * (i / 4f)
          drawCircle(
            color = Color(0xFF4DA3FF).copy(alpha = 0.15f * i),
            radius = r,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
          )
        }

        // Crosshairs
        drawLine(
          color = Color(0xFF4DA3FF).copy(alpha = 0.2f),
          start = androidx.compose.ui.geometry.Offset(center.x, 0f),
          end = androidx.compose.ui.geometry.Offset(center.x, size.height),
          strokeWidth = 1f
        )
        drawLine(
          color = Color(0xFF4DA3FF).copy(alpha = 0.2f),
          start = androidx.compose.ui.geometry.Offset(0f, center.y),
          end = androidx.compose.ui.geometry.Offset(size.width, center.y),
          strokeWidth = 1f
        )
      }

      // Center User Dot
      Box(
        modifier = Modifier
          .size(16.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary)
      )

      // Plotted Friend Dots on Radar
      liveFriends.forEachIndexed { index, friend ->
        val offsetX = (index - 1.5f) * 70f
        val offsetY = if (index % 2 == 0) -50f else 60f
        Box(
          modifier = Modifier
            .offset(x = offsetX.dp, y = offsetY.dp)
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xFF35C98A))
            .clickable {
              viewModel.setSelectedFriend(friend)
              onNavigateBack()
            },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = friend.name.take(2),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Radius Filter Chips
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      radiusLabels.forEachIndexed { index, label ->
        val isSelected = selectedRadiusIndex == index
        Surface(
          onClick = { selectedRadiusIndex = index },
          shape = RoundedCornerShape(12.dp),
          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.testTag("radar_chip_$label")
        ) {
          Text(
            text = label,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "Live Friends within range (${radiusLabels[selectedRadiusIndex]})",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Grouped List by Distance
    if (liveFriends.isEmpty()) {
      Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Text("No live friends currently on radar", color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    } else {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
      ) {
        items(liveFriends, key = { it.id }) { friend ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                viewModel.setSelectedFriend(friend)
                onNavigateBack()
              }
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF35C98A).copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = friend.name.take(2), color = Color(0xFF35C98A), fontWeight = FontWeight.Bold)
                }
                Column {
                  Text(text = friend.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                  Text(text = friend.lastUpdated, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
              ) {
                Text(
                  text = friend.distance,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp
                )
              }
            }
          }
        }
      }
    }
  }
}
