package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.model.AppLanguage
import com.example.model.AppStrings
import com.example.model.UserProfile
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    repository: GameRepository,
    userProfile: UserProfile,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val currentLang by repository.currentLanguage.collectAsState()
    val isOnline by repository.isOnline.collectAsState()
    val pingMs by repository.serverPingMs.collectAsState()
    val currentRegion by repository.serverRegion.collectAsState()

    var showLanguageModal by remember { mutableStateOf(false) }
    var showRegionModal by remember { mutableStateOf(false) }
    var showPrivacyModal by remember { mutableStateOf(false) }
    var showTermsModal by remember { mutableStateOf(false) }
    var showAntiCheatModal by remember { mutableStateOf(false) }
    var showSupportModal by remember { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    var soundEffects by remember { mutableStateOf(true) }
    var bgMusic by remember { mutableStateOf(true) }
    var vibration by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Surface(
                color = DarkSurface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = AppStrings.get("settings_title", currentLang),
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Settings, Privacy & Cloud Account",
                            color = CyberTeal,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Toast Alert if any
                if (toastMessage != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1E3A2B),
                            border = BorderStroke(1.dp, NeonGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✅", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(toastMessage!!, color = NeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // 1. Language Selection (All Countries)
                item {
                    SettingsSectionCard(title = "🌐 ${AppStrings.get("language_select", currentLang)}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showLanguageModal = true }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(currentLang.flag, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${currentLang.nativeName} (${currentLang.displayName})",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Tap to switch to any country language",
                                        color = TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text("Change >", color = CyberTeal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // 2. Real-Time Online Server & Connection
                item {
                    SettingsSectionCard(title = "📶 Online Multiplay & Server Region") {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isOnline) NeonGreen else NeonPink)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isOnline) "🟢 Live Server Online" else "🔴 Offline (Game Paused)",
                                            color = if (isOnline) NeonGreen else NeonPink,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "Latency: ${pingMs}ms • 100% Anti-Cheat Sync",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF1F2F40),
                                    border = BorderStroke(1.dp, CyberTeal),
                                    modifier = Modifier.clickable { showRegionModal = true }
                                ) {
                                    Text(
                                        text = currentRegion,
                                        color = CyberTeal,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Audio & Haptics
                item {
                    SettingsSectionCard(title = "🔊 Sound & Vibration") {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(AppStrings.get("sound_fx", currentLang), color = TextPrimary, fontSize = 13.sp)
                                Switch(
                                    checked = soundEffects,
                                    onCheckedChange = { soundEffects = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = RadiantGold, checkedTrackColor = Color(0xFF5C4700))
                                )
                            }
                            HorizontalDivider(color = Color(0xFF2B1C47), modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(AppStrings.get("bg_music", currentLang), color = TextPrimary, fontSize = 13.sp)
                                Switch(
                                    checked = bgMusic,
                                    onCheckedChange = { bgMusic = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = CyberTeal, checkedTrackColor = Color(0xFF004D40))
                                )
                            }
                        }
                    }
                }

                // 4. Privacy, Security & Anti-Cheat Policies
                item {
                    SettingsSectionCard(title = "🛡️ Privacy, Terms & Safe Gaming") {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            SettingsClickableRow(
                                icon = Icons.Default.PrivacyTip,
                                title = AppStrings.get("privacy_policy", currentLang),
                                subtitle = "How we protect your account, email & game data",
                                onClick = { showPrivacyModal = true }
                            )
                            HorizontalDivider(color = Color(0xFF2B1C47))
                            SettingsClickableRow(
                                icon = Icons.Default.Description,
                                title = AppStrings.get("terms_service", currentLang),
                                subtitle = "User agreements, coin rules and fair gameplay",
                                onClick = { showTermsModal = true }
                            )
                            HorizontalDivider(color = Color(0xFF2B1C47))
                            SettingsClickableRow(
                                icon = Icons.Default.Gavel,
                                title = AppStrings.get("community_guidelines", currentLang),
                                subtitle = "Zero tolerance for toxicity & automated bots",
                                onClick = { showAntiCheatModal = true }
                            )
                            HorizontalDivider(color = Color(0xFF2B1C47))
                            SettingsClickableRow(
                                icon = Icons.AutoMirrored.Filled.Help,
                                title = AppStrings.get("help_support", currentLang),
                                subtitle = "Contact moderation team & report players",
                                onClick = { showSupportModal = true }
                            )
                        }
                    }
                }

                // 5. Cache & Data Storage
                item {
                    SettingsSectionCard(title = "🧹 Memory & Storage") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val freed = repository.clearAppCache()
                                    toastMessage = "Cache cleaned successfully ($freed MB freed)!"
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(AppStrings.get("clear_cache", currentLang), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Clears temporary replay and avatar thumbnails", color = TextMuted, fontSize = 11.sp)
                            }
                            Button(
                                onClick = {
                                    val freed = repository.clearAppCache()
                                    toastMessage = "Cache cleaned successfully ($freed MB freed)!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1A47)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Clear 42MB", color = CyberTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 6. Account Actions: Logout & Delete
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Logout Button
                        Button(
                            onClick = { showLogoutConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF331626)),
                            border = BorderStroke(1.dp, NeonPink),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_logout_settings")
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = NeonPink, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(AppStrings.get("logout_btn", currentLang), color = NeonPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Delete Account (GDPR Compliance)
                        TextButton(
                            onClick = { showDeleteAccountConfirm = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⚠️ ${AppStrings.get("delete_account", currentLang)}",
                                color = TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // MODAL 1: Language Selector (All Languages)
        if (showLanguageModal) {
            AlertDialog(
                onDismissRequest = { showLanguageModal = false },
                containerColor = DarkSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🌐", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select Language (ভাষা নির্বাচন)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(AppLanguage.values().size) { idx ->
                            val lang = AppLanguage.values()[idx]
                            val isSelected = lang == currentLang
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF2E1A47) else DarkBg,
                                border = BorderStroke(1.dp, if (isSelected) RadiantGold else Color(0xFF332057)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        repository.setLanguage(lang)
                                        showLanguageModal = false
                                        toastMessage = "Language switched to ${lang.displayName}!"
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(lang.flag, fontSize = 22.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(lang.nativeName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(lang.displayName, color = TextMuted, fontSize = 11.sp)
                                        }
                                    }
                                    if (isSelected) {
                                        Text("✓ Active", color = RadiantGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageModal = false }) {
                        Text("Close", color = TextMuted)
                    }
                }
            )
        }

        // MODAL 2: Server Region Selector
        if (showRegionModal) {
            AlertDialog(
                onDismissRequest = { showRegionModal = false },
                containerColor = DarkSurface,
                title = {
                    Text("Select Multiplayer Server", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Asia (Dhaka - SG)" to "18-35 ms (Optimal)",
                            "Asia Pacific (Singapore)" to "45-70 ms",
                            "Europe (Frankfurt)" to "120-150 ms",
                            "Americas (Virginia)" to "180-220 ms"
                        ).forEach { (region, latency) ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (currentRegion == region) Color(0xFF2E1A47) else DarkBg,
                                border = BorderStroke(1.dp, if (currentRegion == region) CyberTeal else Color(0xFF332057)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        repository.setServerRegion(region)
                                        showRegionModal = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(region, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(latency, color = if (latency.contains("Optimal")) NeonGreen else TextMuted, fontSize = 11.sp)
                                    }
                                    if (currentRegion == region) {
                                        Text("✓ Connected", color = CyberTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showRegionModal = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        // MODAL 3: Privacy Policy Dialog
        if (showPrivacyModal) {
            AlertDialog(
                onDismissRequest = { showPrivacyModal = false },
                containerColor = Color(0xFF1F1133),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🛡️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Privacy Policy (গোপনীয়তা নীতি)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 350.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("Effective Date: 2026-2027", color = RadiantGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1. Data Collection & Security:\nDesiGamers collects strictly your username, avatar preferences, and Google/Facebook authentication tokens solely for multiplayer match ranking and cloud-saved coin balance.\n\n" +
                                    "2. Voice Chat Privacy:\nMicrophone audio streams in party lounges are processed transiently in real-time. We NEVER store, record, or sell voice conversations.\n\n" +
                                    "3. 256-Bit SSL Encryption:\nAll game events, coin rewards, and match validations use secure HTTPS/WSS protocols to prevent unauthorized access.\n\n" +
                                    "4. Account Deletion:\nYou have full authority under GDPR to permanently erase your data and account at any time via Settings.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showPrivacyModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal, contentColor = Color.Black)
                    ) {
                        Text("I UNDERSTAND", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // MODAL 4: Terms of Service
        if (showTermsModal) {
            AlertDialog(
                onDismissRequest = { showTermsModal = false },
                containerColor = Color(0xFF1F1133),
                title = {
                    Text("Terms of Service", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "By accessing DesiGamers, you agree to:\n\n" +
                                    "• Play fairly in all 1v1 mini-games without external cheats or automated scripts.\n" +
                                    "• Virtual coins and diamonds are in-game tokens for amusement only and hold no real-world cash equivalence.\n" +
                                    "• Respect all fellow players in World Chat and Party Lounges.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showTermsModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black)
                    ) {
                        Text("ACCEPT", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // MODAL 5: Anti-Cheat & Fair Play
        if (showAntiCheatModal) {
            AlertDialog(
                onDismissRequest = { showAntiCheatModal = false },
                containerColor = Color(0xFF1F1133),
                title = {
                    Text("⚔️ Anti-Cheat Fair Play Guarantee", color = RadiantGold, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        text = "DesiGamers runs a real-time server verification algorithm on every sheep tap, fruit slice, and knife throw.\n\n" +
                                "Violations resulting in immediate permanent bans:\n" +
                                "❌ Auto-clickers or memory modifying tools\n" +
                                "❌ Coin transferring exploits\n" +
                                "❌ Harassment in World Chat or Voice Lounges",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showAntiCheatModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = RadiantGold, contentColor = Color.Black)
                    ) {
                        Text("GOT IT", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // MODAL 6: 24/7 Support Dialog
        if (showSupportModal) {
            var reportIssueText by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showSupportModal = false },
                containerColor = DarkSurface,
                title = {
                    Text("24/7 Player Support", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column {
                        Text("Describe any issue or report a player for review:", color = TextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = reportIssueText,
                            onValueChange = { reportIssueText = it },
                            placeholder = { Text("e.g. Lost match connection, unfair behavior...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = CyberTeal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            toastMessage = "Support ticket submitted! Ticket #DG-${System.currentTimeMillis() % 10000}"
                            showSupportModal = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal, contentColor = Color.Black)
                    ) {
                        Text("SUBMIT TICKET", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSupportModal = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        // MODAL 7: Logout Confirmation
        if (showLogoutConfirm) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                containerColor = DarkSurface,
                title = {
                    Text("Confirm Logout", color = TextPrimary, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        "Are you sure you want to log out from this device? Your coins and profile are safely saved in Google/Facebook cloud.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.logout()
                            showLogoutConfirm = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonPink)
                    ) {
                        Text("LOG OUT", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutConfirm = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        // MODAL 8: Delete Account Confirmation
        if (showDeleteAccountConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteAccountConfirm = false },
                containerColor = Color(0xFF280B18),
                title = {
                    Text("⚠️ Delete Account Permanently?", color = NeonPink, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        "This will permanently erase your coins, tournament badges, and friends list. This action CANNOT be undone.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            repository.deleteAccount()
                            showDeleteAccountConfirm = false
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("PERMANENTLY DELETE", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteAccountConfirm = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, Color(0xFF2C1D4D)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(4.dp)) {
            Text(
                text = title,
                color = RadiantGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 4.dp)
            )
            content()
        }
    }
}

@Composable
fun SettingsClickableRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = title, tint = CyberTeal, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(subtitle, color = TextMuted, fontSize = 11.sp)
            }
        }
        Text(">", color = TextMuted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
