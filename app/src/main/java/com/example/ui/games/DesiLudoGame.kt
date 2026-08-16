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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class LudoToken(
    val id: Int,
    val isPlayer: Boolean,
    var position: Int = -1 // -1 = Base, 0..15 = Track, 16 = Home
)

@Composable
fun DesiLudoGame(
    userProfile: UserProfile,
    opponentName: String,
    onGameOver: (won: Boolean, score: Int, coinsEarned: Long) -> Unit,
    onExit: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var isPlayerTurn by remember { mutableStateOf(true) }
    var diceValue by remember { mutableIntStateOf(6) }
    var isRolling by remember { mutableStateOf(false) }

    val playerTokens = remember {
        mutableStateListOf(
            LudoToken(1, true, -1),
            LudoToken(2, true, -1),
            LudoToken(3, true, -1)
        )
    }

    val enemyTokens = remember {
        mutableStateListOf(
            LudoToken(1, false, -1),
            LudoToken(2, false, -1),
            LudoToken(3, false, -1)
        )
    }

    var isGameOver by remember { mutableStateOf(false) }
    var wonGame by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Your Turn! Roll the dice 🎲") }

    val diceRotation = remember { Animatable(0f) }

    fun checkWin() {
        val playerHomeCount = playerTokens.count { it.position >= 16 }
        val enemyHomeCount = enemyTokens.count { it.position >= 16 }

        if (playerHomeCount >= 2) {
            isGameOver = true
            wonGame = true
        } else if (enemyHomeCount >= 2) {
            isGameOver = true
            wonGame = false
        }
    }

    fun moveToken(token: LudoToken, roll: Int) {
        if (token.position == -1) {
            if (roll == 6) {
                token.position = 0
                statusMessage = if (token.isPlayer) "Token entered the track!" else "$opponentName deployed a token!"
            }
        } else if (token.position in 0..15) {
            val newPos = token.position + roll
            if (newPos >= 16) {
                token.position = 16
                statusMessage = if (token.isPlayer) "🎉 Token reached Home!" else "$opponentName reached Home!"
            } else {
                token.position = newPos
                // Check capture (if not safe star spot at pos 0 or 8)
                if (token.isPlayer && newPos != 0 && newPos != 8) {
                    val hitEnemy = enemyTokens.find { it.position == newPos }
                    if (hitEnemy != null) {
                        hitEnemy.position = -1
                        statusMessage = "💥 You captured $opponentName's token!"
                    }
                } else if (!token.isPlayer && newPos != 0 && newPos != 8) {
                    val hitPlayer = playerTokens.find { it.position == newPos }
                    if (hitPlayer != null) {
                        hitPlayer.position = -1
                        statusMessage = "⚠️ $opponentName captured your token!"
                    }
                }
            }
        }
        checkWin()
    }

    fun doEnemyTurn() {
        coroutineScope.launch {
            delay(800)
            isRolling = true
            diceRotation.animateTo(diceRotation.value + 360f, animationSpec = tween(400))
            diceValue = Random.nextInt(1, 7)
            isRolling = false

            val roll = diceValue
            statusMessage = "$opponentName rolled $roll 🎲"

            delay(600)
            // AI chooses best token to move
            val activeToken = enemyTokens.find { it.position in 0..15 }
            val baseToken = enemyTokens.find { it.position == -1 }

            if (roll == 6 && baseToken != null && (activeToken == null || Random.nextBoolean())) {
                moveToken(baseToken, roll)
            } else if (activeToken != null) {
                moveToken(activeToken, roll)
            } else if (baseToken != null && roll == 6) {
                moveToken(baseToken, roll)
            }

            delay(500)
            if (!isGameOver) {
                isPlayerTurn = true
                statusMessage = "Your turn! Roll the dice 🎲"
            }
        }
    }

    fun onPlayerRollDice() {
        if (!isPlayerTurn || isRolling || isGameOver) return

        coroutineScope.launch {
            isRolling = true
            diceRotation.animateTo(diceRotation.value + 360f, animationSpec = tween(400))
            diceValue = Random.nextInt(1, 7)
            isRolling = false

            val roll = diceValue
            statusMessage = "You rolled $roll!"

            // Check if player has movable tokens
            val movableTokens = playerTokens.filter {
                (it.position == -1 && roll == 6) || (it.position in 0..15)
            }

            if (movableTokens.isEmpty()) {
                statusMessage = "No valid move. Turn passing..."
                delay(800)
                isPlayerTurn = false
                doEnemyTurn()
            } else if (movableTokens.size == 1) {
                delay(400)
                moveToken(movableTokens.first(), roll)
                delay(600)
                if (roll != 6 && !isGameOver) {
                    isPlayerTurn = false
                    doEnemyTurn()
                } else if (!isGameOver) {
                    statusMessage = "Rolled a 6! Roll again 🎲"
                }
            } else {
                statusMessage = "Tap a token to move it!"
            }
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
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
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
                        .testTag("exit_ludo_game_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Exit", tint = TextPrimary)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DESI LUDO 1v1",
                            color = RadiantGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Rival: $opponentName", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Status Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusMessage,
                    color = CyberTeal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ludo Track Board
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF3D2766)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Enemy Base Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$opponentName's Base 🔴",
                            color = NeonPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            enemyTokens.forEach { token ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (token.position == -1) NeonPink else DarkSurfaceVariant)
                                        .border(1.dp, NeonPink, CircleShape)
                                ) {
                                    Text(
                                        text = if (token.position >= 16) "🏆" else if (token.position == -1) "♟️" else "${token.position}",
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Circular / Grid Sprint Track Cells (16 Track Steps)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (row in 0..3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (col in 0..3) {
                                    val cellIndex = row * 4 + col
                                    val isSafe = cellIndex == 0 || cellIndex == 8
                                    val hasPlayerToken = playerTokens.find { it.position == cellIndex }
                                    val hasEnemyToken = enemyTokens.find { it.position == cellIndex }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSafe -> RadiantGold.copy(alpha = 0.2f)
                                                    cellIndex % 2 == 0 -> Color(0xFF26184F)
                                                    else -> Color(0xFF1E1340)
                                                }
                                            )
                                            .border(
                                                1.dp,
                                                if (isSafe) RadiantGold else Color(0xFF4A3870),
                                                RoundedCornerShape(10.dp)
                                            )
                                    ) {
                                        if (isSafe && hasPlayerToken == null && hasEnemyToken == null) {
                                            Text("⭐", fontSize = 14.sp)
                                        }

                                        if (hasPlayerToken != null) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(CyberTeal)
                                                    .border(2.dp, Color.White, CircleShape)
                                                    .clickable {
                                                        if (isPlayerTurn && !isRolling) {
                                                            moveToken(hasPlayerToken, diceValue)
                                                            if (diceValue != 6 && !isGameOver) {
                                                                isPlayerTurn = false
                                                                doEnemyTurn()
                                                            }
                                                        }
                                                    }
                                            ) {
                                                Text("🟢", fontSize = 14.sp)
                                            }
                                        } else if (hasEnemyToken != null) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(NeonPink)
                                                    .border(2.dp, Color.White, CircleShape)
                                            ) {
                                                Text("🔴", fontSize = 14.sp)
                                            }
                                        } else {
                                            Text(
                                                text = "${cellIndex + 1}",
                                                color = TextMuted.copy(alpha = 0.4f),
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Player Base Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Base (Home: ${playerTokens.count { it.position >= 16 }}/2)",
                            color = CyberTeal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            playerTokens.forEach { token ->
                                val canDeploy = isPlayerTurn && token.position == -1 && diceValue == 6 && !isRolling
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (token.position == -1) CyberTeal else DarkSurfaceVariant)
                                        .border(
                                            2.dp,
                                            if (canDeploy) RadiantGold else CyberTeal,
                                            CircleShape
                                        )
                                        .clickable(enabled = canDeploy) {
                                            moveToken(token, diceValue)
                                            statusMessage = "Deployed token to track!"
                                        }
                                        .testTag("player_token_${token.id}")
                                ) {
                                    Text(
                                        text = if (token.position >= 16) "🏆" else if (token.position == -1) "♟️" else "${token.position}",
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dice Roller Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .rotate(diceRotation.value)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                if (isPlayerTurn) listOf(RadiantGold, FlameOrange) else listOf(DarkSurfaceVariant, DarkCardBg)
                            )
                        )
                        .border(
                            2.dp,
                            if (isPlayerTurn) Color.White else TextMuted,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable(enabled = isPlayerTurn && !isRolling && !isGameOver) {
                            onPlayerRollDice()
                        }
                        .testTag("roll_ludo_dice_button")
                ) {
                    Text(
                        text = when (diceValue) {
                            1 -> "⚀"
                            2 -> "⚁"
                            3 -> "⚂"
                            4 -> "⚃"
                            5 -> "⚄"
                            else -> "⚅"
                        },
                        fontSize = 48.sp,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = { onPlayerRollDice() },
                    enabled = isPlayerTurn && !isRolling && !isGameOver,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RadiantGold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (isRolling) "Rolling..." else if (isPlayerTurn) "ROLL DICE 🎲" else "Opponent Turn...",
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Game Over Overlay
        if (isGameOver) {
            Surface(
                color = DarkBg.copy(alpha = 0.94f),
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
                        text = if (wonGame) "🏆 LUDO VICTORY!" else "🎲 MATCH OVER",
                        color = if (wonGame) RadiantGold else NeonPink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (wonGame) "You brought 2 tokens safely Home!" else "$opponentName reached Home first!",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (wonGame) RadiantGold else FlameOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Tokens Home", color = TextMuted, fontSize = 12.sp)
                                Text("${playerTokens.count { it.position >= 16 }} / 2", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Coins", color = TextMuted, fontSize = 12.sp)
                                Text(if (wonGame) "+380 🪙" else "+50 🪙", color = RadiantGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("XP", color = TextMuted, fontSize = 12.sp)
                                Text(if (wonGame) "+200 XP" else "+75 XP", color = CyberTeal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val earned = if (wonGame) 380L else 50L
                            onGameOver(wonGame, 100, earned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (wonGame) RadiantGold else NeonViolet,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_ludo_reward_button")
                    ) {
                        Text("COLLECT REWARDS", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
