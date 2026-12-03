package com.example.model

enum class SharingStatus {
  LIVE,
  LAST_KNOWN,
  PAUSED,
  UNAVAILABLE
}

enum class SharingAudience {
  ALL_APPROVED_FRIENDS,
  SELECTED_FRIENDS,
  OFF
}

enum class SharingDuration {
  FIFTEEN_MINUTES,
  ONE_HOUR,
  EIGHT_HOURS,
  UNTIL_MANUALLY_STOPPED
}

data class Friend(
  val id: String,
  val name: String,
  val username: String,
  val avatarColorHex: String,
  val status: SharingStatus,
  val distance: String,
  val lastUpdated: String,
  val latitude: Float,
  val longitude: Float,
  val isSharingWithYou: Boolean = true,
  val isFavorite: Boolean = false
)

data class FriendRequest(
  val id: String,
  val name: String,
  val username: String,
  val type: RequestType,
  val avatarColorHex: String,
  val timestamp: String
)

enum class RequestType {
  INCOMING,
  OUTGOING
}

data class UserProfile(
  val name: String = "Subhon Qodirov",
  val username: String = "subhon",
  val friendMapId: String = "FM-482931",
  val bio: String = "Building FriendMap with S&S Games 🚀",
  val ghostMode: Boolean = false,
  val sharingAudience: SharingAudience = SharingAudience.ALL_APPROVED_FRIENDS,
  val sharingDuration: SharingDuration = SharingDuration.UNTIL_MANUALLY_STOPPED,
  val expiryTimeString: String = "42m left",
  val isDarkTheme: Boolean = true,
  val isOnboarded: Boolean = false
)
