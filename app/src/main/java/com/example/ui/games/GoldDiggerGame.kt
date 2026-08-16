package com.example.ui.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.GameItem
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

data class MiningItem(
    val id: Int,
    val x: Float, // Normalized 0..1
    val y: Float, // Normalized 0..1
    val emoji: String,
    val points: Int,
    val radius: Float,
    val weight: Float, // Higher weight = slower reel in
    var isCollected: Boolean = false
)

@Composable
fun GoldDiggerGame(
    repository: GameRepository,
    userProfile: UserProfile,
    gameItem: GameItem,
    opponentName: String = "Dhaka_Miner_Pro",
    onClose: () -> Unit
) {
    var playerScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(50) }
    var isGameOver by remember { mutableStateOf(false) }
    var userWon by remember { mutableStateOf(false) }
    var coinsEarned by remember { mutableLongStateOf(0L) }
    var statusText by remember { mutableStateOf<String?>(null) }

    // Claw Hook Physics
    var angle by remember { mutableFloatStateOf(0f) }
    var angleSpeed by remember { mutableFloatStateOf(0.04f) }
    var hookLength by remember { mutableFloatStateOf(40f) }
    var hookState by remember { mutableStateOf("SWINGING") } // SWINGING, SHOOTING, REELING
    var grabbedItem by remember { mutableStateOf<MiningItem?>(null) }

    val items = remember {
        mutableStateListOf(
            MiningItem(1, 0.25f, 0.45f, "💰", 50, 45f, 1.0f),
            MiningItem(2, 0.70f, 0.40f, "💎", 150, 35f, 0.5f),
            MiningItem(3, 0.50f, 0.65f, "🪙", 30, 40f, 0.8f),
            MiningItem(4, 0.15f, 0.80f, "👑", 200, 45f, 1.2f),
            MiningItem(5, 0.85f, 0.75f, "💎", 150, 35f, 0.5f),
            MiningItem(6, 0.40f, 0.85f, "💰", 100, 50f, 1.5f),
            MiningItem(7, 0.65f, 0.60f, "💣", -40, 35f, 0.8f),
            MiningItem(8, 0.30f, 0.60f, "🪨", 10, 45f, 2.2f)
        )
    }

    var canvasSize by remember { mutableStateOf(Offset.Zero) }

    // Main Game & Reel Loop
    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            var tick = 0
            while (timeLeft > 0 && !isGameOver) {
                delay(30)
                tick++

                when (hookState) {
                    "SWINGING" -> {
                        angle += angleSpeed
                        if (angle > 1.25f || angle < -1.25f) {
                            angleSpeed = -angleSpeed
                        }
                    }
                    "SHOOTING" -> {
                        hookLength += 18f

                        // Check collision with items
                        if (canvasSize != Offset.Zero) {
                            val startX = canvasSize.x / 2f
                            val startY = 40f
                            val hookEndX = startX + sin(angle) * hookLength
                            val hookEndY = startY + cos(angle) * hookLength

                            // Check collision
                            var hit = false
                            for (item in items) {
                                if (!item.isCollected) {
                                    val itemX = item.x * canvasSize.x
                                    val itemY = item.y * canvasSize.y
                                    val dist = hypot(hookEndX - itemX, hookEndY - itemY)
                                    if (dist < item.radius + 20f) {
                                        item.isCollected = true
                                        grabbedItem = item
                                        hookState = "REELING"
                                        hit = true
                                        statusText = "🎯 Grabbed ${item.emoji} (+${item.points} pts)!"
                                        break
                                    }
                                }
                            }

                            // Reached bottom wall
                            if (!hit && (hookEndY > canvasSize.y || hookEndX < 0 || hookEndX > canvasSize.x || hookLength > 900f)) {
                                hookState = "REELING"
                            }
                        }
                    }
                    "REELING" -> {
                        val reelSpeed = if (grabbedItem != null) (16f / grabbedItem!!.weight).coerceAtLeast(6f) else 22f
                        hookLength -= reelSpeed
                        if (hookLength <= 40f) {
                            hookLength = 40f
                            hookState = "SWINGING"
                            grabbedItem?.let {
                                playerScore = (playerScore + it.points).coerceAtLeast(0)
                                grabbedItem = null
                            }
                        }
                    }
                }

                // AI Opponent mining simulation
                if (tick % 28 == 0 && Random.nextBoolean()) {
                    opponentScore += Random.nextInt(20, 60)
                }

                // Time countdown
                if (tick % 33 == 0) {
                    timeLeft--
                    if (timeLeft <= 0) {
                        isGameOver = true
                        userWon = playerScore >= opponentScore
                        coinsEarned = if (userWon) gameItem.prizePool.toLong() else 25L
                        repository.addReward(coinsEarned, xpEarned = if (userWon) 130 else 50, isWin = userWon)
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF281802),
                        Color(0xFF1F1102),
                        Color(0xFF0F0700)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("gold_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (timeLeft <= 10) NeonPink else DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "⛏️ ${timeLeft}s", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold)
                ) {
                    Text(
                        text = "🪙 ${gameItem.prizePool}",
                        color = RadiantGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Duel Scoreboard
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(RadiantGold)
                    ) {
                        Text(text = repository.avatars.getOrElse(userProfile.avatarId) { "🦁" }, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(userProfile.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("$playerScore PTS", color = RadiantGold, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }

                Text("⚔️ MINING DUEL", color = FlameOrange, fontWeight = FontWeight.Black, fontSize = 12.sp)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(opponentName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("$opponentScore PTS", color = CyberTeal, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CyberTeal)
                    ) {
                        Text("⛏️", fontSize = 20.sp)
                    }
                }
            }

            // Status message
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                contentAlignment = Alignment.Center
            ) {
                statusText?.let {
                    Text(it, color = RadiantGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Mining Ground Canvas & Interactive Tap
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1B0F00))
                    .clickable {
                        if (hookState == "SWINGING" && !isGameOver) {
                            hookState = "SHOOTING"
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    canvasSize = Offset(size.width, size.height)

                    // Draw Underground cave gradient
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF3B2005), Color(0xFF1A0A00))
                        )
                    )

                    // Draw Reel mechanism anchor at top center
                    val anchorX = size.width / 2f
                    val anchorY = 30f

                    drawCircle(color = RadiantGold, radius = 18f, center = Offset(anchorX, anchorY))

                    // Draw Hook Line
                    val hookEndX = anchorX + sin(angle) * hookLength
                    val hookEndY = anchorY + cos(angle) * hookLength

                    drawLine(
                        color = RadiantGold,
                        start = Offset(anchorX, anchorY),
                        end = Offset(hookEndX, hookEndY),
                        strokeWidth = 6f,
                        cap = StrokeCap.Round
                    )

                    // Draw Claw
                    drawCircle(
                        color = if (grabbedItem != null) NeonGreen else FlameOrange,
                        radius = 14f,
                        center = Offset(hookEndX, hookEndY)
                    )
                }

                // Render Gold / Diamond / Stone Items
                items.forEach { item ->
                    if (!item.isCollected && canvasSize != Offset.Zero) {
                        val posX = (item.x * canvasSize.x) - 22.dp.value
                        val posY = (item.y * canvasSize.y) - 22.dp.value

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = posX.dp, y = posY.dp)
                                .size(48.dp)
                        ) {
                            Text(text = item.emoji, fontSize = 34.sp)
                        }
                    }
                }

                // If holding item, display it at the tip of the hook
                if (grabbedItem != null && canvasSize != Offset.Zero) {
                    val anchorX = canvasSize.x / 2f
                    val anchorY = 30f
                    val hookEndX = anchorX + sin(angle) * hookLength
                    val hookEndY = anchorY + cos(angle) * hookLength

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = (hookEndX - 20).dp, y = (hookEndY - 20).dp)
                            .size(44.dp)
                    ) {
                        Text(text = grabbedItem!!.emoji, fontSize = 32.sp)
                    }
                }

                // Tap Prompt
                if (hookState == "SWINGING") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = RadiantGold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "👇 TAP SCREEN TO LAUNCH HOOK! ⛏️",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Game Over Dialog
        if (isGameOver) {
            AlertDialog(
                onDismissRequest = onClose,
                containerColor = DarkSurface,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (userWon) "👑 GOLD RUSH VICTORY!" else "⛏️ TIME'S UP!",
                            color = if (userWon) RadiantGold else TextSecondary,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (userWon) "You collected the most treasure!" else "Nice effort in the gold mines!",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Your Treasure", color = RadiantGold, fontSize = 12.sp)
                                Text("$playerScore", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Opponent", color = CyberTeal, fontSize = 12.sp)
                                Text("$opponentScore", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF2E1700),
                            border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("🪙 Reward: +$coinsEarned Coins", color = RadiantGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black)
                    ) {
                        Text("CONTINUE", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}
