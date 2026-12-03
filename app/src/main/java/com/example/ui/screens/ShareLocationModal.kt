package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SharingAudience
import com.example.model.SharingDuration
import com.example.viewmodel.FriendMapViewModel

@Composable
fun ShareLocationModal(
  viewModel: FriendMapViewModel,
  onDismiss: () -> Unit
) {
  val userProfile by viewModel.userProfile.collectAsState()
  val friends by viewModel.friends.collectAsState()

  var selectedAudience by remember { mutableStateOf(userProfile.sharingAudience) }
  var selectedDuration by remember { mutableStateOf(userProfile.sharingDuration) }
  var ghostModeState by remember { mutableStateOf(userProfile.ghostMode) }

  val scrollState = rememberScrollState()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .systemBarsPadding()
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      // Top Modal Header Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_share_button")) {
          Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
          text = "Share Location",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(
          onClick = {
            viewModel.updateSharingSettings(selectedAudience, selectedDuration)
            if (ghostModeState != userProfile.ghostMode) {
              viewModel.toggleGhostMode()
            }
            onDismiss()
          },
          modifier = Modifier.testTag("save_share_button")
        ) {
          Text("Save", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
      }

      // Ghost Mode Banner Toggle Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (ghostModeState) Color(0xFFFF626D).copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
        ),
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
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = if (ghostModeState) Color(0xFFFF626D) else MaterialTheme.colorScheme.onSurfaceVariant)
            Column {
              Text("Ghost Mode", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
              Text("Instantly hide your location from everyone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
          Switch(
            checked = ghostModeState,
            onCheckedChange = { ghostModeState = it },
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFF626D)),
            modifier = Modifier.testTag("modal_ghost_switch")
          )
        }
      }

      // Who can see you section
      Text(
        text = "Who Can See You",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val audiences = listOf(
          SharingAudience.ALL_APPROVED_FRIENDS to "All Approved Friends",
          SharingAudience.SELECTED_FRIENDS to "Selected Friends",
          SharingAudience.OFF to "Off (Nobody)"
        )

        audiences.forEach { (aud, label) ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (selectedAudience == aud) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedAudience = aud }
              .testTag("audience_option_$aud")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = label,
                fontWeight = FontWeight.SemiBold,
                color = if (selectedAudience == aud) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
              )
              RadioButton(
                selected = selectedAudience == aud,
                onClick = { selectedAudience = aud }
              )
            }
          }
        }
      }

      // If Selected Friends is active, show checklist
      if (selectedAudience == SharingAudience.SELECTED_FRIENDS) {
        Text(
          text = "Select Friends",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(8.dp)) {
            friends.forEach { friend ->
              var checked by remember { mutableStateOf(true) }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(friend.name, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                Checkbox(checked = checked, onCheckedChange = { checked = it })
              }
            }
          }
        }
      }

      // Duration Section
      Text(
        text = "Sharing Duration",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )

      val durations = listOf(
        SharingDuration.FIFTEEN_MINUTES to "15 minutes",
        SharingDuration.ONE_HOUR to "1 hour",
        SharingDuration.EIGHT_HOURS to "8 hours",
        SharingDuration.UNTIL_MANUALLY_STOPPED to "Until manually stopped"
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        durations.forEach { (dur, label) ->
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (selectedDuration == dur) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedDuration = dur }
              .testTag("duration_option_$dur")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = label,
                fontWeight = FontWeight.SemiBold,
                color = if (selectedDuration == dur) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
              )
              RadioButton(
                selected = selectedDuration == dur,
                onClick = { selectedDuration = dur }
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Location sharing is always voluntary. When paused or expired, FriendMap stops sharing immediately.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(32.dp))
    }
  }
}
