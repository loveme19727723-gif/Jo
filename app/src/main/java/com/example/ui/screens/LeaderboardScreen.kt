package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.LeaderboardEntry
import com.example.model.UserProfile
import com.example.ui.theme.*

@Composable
fun LeaderboardScreen(
    repository: GameRepository,
    userProfile: UserProfile,
    onChallengeUser: (LeaderboardEntry) -> Unit
) {
    var selectedTab by remember { mutableStateOf("Daily") }
    val leaderboard = remember(userProfile) { repository.getLeaderboard() }
    val tabs = listOf("Daily", "Weekly", "Champions 🏆")

    val top3 = leaderboard.take(3)
    val restRankings = leaderboard.drop(3)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp, top = 12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏆 Hall of Fame",
                    color = RadiantGold,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Top Desi Gamers & Arena Legends",
                    color = TextSecondary,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Tabs
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = selectedTab == tab
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) NeonViolet else Color.Transparent)
                                    .clickable { selectedTab = tab }
                                    .padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = tab,
                                    color = if (isSelected) Color.White else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Top 3 Podium (2nd, 1st, 3rd)
                if (top3.size >= 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // 2nd Place
                        PodiumColumn(
                            entry = top3[1],
                            crownEmoji = "🥈",
                            rankNumber = "2",
                            pillarHeight = 70.dp,
                            color = CyberTeal
                        )

                        // 1st Place
                        PodiumColumn(
                            entry = top3[0],
                            crownEmoji = "👑",
                            rankNumber = "1",
                            pillarHeight = 100.dp,
                            color = RadiantGold
                        )

                        // 3rd Place
                        PodiumColumn(
                            entry = top3[2],
                            crownEmoji = "🥉",
                            rankNumber = "3",
                            pillarHeight = 55.dp,
                            color = FlameOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Rest of the leaderboard list
        items(restRankings) { entry ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (entry.isCurrentUser) Color(0xFF2E1754) else DarkSurface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (entry.isCurrentUser) RadiantGold else Color(0xFF3B2766)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("rank_item_${entry.rank}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${entry.rank}",
                        color = if (entry.isCurrentUser) RadiantGold else TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.width(32.dp)
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                            .border(1.dp, CyberTeal, CircleShape)
                    ) {
                        Text(
                            text = when (entry.avatarId) {
                                0 -> "🦁"
                                1 -> "🐯"
                                2 -> "👑"
                                3 -> "⚡"
                                4 -> "🎮"
                                5 -> "🔥"
                                6 -> "🦅"
                                else -> "🥷"
                            },
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = entry.name,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.isCurrentUser) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(RadiantGold)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("YOU", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }

                        Text(
                            text = "${entry.badge} • ${entry.country}",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "🪙 ${formatPoints(entry.score)}",
                            color = RadiantGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Win: ${entry.winRate}",
                            color = NeonGreen,
                            fontSize = 10.sp
                        )
                    }

                    if (!entry.isCurrentUser) {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { onChallengeUser(entry) },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(NeonViolet)
                        ) {
                            Text("⚔️", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PodiumColumn(
    entry: LeaderboardEntry,
    crownEmoji: String,
    rankNumber: String,
    pillarHeight: androidx.compose.ui.unit.Dp,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(95.dp)
    ) {
        Text(text = crownEmoji, fontSize = 24.sp)

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(DarkSurfaceVariant, color.copy(alpha = 0.5f))))
                .border(2.dp, color, CircleShape)
        ) {
            Text(
                text = when (entry.avatarId) {
                    0 -> "🦁"
                    1 -> "🐯"
                    2 -> "👑"
                    3 -> "⚡"
                    4 -> "🎮"
                    5 -> "🔥"
                    6 -> "🦅"
                    else -> "🥷"
                },
                fontSize = 26.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = entry.name.split("_").first(),
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1
        )

        Text(
            text = "🪙 ${formatPoints(entry.score)}",
            color = RadiantGold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Pillar Base
        Surface(
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
            color = color.copy(alpha = 0.25f),
            border = androidx.compose.foundation.BorderStroke(1.dp, color),
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = rankNumber,
                    color = color,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

private fun formatPoints(points: Long): String {
    return when {
        points >= 1_000_000 -> String.format("%.1fM", points / 1_000_000.0)
        points >= 1_000 -> String.format("%.1fK", points / 1_000.0)
        else -> points.toString()
    }
}
