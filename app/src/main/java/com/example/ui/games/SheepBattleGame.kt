package com.example.ui.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.random.Random

data class SheepUnit(
    val id: Long,
    val isPlayer: Boolean,
    val lane: Int,
    var positionX: Float, // 0.0 (Player Base) to 1.0 (Enemy Base)
    val weight: Float,
    val speed: Float,
    val emoji: String,
    val color: Color
)

enum class SheepType(val title: String, val emoji: String, val cost: Int, val weight: Float, val speed: Float, val color: Color) {
    SWIFT("Swift Lamb", "🐑", 15, 12f, 0.22f, CyberTeal),
    RAM("Battle Ram", "🐏", 30, 32f, 0.16f, NeonViolet),
    BULL("Iron Bull", "🐂", 55, 75f, 0.11f, FlameOrange),
    MAMMOTH("Mammoth", "🐘", 85, 140f, 0.07f, RadiantGold)
}

@Composable
fun SheepBattleGame(
    userProfile: UserProfile,
    opponentName: String,
    opponentAvatar: Int,
    onGameOver: (won: Boolean, score: Int, coinsEarned: Long) -> Unit,
    onExit: () -> Unit
) {
    var selectedLane by remember { mutableIntStateOf(1) } // 0, 1, 2
    var playerEnergy by remember { mutableFloatStateOf(40f) }
    var enemyEnergy by remember { mutableFloatStateOf(40f) }

    var playerScore by remember { mutableIntStateOf(0) }
    var enemyScore by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(50) }
    var isGameOver by remember { mutableStateOf(false) }
    var won by remember { mutableStateOf(false) }

    val activeUnits = remember { mutableStateListOf<SheepUnit>() }
    var nextUnitId by remember { mutableLongStateOf(1L) }

    // Game loop
    LaunchedEffect(isGameOver) {
        if (isGameOver) return@LaunchedEffect

        var lastTime = System.currentTimeMillis()
        var aiSpawnTimer = 0f

        while (isActive && !isGameOver) {
            val currentTime = System.currentTimeMillis()
            val dt = (currentTime - lastTime) / 1000f
            lastTime = currentTime

            // Regenerate energy
            playerEnergy = (playerEnergy + 14f * dt).coerceAtMost(100f)
            enemyEnergy = (enemyEnergy + 13.5f * dt).coerceAtMost(100f)

            // AI decision logic
            aiSpawnTimer += dt
            if (aiSpawnTimer >= 1.4f && enemyEnergy >= 15f) {
                aiSpawnTimer = 0f
                val laneWithPlayer = activeUnits.filter { it.isPlayer }.map { it.lane }.randomOrNull() ?: Random.nextInt(3)
                val choices = SheepType.values().filter { it.cost <= enemyEnergy }
                if (choices.isNotEmpty()) {
                    val pick = choices.random()
                    enemyEnergy -= pick.cost
                    activeUnits.add(
                        SheepUnit(
                            id = nextUnitId++,
                            isPlayer = false,
                            lane = laneWithPlayer,
                            positionX = 1.0f,
                            weight = pick.weight,
                            speed = pick.speed,
                            emoji = pick.emoji,
                            color = pick.color
                        )
                    )
                }
            }

            // Lane physics calculation
            for (laneIdx in 0..2) {
                val playerUnitsInLane = activeUnits.filter { it.isPlayer && it.lane == laneIdx }.sortedByDescending { it.positionX }
                val enemyUnitsInLane = activeUnits.filter { !it.isPlayer && it.lane == laneIdx }.sortedBy { it.positionX }

                if (playerUnitsInLane.isNotEmpty() && enemyUnitsInLane.isNotEmpty()) {
                    val frontPlayer = playerUnitsInLane.first()
                    val frontEnemy = enemyUnitsInLane.first()

                    // Check if meeting in the middle/clashing
                    if (frontPlayer.positionX >= frontEnemy.positionX - 0.08f) {
                        val totalPlayerWeight = playerUnitsInLane.sumOf { it.weight.toDouble() }.toFloat()
                        val totalEnemyWeight = enemyUnitsInLane.sumOf { it.weight.toDouble() }.toFloat()

                        val netPush = (totalPlayerWeight - totalEnemyWeight) / 150f
                        val pushDelta = (netPush * dt).coerceIn(-0.15f * dt, 0.15f * dt)

                        // Push both groups
                        playerUnitsInLane.forEach { it.positionX += pushDelta }
                        enemyUnitsInLane.forEach { it.positionX += pushDelta }
                    } else {
                        // Free movement
                        playerUnitsInLane.forEach { it.positionX += it.speed * dt }
                        enemyUnitsInLane.forEach { it.positionX -= it.speed * dt }
                    }
                } else {
                    // Normal movement
                    playerUnitsInLane.forEach { it.positionX += it.speed * dt }
                    enemyUnitsInLane.forEach { it.positionX -= it.speed * dt }
                }
            }

            // Goal check
            val scoredPlayerUnits = activeUnits.filter { it.isPlayer && it.positionX >= 1.05f }
            scoredPlayerUnits.forEach {
                playerScore += (it.weight / 10).toInt().coerceAtLeast(1)
                activeUnits.remove(it)
            }

            val scoredEnemyUnits = activeUnits.filter { !it.isPlayer && it.positionX <= -0.05f }
            scoredEnemyUnits.forEach {
                enemyScore += (it.weight / 10).toInt().coerceAtLeast(1)
                activeUnits.remove(it)
            }

            // Score win condition check
            if (playerScore >= 25 || enemyScore >= 25) {
                isGameOver = true
                won = playerScore >= enemyScore
            }

            delay(16) // ~60fps
        }
    }

    // Timer countdown
    LaunchedEffect(isGameOver) {
        while (timeLeft > 0 && !isGameOver) {
            delay(1000)
            timeLeft--
        }
        if (!isGameOver) {
            isGameOver = true
            won = playerScore >= enemyScore
        }
    }

    fun spawnSheep(type: SheepType) {
        if (playerEnergy >= type.cost && !isGameOver) {
            playerEnergy -= type.cost
            activeUnits.add(
                SheepUnit(
                    id = nextUnitId++,
                    isPlayer = true,
                    lane = selectedLane,
                    positionX = 0.0f,
                    weight = type.weight,
                    speed = type.speed,
                    emoji = type.emoji,
                    color = type.color
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceVariant)
                        .testTag("exit_sheep_game_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Exit", tint = TextPrimary)
                }

                // Match Score Board
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CyberTeal)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$playerScore",
                            color = CyberTeal,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = " : ",
                            color = TextMuted,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$enemyScore",
                            color = NeonPink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "⏱️ ${timeLeft}s",
                            color = RadiantGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Opponent badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = opponentName,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "🐯", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3-Lane Battlefield
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF162521),
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF2C5E4E)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 4.dp)
                ) {
                    for (laneIdx in 0..2) {
                        val isLaneSelected = selectedLane == laneIdx
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isLaneSelected) Color(0xFF1E3F33) else Color(0xFF13221E)
                                )
                                .border(
                                    width = if (isLaneSelected) 2.dp else 1.dp,
                                    color = if (isLaneSelected) CyberTeal else Color(0xFF254B3E),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedLane = laneIdx }
                                .testTag("sheep_lane_$laneIdx")
                        ) {
                            // Lane Markings
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val laneWidth = size.width
                                val laneHeight = size.height

                                // Center Clash Line
                                drawLine(
                                    color = Color(0x33FFFFFF),
                                    start = Offset(laneWidth / 2, 0f),
                                    end = Offset(laneWidth / 2, laneHeight),
                                    strokeWidth = 2f
                                )
                            }

                            // Base Labels
                            Text(
                                text = "BASE",
                                color = CyberTeal.copy(alpha = 0.5f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 6.dp)
                            )
                            Text(
                                text = "GOAL",
                                color = NeonPink.copy(alpha = 0.5f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 6.dp)
                            )

                            // Render Units in this lane
                            val unitsInLane = activeUnits.filter { it.lane == laneIdx }
                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val maxWidthPx = maxWidth

                                unitsInLane.forEach { unit ->
                                    val offsetFraction = unit.positionX.coerceIn(0f, 1f)
                                    val xOffset = maxWidthPx * offsetFraction

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .offset(x = (xOffset - 17.dp).coerceAtLeast(0.dp))
                                            .align(Alignment.CenterStart)
                                            .clip(CircleShape)
                                            .background(if (unit.isPlayer) CyberTeal.copy(alpha = 0.25f) else NeonPink.copy(alpha = 0.25f))
                                            .border(
                                                1.5.dp,
                                                if (unit.isPlayer) CyberTeal else NeonPink,
                                                CircleShape
                                            )
                                    ) {
                                        Text(
                                            text = unit.emoji,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Energy Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.FlashOn,
                            contentDescription = "Energy",
                            tint = RadiantGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Energy: ${playerEnergy.toInt()} / 100",
                            color = RadiantGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Selected: Lane ${selectedLane + 1}",
                        color = CyberTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { playerEnergy / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = RadiantGold,
                    trackColor = DarkSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sheep Spawn Selector Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SheepType.values().forEach { type ->
                    val canAfford = playerEnergy >= type.cost
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (canAfford) DarkSurfaceVariant else DarkBg,
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            if (canAfford) type.color else TextMuted.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = canAfford && !isGameOver) { spawnSheep(type) }
                            .testTag("spawn_sheep_${type.name}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = type.emoji, fontSize = 22.sp)
                            Text(
                                text = type.title.split(" ").last(),
                                color = if (canAfford) TextPrimary else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "⚡${type.cost}",
                                    color = if (canAfford) RadiantGold else TextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // Game Over Overlay
        if (isGameOver) {
            Surface(
                color = DarkBg.copy(alpha = 0.92f),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (won) "🏆 VICTORY!" else "💥 DEFEAT!",
                        color = if (won) RadiantGold else NeonPink,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (won) "You dominated the battlefield!" else "Good fight! Try again with heavier rams!",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (won) RadiantGold else TextMuted),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Score", color = TextMuted, fontSize = 12.sp)
                                Text("$playerScore - $enemyScore", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Coins", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+250 🪙" else "+30 🪙", color = RadiantGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("XP", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+150 XP" else "+50 XP", color = CyberTeal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val earned = if (won) 250L else 30L
                            onGameOver(won, playerScore, earned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (won) RadiantGold else NeonViolet,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_sheep_reward_button")
                    ) {
                        Text("CLAIM REWARDS & CONTINUE", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
