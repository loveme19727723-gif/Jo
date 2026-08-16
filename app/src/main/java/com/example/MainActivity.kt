package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.GameItem
import com.example.model.VoiceRoom
import com.example.ui.components.*
import com.example.ui.games.*
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DesiGamersApp()
            }
        }
    }
}

@Composable
fun DesiGamersApp() {
    val context = LocalContext.current
    val repository = remember { GameRepository(context) }
    val userProfile by repository.userProfile.collectAsState()
    val currentLang by repository.currentLanguage.collectAsState()
    val isOnline by repository.isOnline.collectAsState()
    val serverPingMs by repository.serverPingMs.collectAsState()

    // Real-time Android network callback
    var isSystemConnected by remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isSystemConnected = true
                repository.setOnlineStatus(true)
            }

            override fun onLost(network: Network) {
                isSystemConnected = false
                repository.setOnlineStatus(false)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager?.registerNetworkCallback(request, networkCallback)

        // Initial check
        val activeNet = connectivityManager?.activeNetwork
        val caps = connectivityManager?.getNetworkCapabilities(activeNet)
        val connected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        isSystemConnected = connected
        repository.setOnlineStatus(connected)

        onDispose {
            try {
                connectivityManager?.unregisterNetworkCallback(networkCallback)
            } catch (_: Exception) {}
        }
    }

    var currentScreen by remember { mutableStateOf(DesiScreen.GAMES) }
    var isSettingsOpen by remember { mutableStateOf(false) }

    // Dialogs
    var showSpinDialog by remember { mutableStateOf(false) }
    var matchmakingGame by remember { mutableStateOf<GameItem?>(null) }

    // Active in-game state
    var activePlayingGame by remember { mutableStateOf<GameItem?>(null) }
    var currentOpponentName by remember { mutableStateOf("Desi_Tiger") }
    var currentOpponentAvatar by remember { mutableIntStateOf(1) }

    // Active in-room state
    var activeRoom by remember { mutableStateOf<VoiceRoom?>(null) }

    fun launchGameWithMatchmaking(game: GameItem) {
        matchmakingGame = game
    }

    // MANDATORY ONLINE CHECK OVERLAY
    if (!isSystemConnected || !isOnline) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DarkSurface,
                border = BorderStroke(1.5.dp, NeonPink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = "No Internet",
                        tint = NeonPink,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = AppStrings.get("offline_title", currentLang),
                        color = TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = AppStrings.get("offline_desc", currentLang),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                            val activeNet = connectivityManager?.activeNetwork
                            val caps = connectivityManager?.getNetworkCapabilities(activeNet)
                            val connected = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                            isSystemConnected = connected
                            repository.setOnlineStatus(connected)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_retry_connection")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retry", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(AppStrings.get("retry_connection", currentLang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else if (!userProfile.isLoggedIn) {
        // Authentic Hago Safe Login Screen
        AuthScreen(
            repository = repository,
            onLoginSuccess = {
                currentScreen = DesiScreen.GAMES
            }
        )
    } else if (isSettingsOpen) {
        // Full screen Settings & Privacy View
        SettingsScreen(
            repository = repository,
            userProfile = userProfile,
            onBack = { isSettingsOpen = false },
            onLogout = {
                isSettingsOpen = false
                currentScreen = DesiScreen.GAMES
            }
        )
    } else if (activePlayingGame != null) {
        // Full screen active mini game
        when (activePlayingGame!!.id) {
            "sheep_battle" -> {
                SheepBattleGame(
                    userProfile = userProfile,
                    opponentName = currentOpponentName,
                    opponentAvatar = currentOpponentAvatar,
                    onGameOver = { won, score, coinsEarned ->
                        repository.addReward(coinsEarned, xpEarned = if (won) 150 else 50, isWin = won)
                        activePlayingGame = null
                    },
                    onExit = { activePlayingGame = null }
                )
            }
            "blade_master" -> {
                BladeMasterGame(
                    userProfile = userProfile,
                    opponentName = currentOpponentName,
                    onGameOver = { won, score, coinsEarned ->
                        repository.addReward(coinsEarned, xpEarned = if (won) 180 else 60, isWin = won)
                        activePlayingGame = null
                    },
                    onExit = { activePlayingGame = null }
                )
            }
            "desi_ludo" -> {
                DesiLudoGame(
                    userProfile = userProfile,
                    opponentName = currentOpponentName,
                    onGameOver = { won, score, coinsEarned ->
                        repository.addReward(coinsEarned, xpEarned = if (won) 200 else 75, isWin = won)
                        activePlayingGame = null
                    },
                    onExit = { activePlayingGame = null }
                )
            }
            "reflex_rush" -> {
                ReflexRushGame(
                    userProfile = userProfile,
                    opponentName = currentOpponentName,
                    onGameOver = { won, score, coinsEarned ->
                        repository.addReward(coinsEarned, xpEarned = if (won) 100 else 40, isWin = won)
                        activePlayingGame = null
                    },
                    onExit = { activePlayingGame = null }
                )
            }
            "desi_trivia" -> {
                DesiTriviaGame(
                    userProfile = userProfile,
                    opponentName = currentOpponentName,
                    onGameOver = { won, score, coinsEarned ->
                        repository.addReward(coinsEarned, xpEarned = if (won) 160 else 60, isWin = won)
                        activePlayingGame = null
                    },
                    onExit = { activePlayingGame = null }
                )
            }
            "fruit_slicer" -> {
                FruitSlicerGame(
                    repository = repository,
                    userProfile = userProfile,
                    gameItem = activePlayingGame!!,
                    opponentName = currentOpponentName,
                    onClose = { activePlayingGame = null }
                )
            }
            "gold_digger" -> {
                GoldDiggerGame(
                    repository = repository,
                    userProfile = userProfile,
                    gameItem = activePlayingGame!!,
                    opponentName = currentOpponentName,
                    onClose = { activePlayingGame = null }
                )
            }
            else -> {
                activePlayingGame = null
            }
        }
    } else {
        Scaffold(
            topBar = {
                if (activeRoom == null) {
                    DesiTopBar(
                        userProfile = userProfile,
                        isOnline = isOnline && isSystemConnected,
                        serverPingMs = serverPingMs,
                        onSpinClick = { showSpinDialog = true },
                        onProfileClick = { currentScreen = DesiScreen.PROFILE },
                        onSettingsClick = { isSettingsOpen = true }
                    )
                }
            },
            bottomBar = {
                if (activeRoom == null) {
                    DesiBottomNav(
                        currentScreen = currentScreen,
                        language = currentLang,
                        onScreenSelected = { currentScreen = it }
                    )
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DarkBg)
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        DesiScreen.GAMES -> {
                            HomeScreen(
                                repository = repository,
                                userProfile = userProfile,
                                onGameSelected = { game -> launchGameWithMatchmaking(game) },
                                onRoomSelected = { room ->
                                    activeRoom = room
                                    currentScreen = DesiScreen.ROOMS
                                },
                                onOpenSpin = { showSpinDialog = true }
                            )
                        }
                        DesiScreen.WORLD_CHAT -> {
                            WorldChatScreen(
                                repository = repository,
                                userProfile = userProfile,
                                onLaunchGameInvite = { game -> launchGameWithMatchmaking(game) }
                            )
                        }
                        DesiScreen.ROOMS -> {
                            PartyLoungeScreen(
                                repository = repository,
                                userProfile = userProfile,
                                activeRoom = activeRoom,
                                onJoinRoom = { room -> activeRoom = room },
                                onLeaveRoom = { activeRoom = null },
                                onStartGameFromRoom = {
                                    val randomGame = repository.games.random()
                                    launchGameWithMatchmaking(randomGame)
                                }
                            )
                        }
                        DesiScreen.LEADERBOARD -> {
                            LeaderboardScreen(
                                repository = repository,
                                userProfile = userProfile,
                                onChallengeUser = { entry ->
                                    currentOpponentName = entry.name
                                    currentOpponentAvatar = entry.avatarId
                                    val randomGame = repository.games.random()
                                    activePlayingGame = randomGame
                                }
                            )
                        }
                        DesiScreen.PROFILE -> {
                            ProfileScreen(
                                repository = repository,
                                userProfile = userProfile,
                                onOpenSettings = { isSettingsOpen = true },
                                onLogout = {
                                    currentScreen = DesiScreen.GAMES
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Matchmaking Modal
    if (matchmakingGame != null) {
        MatchmakingDialog(
            game = matchmakingGame!!,
            userProfile = userProfile,
            onMatchFound = { oppName, oppAvatar ->
                currentOpponentName = oppName
                currentOpponentAvatar = oppAvatar
                val game = matchmakingGame
                matchmakingGame = null
                activePlayingGame = game
            },
            onDismiss = { matchmakingGame = null }
        )
    }

    // Daily Lucky Spin Modal
    if (showSpinDialog) {
        DailySpinDialog(
            repository = repository,
            onDismiss = { showSpinDialog = false }
        )
    }
}
