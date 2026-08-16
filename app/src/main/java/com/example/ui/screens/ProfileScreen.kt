package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.VolumeUp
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
import com.example.model.UserProfile
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    repository: GameRepository,
    userProfile: UserProfile,
    onOpenSettings: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var isEditingName by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf<String?>(null) }
    var editedName by remember { mutableStateOf(userProfile.name) }
    var editedBio by remember { mutableStateOf(userProfile.bio) }
    val currentLang by repository.currentLanguage.collectAsState()

    val winRate = remember(userProfile) {
        if (userProfile.totalMatches == 0) "0%"
        else "${(userProfile.totalWins * 100) / userProfile.totalMatches}%"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg),
        contentPadding = PaddingValues(bottom = 90.dp, top = 12.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Brush.linearGradient(listOf(NeonViolet, RadiantGold))),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar with Level Ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonViolet, NeonPink)))
                            .border(3.dp, RadiantGold, CircleShape)
                    ) {
                        Text(
                            text = when (userProfile.avatarId) {
                                0 -> "🦁"
                                1 -> "🐯"
                                2 -> "👑"
                                3 -> "⚡"
                                4 -> "🎮"
                                5 -> "🔥"
                                6 -> "🦅"
                                7 -> "🥷"
                                8 -> "🧙"
                                else -> "🐉"
                            },
                            fontSize = 44.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = userProfile.name,
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { isEditingName = true },
                            modifier = Modifier.size(24.dp).testTag("edit_profile_btn")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = CyberTeal, modifier = Modifier.size(16.dp))
                        }
                    }

                    // Auth Provider Badge
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (userProfile.authProvider) {
                            "GOOGLE" -> Color(0xFF3C1F4A)
                            "FACEBOOK" -> Color(0xFF18386E)
                            else -> DarkSurfaceVariant
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = when (userProfile.authProvider) {
                                    "GOOGLE" -> "🔴 Google Verified"
                                    "FACEBOOK" -> "f Facebook Linked"
                                    "PHONE" -> "📱 Phone Verified"
                                    else -> "⚡ Guest Account"
                                },
                                color = RadiantGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = userProfile.bio,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // XP Level Bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Level ${userProfile.level}", color = CyberTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${userProfile.xp} / ${userProfile.xpToNextLevel} XP", color = TextMuted, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (userProfile.xp.toFloat() / userProfile.xpToNextLevel).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberTeal,
                            trackColor = DarkSurfaceVariant
                        )
                    }
                }
            }
        }

        // Safe Login & Connected Accounts Section
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🔒 Safe Login & Account Security",
                        color = RadiantGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "🛡️ 256-bit Safe",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B2766)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Google Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔴", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Google Account", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(userProfile.email ?: "Not linked", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                            if (userProfile.isGoogleLinked) {
                                Text("✓ Linked", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                OutlinedButton(
                                    onClick = { showLinkDialog = "GOOGLE" },
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("Link Google", fontSize = 11.sp, color = CyberTeal)
                                }
                            }
                        }

                        Divider(color = Color(0xFF2C1D4D), modifier = Modifier.padding(vertical = 10.dp))

                        // Facebook Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("f", color = Color(0xFF1877F2), fontWeight = FontWeight.Black, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Facebook Account", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(if (userProfile.isFacebookLinked) "Connected for friends" else "Sync with friends", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                            if (userProfile.isFacebookLinked) {
                                Text("✓ Linked", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Button(
                                    onClick = {
                                        repository.linkAccount("FACEBOOK", "fb_connected")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("Connect", fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }

                        Divider(color = Color(0xFF2C1D4D), modifier = Modifier.padding(vertical = 10.dp))

                        // Phone Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("📱", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Phone Number", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(userProfile.phoneNumber ?: "+880 1712-345678", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                            Text("✓ Verified", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Avatar Selector
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                Text(
                    text = "🎭 Choose Avatar",
                    color = RadiantGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(repository.avatars) { index, emoji ->
                        val isSelected = userProfile.avatarId == index
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) NeonViolet else DarkSurface)
                                .border(
                                    2.dp,
                                    if (isSelected) RadiantGold else Color(0xFF3B2766),
                                    CircleShape
                                )
                                .clickable {
                                    repository.updateProfile(userProfile.name, index, userProfile.bio)
                                }
                                .testTag("select_avatar_$index")
                        ) {
                            Text(text = emoji, fontSize = 26.sp)
                        }
                    }
                }
            }
        }

        // Stats Overview Grid
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                Text(
                    text = "📊 Battle Statistics",
                    color = CyberTeal,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Win Rate",
                        value = winRate,
                        color = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Total Matches",
                        value = "${userProfile.totalMatches}",
                        color = CyberTeal,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Total Victories",
                        value = "${userProfile.totalWins} Wins",
                        color = RadiantGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Win Streak",
                        value = "🔥 ${userProfile.winStreak}",
                        color = FlameOrange,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Badges Collection
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                Text(
                    text = "🏅 Badges & Trophies",
                    color = RadiantGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val badges = listOf(
                        "🐑 Sheep Legend",
                        "🗡️ Blade Maestro",
                        "🎲 Ludo King",
                        "🎙️ Voice Star"
                    )
                    badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold.copy(alpha = 0.4f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = badge,
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Settings, Language & Privacy Center
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                Text(
                    text = "⚙️ ${com.example.model.AppStrings.get("settings_title", currentLang)}",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B2766)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSettings() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(currentLang.flag, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "🌐 ${com.example.model.AppStrings.get("language_select", currentLang)}: ${currentLang.nativeName}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Privacy, Terms, Server Region & Cache",
                                    color = CyberTeal,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = { onOpenSettings() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberTeal, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Open", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Logout / Switch Account Button
        item {
            Column(modifier = Modifier.padding(top = 20.dp, start = 16.dp, end = 16.dp)) {
                OutlinedButton(
                    onClick = {
                        repository.logout()
                        onLogout()
                    },
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, NeonPink),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("logout_button")
                ) {
                    Text("🚪 ${com.example.model.AppStrings.get("logout_btn", currentLang)}", color = NeonPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }

    // Edit Profile Modal Dialog
    if (isEditingName) {
        AlertDialog(
            onDismissRequest = { isEditingName = false },
            containerColor = DarkSurface,
            title = {
                Text("Edit Profile", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Gamer Tag / Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyberTeal,
                            unfocusedBorderColor = TextMuted
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_name_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editedBio,
                        onValueChange = { editedBio = it },
                        label = { Text("Bio / Status") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyberTeal,
                            unfocusedBorderColor = TextMuted
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        repository.updateProfile(editedName.trim(), userProfile.avatarId, editedBio.trim())
                        isEditingName = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black),
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text("SAVE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditingName = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    // Link Google Dialog
    if (showLinkDialog == "GOOGLE") {
        var customEmail by remember { mutableStateOf("loveme19727723@gmail.com") }

        AlertDialog(
            onDismissRequest = { showLinkDialog = null },
            containerColor = DarkSurface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔴", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Link Google Account", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        "Link your Google account to save coins, achievements, and friends list securely in the cloud:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = customEmail,
                        onValueChange = { customEmail = it },
                        label = { Text("Google Email") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CyberTeal,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = CyberTeal,
                            unfocusedBorderColor = Color(0xFF3B2766)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        repository.linkAccount("GOOGLE", customEmail.ifBlank { "loveme19727723@gmail.com" })
                        showLinkDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black)
                ) {
                    Text("LINK NOW", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLinkDialog = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B2766)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, color = TextMuted, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Black)
        }
    }
}
