package com.example.model

enum class GameCategory {
    ALL, ACTION, CASUAL, BOARD, BRAIN
}

data class UserProfile(
    val id: String = "player_desi_01",
    val name: String = "Desi Champion",
    val avatarId: Int = 0,
    val level: Int = 12,
    val xp: Int = 3450,
    val xpToNextLevel: Int = 5000,
    val coins: Long = 12500,
    val diamonds: Int = 120,
    val winStreak: Int = 4,
    val totalMatches: Int = 142,
    val totalWins: Int = 98,
    val bio: String = "Playing for fun & glory! 🎮🔥",
    val isLoggedIn: Boolean = true,
    val authProvider: String = "GOOGLE", // "GOOGLE", "FACEBOOK", "PHONE", "GUEST"
    val email: String = "gamer.desi@gmail.com",
    val isGoogleLinked: Boolean = true,
    val isFacebookLinked: Boolean = false,
    val isPhoneLinked: Boolean = true,
    val phoneNumber: String = "+880 1712-345678",
    val unlockedAvatars: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
    val unlockedFrames: List<Int> = listOf(0, 1),
    val badges: List<String> = listOf("Sheep Champion", "Blade Master", "Ludo King", "Party Host")
)

data class GameItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GameCategory,
    val emoji: String,
    val activePlayers: String,
    val entryFee: Int = 100,
    val prizePool: Int = 180,
    val gradientColors: List<Long>,
    val description: String
)

data class MicSeat(
    val seatNumber: Int,
    val userName: String? = null,
    val userAvatar: Int? = null,
    val isMuted: Boolean = false,
    val isTalking: Boolean = false,
    val isHost: Boolean = false
)

data class RoomMessage(
    val id: String,
    val senderName: String,
    val senderAvatar: Int,
    val text: String,
    val isHost: Boolean = false,
    val giftType: String? = null,
    val timestamp: String = "Just now"
)

data class VoiceRoom(
    val id: String,
    val title: String,
    val category: String,
    val hostName: String,
    val hostAvatar: Int,
    val listenerCount: Int,
    val isLive: Boolean = true,
    val tag: String,
    val seats: List<MicSeat>,
    val messages: List<RoomMessage>
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val avatarId: Int,
    val score: Long,
    val winRate: String,
    val country: String,
    val badge: String,
    val isCurrentUser: Boolean = false
)

data class WorldChatMessage(
    val id: String,
    val senderName: String,
    val senderAvatar: Int,
    val messageText: String,
    val location: String = "Dhaka, BD",
    val gameInviteId: String? = null,
    val gameInviteTitle: String? = null,
    val gameInviteEmoji: String? = null,
    val timestamp: String = "Just now",
    val isCurrentUser: Boolean = false
)

data class FriendUser(
    val id: String,
    val name: String,
    val avatarId: Int,
    val level: Int,
    val status: String, // "ONLINE", "IN_GAME", "OFFLINE"
    val currentGame: String? = null,
    val city: String = "Dhaka",
    val mutualGamesPlayed: Int = 12
)

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val coinPrice: Int,
    val diamondPrice: Int = 0,
    val animationName: String
)

