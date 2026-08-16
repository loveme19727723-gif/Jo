package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class GameRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("desi_gamers_prefs", Context.MODE_PRIVATE)

    private val _userProfile = MutableStateFlow(loadProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _currentLanguage = MutableStateFlow(loadLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _serverPingMs = MutableStateFlow(24)
    val serverPingMs: StateFlow<Int> = _serverPingMs.asStateFlow()

    private val _serverRegion = MutableStateFlow("Asia (Dhaka - SG)")
    val serverRegion: StateFlow<String> = _serverRegion.asStateFlow()

    private val _rooms = MutableStateFlow(getInitialRooms())
    val rooms: StateFlow<List<VoiceRoom>> = _rooms.asStateFlow()

    private val _worldChat = MutableStateFlow(getInitialWorldChat())
    val worldChat: StateFlow<List<WorldChatMessage>> = _worldChat.asStateFlow()

    private val _friends = MutableStateFlow(getInitialFriends())
    val friends: StateFlow<List<FriendUser>> = _friends.asStateFlow()

    val games = listOf(
        GameItem(
            id = "sheep_battle",
            title = "Sheep Battle",
            subtitle = "Classic Sheep Push 1v1 Duel",
            category = GameCategory.ACTION,
            emoji = "🐑",
            activePlayers = "38.2k Live",
            entryFee = 100,
            prizePool = 190,
            gradientColors = listOf(0xFF00B4D8, 0xFF0077B6, 0xFF023E8A),
            description = "Spawn your heavy sheep, push back opponent lanes & crash their goal!"
        ),
        GameItem(
            id = "blade_master",
            title = "Blade Master",
            subtitle = "Knife Hit Champion Duel",
            category = GameCategory.ACTION,
            emoji = "🗡️",
            activePlayers = "29.4k Live",
            entryFee = 150,
            prizePool = 280,
            gradientColors = listOf(0xFFFF5964, 0xFFE01A4F, 0xFF7209B7),
            description = "Fling blades at the spinning target without hitting stuck daggers!"
        ),
        GameItem(
            id = "fruit_slicer",
            title = "Fruit Slicer Duel",
            subtitle = "Combo Blade Ninja Duel",
            category = GameCategory.ACTION,
            emoji = "🍉",
            activePlayers = "34.1k Live",
            entryFee = 120,
            prizePool = 230,
            gradientColors = listOf(0xFFFF007F, 0xFFFF758C, 0xFFFF7EB3),
            description = "Slice flying juicy mangoes, watermelons & coconuts! Avoid red bombs!"
        ),
        GameItem(
            id = "gold_digger",
            title = "Gold Digger Rush",
            subtitle = "Mining Claw Rush 1v1",
            category = GameCategory.CASUAL,
            emoji = "⛏️",
            activePlayers = "26.8k Live",
            entryFee = 100,
            prizePool = 190,
            gradientColors = listOf(0xFFFFB703, 0xFFFB8500, 0xFFD00000),
            description = "Aim the swinging claw, pull huge gold nuggets, diamonds and power-ups!"
        ),
        GameItem(
            id = "desi_ludo",
            title = "Desi Ludo Sprint",
            subtitle = "Speed 1v1 Dice Roll Duel",
            category = GameCategory.BOARD,
            emoji = "🎲",
            activePlayers = "42.5k Live",
            entryFee = 200,
            prizePool = 380,
            gradientColors = listOf(0xFFFFB703, 0xFF06D6A0, 0xFF118AB2),
            description = "Fast 1v1 Ludo board! Roll the dice, capture tokens and sprint home!"
        ),
        GameItem(
            id = "reflex_rush",
            title = "Reflex Rush",
            subtitle = "Speed Tap & Neon Match",
            category = GameCategory.CASUAL,
            emoji = "⚡",
            activePlayers = "18.3k Live",
            entryFee = 50,
            prizePool = 95,
            gradientColors = listOf(0xFF7000FF, 0xFF3F37C9, 0xFF4CC9F0),
            description = "Match the falling neon power cores with lightning fast reflexes!"
        ),
        GameItem(
            id = "desi_quiz",
            title = "Trivia Arena",
            subtitle = "Cricket, Cinema & Brain Duel",
            category = GameCategory.BRAIN,
            emoji = "🧠",
            activePlayers = "21.6k Live",
            entryFee = 100,
            prizePool = 190,
            gradientColors = listOf(0xFF06D6A0, 0xFF118AB2, 0xFF073B4C),
            description = "5-round lightning speed quiz. Answer faster than your rival to win!"
        )
    )

    val gifts = listOf(
        GiftItem("chai", "Desi Chai", "☕", 50, 0, "chai_burst"),
        GiftItem("rose", "Red Rose", "🌹", 100, 0, "rose_shower"),
        GiftItem("heart", "Fire Heart", "❤️‍🔥", 250, 2, "heart_pulse"),
        GiftItem("trophy", "Gold Cup", "🏆", 500, 5, "trophy_shine"),
        GiftItem("crown", "Royal Crown", "👑", 1000, 10, "crown_glow"),
        GiftItem("rocket", "Desi Rocket", "🚀", 2500, 25, "rocket_fly")
    )

    val avatars = listOf(
        "🦁", "🐯", "👑", "⚡", "🎮", "🔥", "🦅", "🥷", "🧙", "🐉"
    )

    val opponentNames = listOf(
        "Shakib_Gamer", "Kolkata_Rider", "Dhaka_King", "Rahul_Pro",
        "Priya_Gaming", "Mirpur_Beast", "Cyber_Desi", "Speedy_Tigress",
        "Ludo_Master_BD", "Ninja_Samir", "Roxie_Star", "Bengal_Tiger"
    )

    private fun loadProfile(): UserProfile {
        val name = prefs.getString("name", "Desi Champion") ?: "Desi Champion"
        val avatarId = prefs.getInt("avatar_id", 0)
        val coins = prefs.getLong("coins", 12500L)
        val diamonds = prefs.getInt("diamonds", 120)
        val level = prefs.getInt("level", 12)
        val xp = prefs.getInt("xp", 3450)
        val totalWins = prefs.getInt("total_wins", 98)
        val totalMatches = prefs.getInt("total_matches", 142)
        val winStreak = prefs.getInt("win_streak", 4)
        val bio = prefs.getString("bio", "Playing for fun & glory! 🎮🔥") ?: "Playing for fun & glory! 🎮🔥"
        val isLoggedIn = prefs.getBoolean("is_logged_in", true)
        val authProvider = prefs.getString("auth_provider", "GOOGLE") ?: "GOOGLE"
        val email = prefs.getString("email", "gamer.desi@gmail.com") ?: "gamer.desi@gmail.com"
        val isGoogleLinked = prefs.getBoolean("is_google_linked", true)
        val isFacebookLinked = prefs.getBoolean("is_facebook_linked", false)
        val isPhoneLinked = prefs.getBoolean("is_phone_linked", true)
        val phoneNumber = prefs.getString("phone_number", "+880 1712-345678") ?: "+880 1712-345678"

        return UserProfile(
            name = name,
            avatarId = avatarId,
            coins = coins,
            diamonds = diamonds,
            level = level,
            xp = xp,
            totalWins = totalWins,
            totalMatches = totalMatches,
            winStreak = winStreak,
            bio = bio,
            isLoggedIn = isLoggedIn,
            authProvider = authProvider,
            email = email,
            isGoogleLinked = isGoogleLinked,
            isFacebookLinked = isFacebookLinked,
            isPhoneLinked = isPhoneLinked,
            phoneNumber = phoneNumber
        )
    }

    private fun saveProfile(profile: UserProfile) {
        prefs.edit()
            .putString("name", profile.name)
            .putInt("avatar_id", profile.avatarId)
            .putLong("coins", profile.coins)
            .putInt("diamonds", profile.diamonds)
            .putInt("level", profile.level)
            .putInt("xp", profile.xp)
            .putInt("total_wins", profile.totalWins)
            .putInt("total_matches", profile.totalMatches)
            .putInt("win_streak", profile.winStreak)
            .putString("bio", profile.bio)
            .putBoolean("is_logged_in", profile.isLoggedIn)
            .putString("auth_provider", profile.authProvider)
            .putString("email", profile.email)
            .putBoolean("is_google_linked", profile.isGoogleLinked)
            .putBoolean("is_facebook_linked", profile.isFacebookLinked)
            .putBoolean("is_phone_linked", profile.isPhoneLinked)
            .putString("phone_number", profile.phoneNumber)
            .apply()
    }

    fun loginWithGoogle(email: String, displayName: String, avatarId: Int = 0) {
        _userProfile.update { current ->
            val updated = current.copy(
                isLoggedIn = true,
                authProvider = "GOOGLE",
                name = displayName.ifBlank { "Google_Gamer" },
                email = email,
                avatarId = avatarId,
                isGoogleLinked = true
            )
            saveProfile(updated)
            updated
        }
    }

    fun loginWithFacebook(displayName: String, avatarId: Int = 1) {
        _userProfile.update { current ->
            val updated = current.copy(
                isLoggedIn = true,
                authProvider = "FACEBOOK",
                name = displayName.ifBlank { "FB_Gamer" },
                avatarId = avatarId,
                isFacebookLinked = true
            )
            saveProfile(updated)
            updated
        }
    }

    fun loginWithPhone(phoneNumber: String, displayName: String) {
        _userProfile.update { current ->
            val updated = current.copy(
                isLoggedIn = true,
                authProvider = "PHONE",
                phoneNumber = phoneNumber,
                name = displayName.ifBlank { "Desi_Star" },
                isPhoneLinked = true
            )
            saveProfile(updated)
            updated
        }
    }

    fun loginAsGuest() {
        _userProfile.update { current ->
            val updated = current.copy(
                isLoggedIn = true,
                authProvider = "GUEST",
                name = "Guest_Gamer_${Random.nextInt(1000, 9999)}"
            )
            saveProfile(updated)
            updated
        }
    }

    fun linkAccount(provider: String, identifier: String) {
        _userProfile.update { current ->
            val updated = when (provider) {
                "GOOGLE" -> current.copy(isGoogleLinked = true, email = identifier)
                "FACEBOOK" -> current.copy(isFacebookLinked = true)
                "PHONE" -> current.copy(isPhoneLinked = true, phoneNumber = identifier)
                else -> current
            }
            saveProfile(updated)
            updated
        }
    }

    fun logout() {
        _userProfile.update { current ->
            val updated = current.copy(isLoggedIn = false)
            saveProfile(updated)
            updated
        }
    }

    fun updateProfile(name: String, avatarId: Int, bio: String) {
        _userProfile.update {
            val updated = it.copy(name = name, avatarId = avatarId, bio = bio)
            saveProfile(updated)
            updated
        }
    }

    fun addReward(coins: Long, xpEarned: Int = 100, isWin: Boolean = true) {
        _userProfile.update { current ->
            val newCoins = (current.coins + coins).coerceAtLeast(0)
            val newXp = current.xp + xpEarned
            var newLevel = current.level
            var nextXpTarget = current.xpToNextLevel

            if (newXp >= nextXpTarget) {
                newLevel += 1
                nextXpTarget += 2000
            }

            val newWins = if (isWin) current.totalWins + 1 else current.totalWins
            val newMatches = current.totalMatches + 1
            val newStreak = if (isWin) current.winStreak + 1 else 0

            val updated = current.copy(
                coins = newCoins,
                xp = newXp,
                level = newLevel,
                xpToNextLevel = nextXpTarget,
                totalWins = newWins,
                totalMatches = newMatches,
                winStreak = newStreak
            )
            saveProfile(updated)
            updated
        }
    }

    fun deductCoins(coins: Long): Boolean {
        if (_userProfile.value.coins < coins) return false
        _userProfile.update { current ->
            val updated = current.copy(coins = current.coins - coins)
            saveProfile(updated)
            updated
        }
        return true
    }

    fun spinLuckyWheel(): Pair<String, Int> {
        val prizes = listOf(
            "🪙 500 Coins" to 500,
            "🪙 1,000 Coins" to 1000,
            "💎 10 Diamonds" to 10,
            "🪙 2,500 Coins" to 2500,
            "🪙 5,000 Coins" to 5000,
            "💎 50 Diamonds" to 50,
            "👑 Crown Frame" to 0,
            "🪙 10,000 JACKPOT!" to 10000
        )
        val selected = prizes[Random.nextInt(prizes.size)]
        if (selected.first.contains("Coins") || selected.first.contains("JACKPOT")) {
            addReward(selected.second.toLong(), xpEarned = 50, isWin = true)
        } else if (selected.first.contains("Diamonds")) {
            _userProfile.update {
                val updated = it.copy(diamonds = it.diamonds + selected.second)
                saveProfile(updated)
                updated
            }
        }
        return selected
    }

    fun addRoomMessage(roomId: String, message: RoomMessage) {
        _rooms.update { roomList ->
            roomList.map { room ->
                if (room.id == roomId) {
                    room.copy(messages = room.messages + message)
                } else room
            }
        }
    }

    fun toggleSeat(roomId: String, seatIndex: Int, currentUser: UserProfile): Boolean {
        var joined = false
        _rooms.update { roomList ->
            roomList.map { room ->
                if (room.id == roomId) {
                    val updatedSeats = room.seats.toMutableList()
                    val existingSeat = updatedSeats.indexOfFirst { it.userName == currentUser.name }
                    if (existingSeat != -1) {
                        // Leave seat
                        updatedSeats[existingSeat] = MicSeat(seatNumber = existingSeat + 1)
                        joined = false
                    } else if (updatedSeats[seatIndex].userName == null) {
                        // Take seat
                        updatedSeats[seatIndex] = MicSeat(
                            seatNumber = seatIndex + 1,
                            userName = currentUser.name,
                            userAvatar = currentUser.avatarId,
                            isTalking = true
                        )
                        joined = true
                    }
                    room.copy(seats = updatedSeats)
                } else room
            }
        }
        return joined
    }

    fun getLeaderboard(): List<LeaderboardEntry> {
        val user = _userProfile.value
        return listOf(
            LeaderboardEntry(1, "Sultan_Gamer_BD", 0, 942500, "78%", "🇧🇩 Bangladesh", "👑 Grand Champion"),
            LeaderboardEntry(2, "DesiRani_99", 1, 882100, "74%", "🇮🇳 India", "⚡ Master Elite"),
            LeaderboardEntry(3, "Chittagong_Hero", 2, 795400, "71%", "🇧🇩 Bangladesh", "🔥 Top Striker"),
            LeaderboardEntry(4, "CyberSamurai", 3, 678900, "68%", "🇵🇰 Pakistan", "⚔️ Blade God"),
            LeaderboardEntry(5, "Ludo_Queen_Anu", 4, 592300, "65%", "🇮🇳 India", "🎲 Dice Wizard"),
            LeaderboardEntry(6, "Mirpur_Slayer", 5, 510400, "63%", "🇧🇩 Bangladesh", "🐑 Sheep Legend"),
            LeaderboardEntry(7, user.name, user.avatarId, user.coins * 12 + user.totalWins * 300L, "69%", "🇧🇩 Bangladesh", "🌟 Rising Star", isCurrentUser = true),
            LeaderboardEntry(8, "Kolkata_Thunder", 6, 440900, "61%", "🇮🇳 India", "⚡ Pro"),
            LeaderboardEntry(9, "Sylhet_Squad", 7, 398200, "59%", "🇧🇩 Bangladesh", "🏆 Challenger"),
            LeaderboardEntry(10, "SpeedyGamer_7", 8, 350100, "57%", "🇳🇵 Nepal", "🎯 Elite")
        )
    }

    fun sendWorldChatMessage(text: String, inviteGameId: String? = null) {
        val user = _userProfile.value
        val game = games.find { it.id == inviteGameId }
        val newMsg = WorldChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = user.name,
            senderAvatar = user.avatarId,
            messageText = text,
            location = "Dhaka, BD",
            gameInviteId = game?.id,
            gameInviteTitle = game?.title,
            gameInviteEmoji = game?.emoji,
            timestamp = "Just now",
            isCurrentUser = true
        )
        _worldChat.update { listOf(newMsg) + it }
    }

    fun addFriend(name: String) {
        val newFriend = FriendUser(
            id = "friend_${System.currentTimeMillis()}",
            name = name,
            avatarId = Random.nextInt(avatars.size),
            level = Random.nextInt(5, 25),
            status = "ONLINE",
            currentGame = null,
            city = listOf("Dhaka", "Chittagong", "Sylhet", "Kolkata").random(),
            mutualGamesPlayed = 1
        )
        _friends.update { listOf(newFriend) + it }
    }

    private fun getInitialWorldChat(): List<WorldChatMessage> {
        return listOf(
            WorldChatMessage(
                id = "wc_1",
                senderName = "Alex_Champ",
                senderAvatar = 0,
                messageText = "Who's ready for Sheep Battle? 🐑 1,000 coin wager open!",
                location = "London, UK",
                gameInviteId = "sheep_battle",
                gameInviteTitle = "Sheep Battle",
                gameInviteEmoji = "🐑",
                timestamp = "1m ago"
            ),
            WorldChatMessage(
                id = "wc_2",
                senderName = "Emma_Gamer",
                senderAvatar = 2,
                messageText = "Hello gamers! Join my Desi Ludo sprint match 🎲",
                location = "New York, USA",
                gameInviteId = "desi_ludo",
                gameInviteTitle = "Desi Ludo Sprint",
                gameInviteEmoji = "🎲",
                timestamp = "2m ago"
            ),
            WorldChatMessage(
                id = "wc_3",
                senderName = "Blade_Ninja",
                senderAvatar = 7,
                messageText = "Nobody can beat my Blade Master knife hit combo streak! 🔥🗡️",
                location = "Singapore, SG",
                gameInviteId = "blade_master",
                gameInviteTitle = "Blade Master",
                gameInviteEmoji = "🗡️",
                timestamp = "4m ago"
            ),
            WorldChatMessage(
                id = "wc_4",
                senderName = "David_Pro",
                senderAvatar = 1,
                messageText = "My high score in Fruit Slicer is 284! Challenge me 🍉⚡",
                location = "Toronto, CA",
                gameInviteId = "fruit_slicer",
                gameInviteTitle = "Fruit Slicer Duel",
                gameInviteEmoji = "🍉",
                timestamp = "6m ago"
            ),
            WorldChatMessage(
                id = "wc_5",
                senderName = "Sarah_Gaming",
                senderAvatar = 4,
                messageText = "Just dug out huge diamond in Gold Digger 1v1! GG to my opponent! ⛏️💎",
                location = "Sydney, AU",
                gameInviteId = "gold_digger",
                gameInviteTitle = "Gold Digger Rush",
                gameInviteEmoji = "⛏️",
                timestamp = "8m ago"
            )
        )
    }

    private fun getInitialFriends(): List<FriendUser> {
        return listOf(
            FriendUser("f1", "Alex_Champ", 0, 15, "ONLINE", null, "London", 34),
            FriendUser("f2", "Sarah_Gaming", 2, 19, "IN_GAME", "Sheep Battle", "New York", 28),
            FriendUser("f3", "David_Pro", 3, 11, "ONLINE", null, "Toronto", 17),
            FriendUser("f4", "Emma_Gamer", 4, 14, "IN_GAME", "Fruit Slicer Duel", "Sydney", 45),
            FriendUser("f5", "Blade_Ninja", 6, 22, "ONLINE", null, "Singapore", 52),
            FriendUser("f6", "Roxie_Star", 1, 9, "OFFLINE", null, "Dubai", 8)
        )
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        prefs.edit().putString("selected_language", language.code).apply()
    }

    private fun loadLanguage(): AppLanguage {
        val code = prefs.getString("selected_language", "en") ?: "en"
        return AppLanguage.values().find { it.code == code } ?: AppLanguage.ENGLISH
    }

    fun setServerRegion(region: String) {
        _serverRegion.value = region
        _serverPingMs.value = when {
            region.contains("Dhaka") -> Random.nextInt(18, 35)
            region.contains("Singapore") -> Random.nextInt(45, 75)
            region.contains("Europe") -> Random.nextInt(110, 160)
            else -> Random.nextInt(180, 240)
        }
    }

    fun setOnlineStatus(online: Boolean) {
        _isOnline.value = online
        if (online) {
            _serverPingMs.value = Random.nextInt(20, 48)
        }
    }

    fun clearAppCache(): Long {
        // Clear cached matches or logs
        return 42L // 42 MB freed
    }

    fun deleteAccount() {
        prefs.edit().clear().apply()
        _userProfile.value = UserProfile(
            id = "guest_${System.currentTimeMillis() % 10000}",
            name = "Guest Gamer",
            avatarId = 0,
            level = 1,
            xp = 0,
            coins = 500,
            diamonds = 10,
            winStreak = 0,
            totalMatches = 0,
            totalWins = 0,
            bio = "New Player",
            isLoggedIn = false,
            authProvider = "GUEST",
            email = "",
            isGoogleLinked = false,
            isFacebookLinked = false,
            isPhoneLinked = false,
            phoneNumber = ""
        )
    }

    private fun getInitialRooms(): List<VoiceRoom> {
        return listOf(
            VoiceRoom(
                id = "room_1",
                title = "🔥 Dhaka Elite Adda & Ludo Party",
                category = "Casual Gaming",
                hostName = "Tanvir_Host",
                hostAvatar = 0,
                listenerCount = 148,
                tag = "🔥 HOT",
                seats = listOf(
                    MicSeat(1, "Tanvir_Host", 0, isHost = true, isTalking = true),
                    MicSeat(2, "Sabbir_Pro", 1, isTalking = false),
                    MicSeat(3, "Ayesha_Gaming", 2, isTalking = true),
                    MicSeat(4, "Rakib_07", 3),
                    MicSeat(5),
                    MicSeat(6),
                    MicSeat(7),
                    MicSeat(8)
                ),
                messages = listOf(
                    RoomMessage("m1", "Tanvir_Host", 0, "Welcome everyone to DesiGamers party room! 🎉", isHost = true),
                    RoomMessage("m2", "Sabbir_Pro", 1, "Who wants to 1v1 on Sheep Battle?"),
                    RoomMessage("m3", "Ayesha_Gaming", 2, "Let's play Desi Ludo quick round! 🎲")
                )
            ),
            VoiceRoom(
                id = "room_2",
                title = "🏆 Free Fire & PUBG Squad Chill",
                category = "Squad Talk",
                hostName = "Captain_Naim",
                hostAvatar = 3,
                listenerCount = 210,
                tag = "🎙️ LIVE",
                seats = listOf(
                    MicSeat(1, "Captain_Naim", 3, isHost = true, isTalking = true),
                    MicSeat(2, "Slayer_Boy", 4, isTalking = true),
                    MicSeat(3, "BD_Tiger", 5),
                    MicSeat(4),
                    MicSeat(5),
                    MicSeat(6),
                    MicSeat(7),
                    MicSeat(8)
                ),
                messages = listOf(
                    RoomMessage("m1", "Captain_Naim", 3, "Tourney strategy talk! Mic on please 🎧", isHost = true),
                    RoomMessage("m2", "Slayer_Boy", 4, "Sending chai to the squad! ☕")
                )
            ),
            VoiceRoom(
                id = "room_3",
                title = "🎵 Late Night Desi Acoustic & Gaming",
                category = "Music & Chill",
                hostName = "Mehedi_Guitar",
                hostAvatar = 6,
                listenerCount = 92,
                tag = "🎶 MUSIC",
                seats = listOf(
                    MicSeat(1, "Mehedi_Guitar", 6, isHost = true, isTalking = true),
                    MicSeat(2, "Rini_Singer", 7, isTalking = true),
                    MicSeat(3),
                    MicSeat(4),
                    MicSeat(5),
                    MicSeat(6),
                    MicSeat(7),
                    MicSeat(8)
                ),
                messages = listOf(
                    RoomMessage("m1", "Mehedi_Guitar", 6, "Playing Bengali acoustic classics 🎸", isHost = true),
                    RoomMessage("m2", "Rini_Singer", 7, "Join mic to sing along!")
                )
            ),
            VoiceRoom(
                id = "room_4",
                title = "🗡️ Blade Master & Trivia Championship",
                category = "Competitive",
                hostName = "Arena_Master",
                hostAvatar = 8,
                listenerCount = 175,
                tag = "⚡ MATCHES",
                seats = listOf(
                    MicSeat(1, "Arena_Master", 8, isHost = true, isTalking = true),
                    MicSeat(2),
                    MicSeat(3),
                    MicSeat(4),
                    MicSeat(5),
                    MicSeat(6),
                    MicSeat(7),
                    MicSeat(8)
                ),
                messages = listOf(
                    RoomMessage("m1", "Arena_Master", 8, "Daily coin wagers open! Challenge anyone in the room.", isHost = true)
                )
            )
        )
    }
}
