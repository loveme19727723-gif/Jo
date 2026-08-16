package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.GameRepository
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DailySpinDialog(
    repository: GameRepository,
    onDismiss: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var isSpinning by remember { mutableStateOf(false) }
    var wonPrize by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val rotationAngle = remember { Animatable(0f) }

    val segments = listOf(
        "500" to Color(0xFF6A0DAD),
        "1000" to Color(0xFF00B4D8),
        "10 💎" to Color(0xFFFF007A),
        "2500" to Color(0xFFFFB703),
        "5000" to Color(0xFF06D6A0),
        "50 💎" to Color(0xFF7209B7),
        "👑" to Color(0xFFFB5607),
        "JACKPOT" to Color(0xFFFFD700)
    )

    fun startSpin() {
        if (isSpinning) return
        isSpinning = true
        wonPrize = null

        coroutineScope.launch {
            val fullRounds = Random.nextInt(5, 9) * 360
            val targetPrizeIndex = Random.nextInt(segments.size)
            val segmentDegree = 360f / segments.size
            val targetAngle = fullRounds + (targetPrizeIndex * segmentDegree) + (segmentDegree / 2)

            rotationAngle.animateTo(
                targetValue = rotationAngle.value + targetAngle,
                animationSpec = tween(
                    durationMillis = 3500,
                    easing = FastOutSlowInEasing
                )
            )

            val result = repository.spinLuckyWheel()
            wonPrize = result
            isSpinning = false
        }
    }

    Dialog(onDismissRequest = { if (!isSpinning) onDismiss() }) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, Brush.linearGradient(listOf(RadiantGold, NeonPink))),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("daily_spin_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎡 Desi Lucky Wheel",
                        color = RadiantGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSpinning,
                        modifier = Modifier.size(32.dp).testTag("close_spin_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Text(
                    text = "Spin daily for free Coins, Diamonds & Rare Frames!",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Wheel Container
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(230.dp)
                        .padding(8.dp)
                ) {
                    // Outer golden border
                    Box(
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(RadiantGold, FlameOrange)))
                    )

                    // Wheel Canvas
                    Canvas(
                        modifier = Modifier
                            .size(210.dp)
                            .rotate(rotationAngle.value)
                    ) {
                        val radius = size.minDimension / 2
                        val center = Offset(size.width / 2, size.height / 2)
                        val anglePerSlice = 360f / segments.size

                        for (i in segments.indices) {
                            val startAngle = i * anglePerSlice
                            drawArc(
                                color = segments[i].second,
                                startAngle = startAngle,
                                sweepAngle = anglePerSlice,
                                useCenter = true,
                                size = Size(size.width, size.height),
                                topLeft = Offset(0f, 0f)
                            )
                        }
                    }

                    // Center Hub
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(DarkBg)
                            .border(2.dp, RadiantGold, CircleShape)
                    ) {
                        Text(
                            text = "🎁",
                            fontSize = 20.sp
                        )
                    }

                    // Top Pointer
                    Canvas(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = (-4).dp)
                    ) {
                        val path = Path().apply {
                            moveTo(size.width / 2, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, color = RadiantGold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Won Prize Announcement
                if (wonPrize != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎉 YOU WON!",
                                color = RadiantGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            Text(
                                text = wonPrize!!.first,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // Spin Button
                Button(
                    onClick = { startSpin() },
                    enabled = !isSpinning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RadiantGold,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_spin_action_button")
                ) {
                    Text(
                        text = if (isSpinning) "Spinning..." else "SPIN FOR FREE! 🎰",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
