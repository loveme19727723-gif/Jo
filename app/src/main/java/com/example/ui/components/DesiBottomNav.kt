package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class DesiScreen(val title: String, val subtitle: String, val icon: ImageVector, val tag: String) {
    GAMES("Games", "গেমস", Icons.Default.SportsEsports, "nav_games"),
    WORLD_CHAT("Chat", "চ্যাট", Icons.Default.ChatBubble, "nav_world_chat"),
    ROOMS("Party", "পার্টি", Icons.Default.Mic, "nav_rooms"),
    LEADERBOARD("Rank", "র‌্যাঙ্ক", Icons.Default.EmojiEvents, "nav_leaderboard"),
    PROFILE("Me", "প্রোফাইল", Icons.Default.Person, "nav_profile")
}

@Composable
fun DesiBottomNav(
    currentScreen: DesiScreen,
    language: com.example.model.AppLanguage = com.example.model.AppLanguage.BANGLA,
    onScreenSelected: (DesiScreen) -> Unit
) {
    Surface(
        color = DarkSurface,
        tonalElevation = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DesiScreen.values().forEach { screen ->
                val selected = currentScreen == screen
                val tintColor by animateColorAsState(
                    targetValue = if (selected) CyberTeal else TextMuted,
                    label = "nav_tint"
                )

                val displayTitle = when (screen) {
                    DesiScreen.GAMES -> com.example.model.AppStrings.get("nav_games", language)
                    DesiScreen.WORLD_CHAT -> com.example.model.AppStrings.get("nav_chat", language)
                    DesiScreen.ROOMS -> com.example.model.AppStrings.get("nav_party", language)
                    DesiScreen.LEADERBOARD -> com.example.model.AppStrings.get("nav_rank", language)
                    DesiScreen.PROFILE -> com.example.model.AppStrings.get("nav_me", language)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple()
                        ) { onScreenSelected(screen) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag(screen.tag)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .then(
                                if (selected) {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(NeonViolet.copy(alpha = 0.6f), Color.Transparent)
                                            )
                                        )
                                } else Modifier
                            )
                    ) {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = displayTitle,
                            tint = tintColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = displayTitle,
                        color = tintColor,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .size(width = 16.dp, height = 3.dp)
                                .clip(CircleShape)
                                .background(CyberTeal)
                        )
                    }
                }
            }
        }
    }
}
