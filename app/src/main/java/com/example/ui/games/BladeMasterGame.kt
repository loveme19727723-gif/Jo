package com.example.ui.games

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BladeMasterGame(
    userProfile: UserProfile,
    opponentName: String,
    onGameOver: (won: Boolean, score: Int, coinsEarned: Long) -> Unit,
    onExit: () -> Unit
) {
    var stage by remember { mutableIntStateOf(1) }
    val totalStages = 3

    var targetRotation by remember { mutableFloatStateOf(0f) }
    var rotationSpeed by remember { mutableFloatStateOf(2.2f) } // degrees per frame
    var rotationDirection by remember { mutableFloatStateOf(1f) }

    val totalKnivesThisStage = remember(stage) { 6 + stage * 2 }
    var knivesLeft by remember { mutableIntStateOf(totalKnivesThisStage) }
    val stuckKnifeAngles = remember { mutableStateListOf<Float>() }

    var isGameOver by remember { mutableStateOf(false) }
    var wonGame by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var applesCollected by remember { mutableIntStateOf(0) }
    var screenShake by remember { mutableFloatStateOf(0f) }

    // Initialize initial stuck obstacles / apples for current stage
    LaunchedEffect(stage) {
        stuckKnifeAngles.clear()
        knivesLeft = totalKnivesThisStage
        // Pre-place 1 or 2 obstacle knives in higher stages
        if (stage > 1) {
            stuckKnifeAngles.add(Random.nextInt(0, 180).toFloat())
        }
        if (stage == 3) {
            stuckKnifeAngles.add(Random.nextInt(200, 340).toFloat())
        }
    }

    // Wheel rotation loop with dynamic speed variation
    LaunchedEffect(isGameOver) {
        if (isGameOver) return@LaunchedEffect

        var tick = 0
        while (isActive && !isGameOver) {
            targetRotation = (targetRotation + (rotationSpeed * rotationDirection)) % 360f

            // Dynamic change in speed / pause / reverse
            tick++
            if (tick % 120 == 0) {
                if (Random.nextBoolean()) {
                    rotationDirection *= -1f
                }
                rotationSpeed = Random.nextDouble(1.8, 3.8).toFloat()
            }

            if (screenShake > 0f) {
                screenShake = (screenShake - 0.5f).coerceAtLeast(0f)
            }

            delay(16)
        }
    }

    fun throwKnife() {
        if (isGameOver || knivesLeft <= 0) return

        // Knife is thrown from bottom (pointing up at 90 degrees relative to world)
        // Angle relative to the wheel's local rotation:
        val hitAngleOnWheel = (90f - targetRotation + 360f) % 360f

        // Check collision with existing knives (tolerance: ~15 degrees)
        val collision = stuckKnifeAngles.any { angle ->
            val diff = abs(angle - hitAngleOnWheel)
            val normalizedDiff = if (diff > 180f) 360f - diff else diff
            normalizedDiff < 16f
        }

        if (collision) {
            screenShake = 12f
            isGameOver = true
            wonGame = false
        } else {
            stuckKnifeAngles.add(hitAngleOnWheel)
            knivesLeft--
            score += 10 * stage

            // Check if stage cleared
            if (knivesLeft == 0) {
                if (stage < totalStages) {
                    stage++
                    score += 50
                } else {
                    isGameOver = true
                    wonGame = true
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { throwKnife() }
            .testTag("blade_game_tap_area")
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
                        .testTag("exit_blade_game_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, FlameOrange)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "STAGE $stage/$totalStages",
                            color = FlameOrange,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Score: $score",
                            color = RadiantGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🍎 $applesCollected",
                        color = NeonPink,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Main Rotating Chakra / Wheel Area
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(260.dp)
                    .offset(x = (sin(screenShake.toDouble()) * screenShake).dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val targetRadius = size.minDimension / 3.4f

                    rotate(targetRotation, center) {
                        // Wooden Wheel / Chakra background
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFFE76F51), Color(0xFF9D0208), Color(0xFF370617))
                            ),
                            radius = targetRadius,
                            center = center
                        )

                        // Outer metallic rim
                        drawCircle(
                            color = RadiantGold,
                            radius = targetRadius,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                        )

                        // Inner Chakra Spokes
                        for (i in 0 until 8) {
                            val spokeAngle = i * (360f / 8)
                            val rad = Math.toRadians(spokeAngle.toDouble())
                            drawLine(
                                color = Color(0x55FFD700),
                                start = center,
                                end = Offset(
                                    (center.x + targetRadius * cos(rad)).toFloat(),
                                    (center.y + targetRadius * sin(rad)).toFloat()
                                ),
                                strokeWidth = 3f
                            )
                        }

                        // Center boss emblem
                        drawCircle(
                            color = Color(0xFF100624),
                            radius = targetRadius * 0.3f,
                            center = center
                        )

                        // Draw stuck knives rotating with the wheel
                        stuckKnifeAngles.forEach { angleDeg ->
                            val rad = Math.toRadians(angleDeg.toDouble())
                            val bladeStartX = (center.x + targetRadius * cos(rad)).toFloat()
                            val bladeStartY = (center.y + targetRadius * sin(rad)).toFloat()
                            val bladeLength = 46f

                            val bladeEndX = (center.x + (targetRadius + bladeLength) * cos(rad)).toFloat()
                            val bladeEndY = (center.y + (targetRadius + bladeLength) * sin(rad)).toFloat()

                            // Knife blade
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(bladeStartX, bladeStartY),
                                end = Offset(bladeEndX, bladeEndY),
                                strokeWidth = 8f
                            )
                            // Knife hilt
                            drawLine(
                                color = RadiantGold,
                                start = Offset(
                                    (center.x + (targetRadius + bladeLength - 10f) * cos(rad)).toFloat(),
                                    (center.y + (targetRadius + bladeLength - 10f) * sin(rad)).toFloat()
                                ),
                                end = Offset(bladeEndX, bladeEndY),
                                strokeWidth = 14f
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom Knife Inventory indicator & Launcher Dagger
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Remaining Knife Daggers list
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    for (i in 0 until totalKnivesThisStage) {
                        val isAvailable = i < knivesLeft
                        Text(
                            text = "🗡️",
                            fontSize = 18.sp,
                            color = if (isAvailable) Color.Unspecified else TextMuted.copy(alpha = 0.2f),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }

                // Ready to throw Knife
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 70.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.verticalGradient(listOf(Color(0xFFF8F9FA), Color(0xFF6C757D), RadiantGold))
                        )
                        .border(1.dp, RadiantGold, RoundedCornerShape(6.dp))
                ) {}

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "TAP SCREEN TO THROW BLADE",
                    color = CyberTeal,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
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
                        text = if (wonGame) "👑 BLADE MASTER!" else "💥 BLADE CLASH!",
                        color = if (wonGame) RadiantGold else NeonPink,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (wonGame) "Cleared all 3 Chakra boss stages!" else "You hit another knife blade. Keep your focus sharp!",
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
                                Text("Score", color = TextMuted, fontSize = 12.sp)
                                Text("$score", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Coins", color = TextMuted, fontSize = 12.sp)
                                Text(if (wonGame) "+320 🪙" else "+40 🪙", color = RadiantGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("XP", color = TextMuted, fontSize = 12.sp)
                                Text(if (wonGame) "+180 XP" else "+60 XP", color = CyberTeal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val earned = if (wonGame) 320L else 40L
                            onGameOver(wonGame, score, earned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (wonGame) RadiantGold else FlameOrange,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_blade_reward_button")
                    ) {
                        Text("COLLECT REWARDS", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
