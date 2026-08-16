package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.GameItem
import com.example.model.UserProfile
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MatchmakingDialog(
    game: GameItem,
    userProfile: UserProfile,
    onMatchFound: (opponentName: String, opponentAvatar: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var searchState by remember { mutableStateOf("SEARCHING") } // SEARCHING, FOUND, LAUNCHING
    var opponentName by remember { mutableStateOf("Finding...") }
    var opponentAvatar by remember { mutableIntStateOf(1) }
    var ping by remember { mutableIntStateOf(32) }

    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rot"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val botNames = listOf(
        "Shakib_Pro_BD", "Kolkata_Rani", "Mirpur_Slayer", "Dhaka_Titan",
        "Bengal_Tiger", "Cyber_Desi_99", "Speedy_Rox", "Ludo_King_BD",
        "Desi_Ninja", "Chittagong_Hero"
    )

    LaunchedEffect(Unit) {
        // Ping fluctuation
        delay(600)
        ping = Random.nextInt(24, 48)
        delay(1400)
        opponentName = botNames[Random.nextInt(botNames.size)]
        opponentAvatar = Random.nextInt(0, 8)
        searchState = "FOUND"
        delay(1200)
        searchState = "LAUNCHING"
        delay(500)
        onMatchFound(opponentName, opponentAvatar)
    }

    Dialog(
        onDismissRequest = {
            if (searchState == "SEARCHING") onDismiss()
        },
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(2.dp, Brush.linearGradient(listOf(NeonViolet, CyberTeal))),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("matchmaking_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = game.emoji,
                            fontSize = 24.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = game.title,
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (searchState == "SEARCHING") {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp).testTag("cancel_matchmaking_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel", tint = TextMuted)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Ping & Region
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Ping",
                        tint = NeonGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Region: South Asia | $ping ms",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (searchState == "SEARCHING") {
                    // Radar Search Animation
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(160.dp)
                    ) {
                        // Outer rings
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .border(1.dp, CyberTeal.copy(alpha = 0.3f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .border(1.dp, NeonViolet.copy(alpha = 0.4f), CircleShape)
                        )

                        // Radar sweep
                        Box(
                            modifier = Modifier
                                .size(140.dp)
                                .rotate(radarRotation)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            Color.Transparent,
                                            CyberTeal.copy(alpha = 0.3f),
                                            NeonPink.copy(alpha = 0.6f)
                                        )
                                    ),
                                    CircleShape
                                )
                        )

                        // Center User
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonViolet, NeonPink)))
                                .border(2.dp, RadiantGold, CircleShape)
                        ) {
                            Text(
                                text = when (userProfile.avatarId) {
                                    0 -> "🦁"
                                    1 -> "🐯"
                                    2 -> "👑"
                                    3 -> "⚡"
                                    4 -> "🎮"
                                    5 -> "🔥"
                                    else -> "🦅"
                                },
                                fontSize = 28.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Finding live opponent...",
                        color = CyberTeal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Matching skill level & ping",
                        color = TextMuted,
                        fontSize = 12.sp
                    )

                } else {
                    // Match Found VS Clash Presentation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Player Card
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonViolet, NeonPink)))
                                    .border(2.dp, CyberTeal, CircleShape)
                            ) {
                                Text(
                                    text = when (userProfile.avatarId) {
                                        0 -> "🦁"
                                        1 -> "🐯"
                                        2 -> "👑"
                                        3 -> "⚡"
                                        4 -> "🎮"
                                        5 -> "🔥"
                                        else -> "🦅"
                                    },
                                    fontSize = 32.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = userProfile.name,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lvl ${userProfile.level}",
                                color = CyberTeal,
                                fontSize = 11.sp
                            )
                        }

                        // VS Badge
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(FlameOrange, NeonPink)))
                                .border(2.dp, RadiantGold, CircleShape)
                        ) {
                            Text(
                                text = "VS",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }

                        // Opponent Card
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonPink, FlameOrange)))
                                    .border(2.dp, RadiantGold, CircleShape)
                            ) {
                                Text(
                                    text = when (opponentAvatar) {
                                        0 -> "🐯"
                                        1 -> "🦁"
                                        2 -> "⚡"
                                        3 -> "🦅"
                                        4 -> "🥷"
                                        5 -> "🔥"
                                        6 -> "🧙"
                                        else -> "👑"
                                    },
                                    fontSize = 32.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = opponentName,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Lvl ${Random.nextInt(10, 18)}",
                                color = FlameOrange,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DarkSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🪙 Entry: ${game.entryFee}",
                                color = RadiantGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "🏆 Prize: ${game.prizePool} Coins",
                                color = NeonGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Match Starting...",
                        color = RadiantGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
