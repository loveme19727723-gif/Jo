package com.example.ui.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.GameItem
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

data class FlyingFruit(
    val id: Long,
    val emoji: String,
    var x: Float, // 0..1
    var y: Float, // 0..1
    var vx: Float,
    var vy: Float,
    val isBomb: Boolean = false,
    var isSliced: Boolean = false,
    val points: Int = 10,
    val size: Float = 55f
)

data class SliceTrail(
    val start: Offset,
    val end: Offset,
    val alpha: Float = 1f
)

@Composable
fun FruitSlicerGame(
    repository: GameRepository,
    userProfile: UserProfile,
    gameItem: GameItem,
    opponentName: String = "Sabbir_Pro_BD",
    onClose: () -> Unit
) {
    var playerScore by remember { mutableIntStateOf(0) }
    var opponentScore by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var comboText by remember { mutableStateOf<String?>(null) }
    var comboColor by remember { mutableStateOf(RadiantGold) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var isGameOver by remember { mutableStateOf(false) }
    var userWon by remember { mutableStateOf(false) }
    var coinsEarned by remember { mutableLongStateOf(0L) }

    val fruits = remember { mutableStateListOf<FlyingFruit>() }
    val sliceTrails = remember { mutableStateListOf<SliceTrail>() }
    var canvasSize by remember { mutableStateOf(Offset.Zero) }

    // Game loop
    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            var tick = 0
            while (timeLeft > 0 && !isGameOver) {
                delay(40) // ~25-30 fps physics loop
                tick++

                // Spawn fruits periodically
                if (tick % 25 == 0 && fruits.size < 6) {
                    val isBomb = Random.nextInt(100) < 18
                    val fruitEmoji = if (isBomb) "💣" else listOf("🍉", "🥭", "🍍", "🍌", "🍎", "🥥", "🍓").random()
                    val points = if (isBomb) -50 else when (fruitEmoji) {
                        "🍉" -> 25
                        "🍍" -> 20
                        "🥭" -> 15
                        "🍓" -> 30
                        else -> 10
                    }

                    fruits.add(
                        FlyingFruit(
                            id = System.currentTimeMillis() + Random.nextLong(1000),
                            emoji = fruitEmoji,
                            x = Random.nextFloat() * 0.7f + 0.15f,
                            y = 1.05f,
                            vx = (Random.nextFloat() - 0.5f) * 0.012f,
                            vy = -(Random.nextFloat() * 0.018f + 0.022f),
                            isBomb = isBomb,
                            points = points
                        )
                    )
                }

                // Update physics
                val iterator = fruits.iterator()
                while (iterator.hasNext()) {
                    val fruit = iterator.next()
                    fruit.x += fruit.vx
                    fruit.y += fruit.vy
                    fruit.vy += 0.00075f // gravity

                    // Remove offscreen or sliced fruits that fell
                    if (fruit.y > 1.15f && fruit.vy > 0) {
                        iterator.remove()
                    }
                }

                // AI Opponent simulation
                if (tick % 20 == 0 && Random.nextBoolean()) {
                    opponentScore += Random.nextInt(10, 35)
                }

                // Second countdown
                if (tick % 25 == 0) {
                    timeLeft--
                    if (timeLeft <= 0) {
                        isGameOver = true
                        userWon = playerScore >= opponentScore
                        coinsEarned = if (userWon) gameItem.prizePool.toLong() else 20L
                        repository.addReward(coinsEarned, xpEarned = if (userWon) 120 else 40, isWin = userWon)
                    }
                }
            }
        }
    }

    // Slice slash check
    fun handleSlice(point: Offset) {
        if (canvasSize == Offset.Zero || isGameOver) return
        val normX = point.x / canvasSize.x
        val normY = point.y / canvasSize.y

        fruits.forEach { fruit ->
            if (!fruit.isSliced) {
                val dist = hypot((fruit.x - normX) * canvasSize.x, (fruit.y - normY) * canvasSize.y)
                if (dist < 80f) {
                    fruit.isSliced = true
                    if (fruit.isBomb) {
                        // Hit bomb penalty
                        playerScore = (playerScore - 40).coerceAtLeast(0)
                        comboCount = 0
                        comboText = "💥 BOMB HIT! -40"
                        comboColor = NeonPink
                    } else {
                        comboCount++
                        val mult = if (comboCount >= 5) 3 else if (comboCount >= 3) 2 else 1
                        val added = fruit.points * mult
                        playerScore += added

                        comboText = when {
                            comboCount >= 5 -> "🔥 GODLIKE! x3 (+$added)"
                            comboCount >= 3 -> "⚡ COMBO! x2 (+$added)"
                            else -> "+$added"
                        }
                        comboColor = if (comboCount >= 3) RadiantGold else NeonGreen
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
                        Color(0xFF1F0D3D),
                        Color(0xFF33083B),
                        Color(0xFF140728)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Match Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("fruit_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }

                // Live Timer Badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (timeLeft <= 10) NeonPink else DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(text = "⏱️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${timeLeft}s",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }
                }

                // Prize Pool
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberTeal)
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

            // 1v1 Score Duel Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // You
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CyberTeal)
                    ) {
                        Text(text = repository.avatars.getOrElse(userProfile.avatarId) { "🦁" }, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = userProfile.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "$playerScore PTS", color = CyberTeal, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                }

                // VS Badge
                Text(text = "⚔️ VS", color = RadiantGold, fontWeight = FontWeight.Black, fontSize = 14.sp)

                // Opponent
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = opponentName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(text = "$opponentScore PTS", color = NeonPink, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NeonPink)
                    ) {
                        Text(text = "🐯", fontSize = 20.sp)
                    }
                }
            }

            // Combo Notification Floating Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.Center
            ) {
                comboText?.let {
                    Text(
                        text = it,
                        color = comboColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }

            // Slicing Playfield Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0F061F))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                handleSlice(offset)
                            },
                            onDrag = { change, _ ->
                                handleSlice(change.position)
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            handleSlice(offset)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    canvasSize = Offset(size.width, size.height)

                    // Draw subtle grid or wood board background
                    drawRect(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF240E42), Color(0xFF0C0317))
                        )
                    )
                }

                // Render flying fruits
                fruits.forEach { fruit ->
                    if (canvasSize != Offset.Zero) {
                        val posX = (fruit.x * canvasSize.x) - 25.dp.value
                        val posY = (fruit.y * canvasSize.y) - 25.dp.value

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = posX.dp, y = posY.dp)
                                .size(54.dp)
                        ) {
                            if (fruit.isSliced) {
                                Text(
                                    text = "✨",
                                    fontSize = 32.sp
                                )
                            } else {
                                Text(
                                    text = fruit.emoji,
                                    fontSize = 38.sp
                                )
                            }
                        }
                    }
                }

                // Help hint at bottom
                Text(
                    text = "👆 Swipe your finger to slice flying fruits! Avoid bombs 💣",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }

        // Game Over Modal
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
                            text = if (userWon) "🏆 VICTORY! আপনি জিতেছেন!" else "⚔️ DEFEAT! ভালো খেলেছেন!",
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
                            text = if (userWon) "🎉 Spectacular Fruit Ninja Mastery!" else "Keep practicing your slice speed!",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Your Score", color = CyberTeal, fontSize = 12.sp)
                                Text("$playerScore", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Opponent", color = NeonPink, fontSize = 12.sp)
                                Text("$opponentScore", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 24.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF281347),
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
