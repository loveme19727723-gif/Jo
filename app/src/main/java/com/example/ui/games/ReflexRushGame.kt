package com.example.ui.games

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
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
import kotlin.random.Random

data class ColorOrb(
    val name: String,
    val color: Color,
    val emoji: String
)

@Composable
fun ReflexRushGame(
    userProfile: UserProfile,
    opponentName: String,
    onGameOver: (won: Boolean, score: Int, coinsEarned: Long) -> Unit,
    onExit: () -> Unit
) {
    val colorOptions = listOf(
        ColorOrb("CYAN", CyberTeal, "💎"),
        ColorOrb("PINK", NeonPink, "💖"),
        ColorOrb("GOLD", RadiantGold, "⭐"),
        ColorOrb("GREEN", NeonGreen, "🍀")
    )

    var currentColor by remember { mutableStateOf(colorOptions.random()) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(1) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isGameOver by remember { mutableStateOf(false) }
    var tapPrompt by remember { mutableStateOf("TAP MATCHING COLOR!") }

    val infinitePulse = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infinitePulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "target_pulse"
    )

    // Countdown Timer
    LaunchedEffect(isGameOver) {
        while (timeLeft > 0 && !isGameOver) {
            delay(1000)
            timeLeft--
        }
        if (!isGameOver) {
            isGameOver = true
        }
    }

    fun onColorTapped(orb: ColorOrb) {
        if (isGameOver) return

        if (orb.name == currentColor.name) {
            score += 10 * combo
            combo = (combo + 1).coerceAtMost(8)
            tapPrompt = "PERFECT! 🔥 Combo x$combo"
            currentColor = colorOptions.random()
        } else {
            combo = 1
            tapPrompt = "MISS! Combo reset ⚠️"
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
                .padding(16.dp),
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
                        .testTag("exit_reflex_game_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Exit", tint = TextPrimary)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberTeal)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⏱️ ${timeLeft}s",
                            color = RadiantGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Score: $score",
                            color = CyberTeal,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant
                ) {
                    Text(
                        text = "x$combo",
                        color = NeonPink,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = tapPrompt,
                color = if (combo > 1) RadiantGold else TextSecondary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Central Target Orb
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(170.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(currentColor.color, currentColor.color.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
                    .border(3.dp, currentColor.color, CircleShape)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = currentColor.emoji, fontSize = 42.sp)
                    Text(
                        text = currentColor.name,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // 4 Quadrant Color Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (i in 0..1) {
                        val orb = colorOptions[i]
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(2.dp, orb.color),
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .clickable { onColorTapped(orb) }
                                .testTag("reflex_btn_${orb.name}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = orb.emoji, fontSize = 28.sp)
                                Text(
                                    text = orb.name,
                                    color = orb.color,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (i in 2..3) {
                        val orb = colorOptions[i]
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(2.dp, orb.color),
                            modifier = Modifier
                                .weight(1f)
                                .height(88.dp)
                                .clickable { onColorTapped(orb) }
                                .testTag("reflex_btn_${orb.name}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = orb.emoji, fontSize = 28.sp)
                                Text(
                                    text = orb.name,
                                    color = orb.color,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Game Over Overlay
        if (isGameOver) {
            val won = score >= 120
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
                        text = if (won) "⚡ LIGHTNING FAST!" else "⏱️ TIME'S UP!",
                        color = if (won) RadiantGold else CyberTeal,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Final Reflex Score: $score points",
                        color = TextSecondary,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Score", color = TextMuted, fontSize = 12.sp)
                                Text("$score", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Coins", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+190 🪙" else "+40 🪙", color = RadiantGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("XP", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+100 XP" else "+40 XP", color = CyberTeal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val earned = if (won) 190L else 40L
                            onGameOver(won, score, earned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RadiantGold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_reflex_reward_button")
                    ) {
                        Text("COLLECT REWARDS", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
