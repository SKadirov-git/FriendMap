package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.Friend
import com.example.model.FriendRequest
import com.example.model.RequestType
import com.example.model.SharingAudience
import com.example.model.SharingDuration
import com.example.model.SharingStatus
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FriendMapViewModel : ViewModel() {

  private val _userProfile = MutableStateFlow(UserProfile())
  val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

  private val _friends = MutableStateFlow(
    listOf(
      Friend(
        id = "1",
        name = "Amina K.",
        username = "amina_k",
        avatarColorHex = "#35C98A",
        status = SharingStatus.LIVE,
        distance = "650 m",
        lastUpdated = "Updated 1 min ago",
        latitude = 0.3f,
        longitude = 0.2f,
        isSharingWithYou = true
      ),
      Friend(
        id = "2",
        name = "Farid M.",
        username = "farid_m",
        avatarColorHex = "#FFB547",
        status = SharingStatus.LAST_KNOWN,
        distance = "2.1 km",
        lastUpdated = "14m ago",
        latitude = -0.4f,
        longitude = 0.3f,
        isSharingWithYou = true
      ),
      Friend(
        id = "3",
        name = "Daler R.",
        username = "daler_r",
        avatarColorHex = "#95A3B5",
        status = SharingStatus.PAUSED,
        distance = "4.5 km",
        lastUpdated = "Paused",
        latitude = -0.2f,
        longitude = -0.5f,
        isSharingWithYou = false
      ),
      Friend(
        id = "4",
        name = "Zarina S.",
        username = "zarina_s",
        avatarColorHex = "#35C98A",
        status = SharingStatus.LIVE,
        distance = "1.2 km",
        lastUpdated = "Updated just now",
        latitude = 0.5f,
        longitude = -0.3f,
        isSharingWithYou = true
      )
    )
  )
  val friends: StateFlow<List<Friend>> = _friends.asStateFlow()

  private val _requests = MutableStateFlow(
    listOf(
      FriendRequest(
        id = "r1",
        name = "Shahrom B.",
        username = "shahrom",
        type = RequestType.INCOMING,
        avatarColorHex = "#4DA3FF",
        timestamp = "2 hours ago"
      ),
      FriendRequest(
        id = "r2",
        name = "Nigina T.",
        username = "nigina",
        type = RequestType.OUTGOING,
        avatarColorHex = "#8B7CFF",
        timestamp = "Yesterday"
      )
    )
  )
  val requests: StateFlow<List<FriendRequest>> = _requests.asStateFlow()

  private val _selectedFriend = MutableStateFlow<Friend?>(null)
  val selectedFriend: StateFlow<Friend?> = _selectedFriend.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  fun setToastMessage(message: String?) {
    _toastMessage.value = message
  }

  fun setSelectedFriend(friend: Friend?) {
    _selectedFriend.value = friend
  }

  fun toggleGhostMode() {
    _userProfile.update { current ->
      val newGhost = !current.ghostMode
      setToastMessage(if (newGhost) "Ghost Mode enabled. You are hidden." else "Ghost Mode disabled. Live sharing active.")
      current.copy(ghostMode = newGhost)
    }
  }

  fun updateSharingSettings(audience: SharingAudience, duration: SharingDuration) {
    _userProfile.update { current ->
      current.copy(
        sharingAudience = audience,
        sharingDuration = duration,
        expiryTimeString = when (duration) {
          SharingDuration.FIFTEEN_MINUTES -> "15m left"
          SharingDuration.ONE_HOUR -> "1h left"
          SharingDuration.EIGHT_HOURS -> "8h left"
          SharingDuration.UNTIL_MANUALLY_STOPPED -> "Until stopped"
        }
      )
    }
    setToastMessage("Location sharing updated successfully.")
  }

  fun toggleTheme() {
    _userProfile.update { current ->
      val newDark = !current.isDarkTheme
      current.copy(isDarkTheme = newDark)
    }
  }

  fun completeOnboarding() {
    _userProfile.update { it.copy(isOnboarded = true) }
  }

  fun replayOnboarding() {
    _userProfile.update { it.copy(isOnboarded = false) }
  }

  fun updateProfile(name: String, username: String, bio: String) {
    _userProfile.update { it.copy(name = name, username = username, bio = bio) }
    setToastMessage("Profile updated successfully.")
  }

  fun acceptRequest(requestId: String) {
    val req = _requests.value.find { it.id == requestId }
    if (req != null) {
      _requests.update { list -> list.filter { it.id != requestId } }
      val newFriend = Friend(
        id = "f_${System.currentTimeMillis()}",
        name = req.name,
        username = req.username,
        avatarColorHex = req.avatarColorHex,
        status = SharingStatus.LIVE,
        distance = "800 m",
        lastUpdated = "Just now",
        latitude = 0.1f,
        longitude = 0.1f,
        isSharingWithYou = true
      )
      _friends.update { it + newFriend }
      setToastMessage("Accepted friend request from ${req.name}")
    }
  }

  fun declineRequest(requestId: String) {
    _requests.update { list -> list.filter { it.id != requestId } }
    setToastMessage("Friend request declined.")
  }

  fun sendFriendRequest(query: String): Boolean {
    if (query.isBlank()) return false
    val newReq = FriendRequest(
      id = "req_${System.currentTimeMillis()}",
      name = query.trim().removePrefix("@"),
      username = query.trim().removePrefix("@"),
      type = RequestType.OUTGOING,
      avatarColorHex = "#4DA3FF",
      timestamp = "Just now"
    )
    _requests.update { it + newReq }
    setToastMessage("Friend request sent to ${query.trim()}")
    return true
  }

  fun removeFriend(friendId: String) {
    val f = _friends.value.find { it.id == friendId }
    _friends.update { list -> list.filter { it.id != friendId } }
    if (_selectedFriend.value?.id == friendId) {
      _selectedFriend.value = null
    }
    if (f != null) {
      setToastMessage("Removed ${f.name} from friends.")
    }
  }

  fun toggleFriendSharing(friendId: String) {
    _friends.update { list ->
      list.map { f ->
        if (f.id == friendId) {
          f.copy(isSharingWithYou = !f.isSharingWithYou)
        } else {
          f
        }
      }
    }
  }
}
