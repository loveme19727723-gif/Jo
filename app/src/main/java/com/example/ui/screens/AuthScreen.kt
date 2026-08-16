package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameRepository
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    repository: GameRepository,
    onLoginSuccess: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var showGoogleDialog by remember { mutableStateOf(false) }
    var showFacebookDialog by remember { mutableStateOf(false) }
    var showPhoneDialog by remember { mutableStateOf(false) }
    var isAuthenticating by remember { mutableStateOf(false) }
    var authSuccessMessage by remember { mutableStateOf<String?>(null) }

    // Pulsing animation for logo
    val infiniteTransition = rememberInfiniteTransition(label = "auth_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F081D),
                        Color(0xFF1B0F33),
                        Color(0xFF120824)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top App Brand Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 28.dp)
            ) {
                // Game floating badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(90.dp)
                        .scale(pulseScale)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(NeonViolet, NeonPink, RadiantGold)))
                        .border(2.5.dp, RadiantGold, RoundedCornerShape(26.dp))
                ) {
                    Text(text = "🎮", fontSize = 46.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "DesiGamers",
                    color = TextPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Original Hago Style Mini-Games & Voice Party",
                    color = RadiantGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Mini Game Icons Row
                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("🐑", "🗡️", "🎲", "⚡", "🎙️").forEach { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B2766)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }

            // Middle: Authentication Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Google Safe Login Button (Original Google Brand Style)
                Button(
                    onClick = { showGoogleDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFFFFF),
                        contentColor = Color(0xFF1F1F1F)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_login_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "🔴", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            color = Color(0xFF1F1F1F),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "🔒", fontSize = 13.sp)
                    }
                }

                // 2. Facebook Safe Login Button (Original Facebook Brand Style)
                Button(
                    onClick = { showFacebookDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1877F2),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("facebook_login_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "f",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Continue with Facebook",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 3. Quick Phone / OTP Login Button
                OutlinedButton(
                    onClick = { showPhoneDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CyberTeal),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberTeal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("phone_login_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = "Phone", tint = CyberTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Phone Number",
                            color = CyberTeal,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 4. Guest Play
                TextButton(
                    onClick = {
                        repository.loginAsGuest()
                        onLoginSuccess()
                    },
                    modifier = Modifier.testTag("guest_login_button")
                ) {
                    Text(
                        text = "⚡ Instant Play as Guest (No Registration)",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Bottom Security & Compliance Footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = "Safe Login",
                        tint = NeonGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "100% Safe Login & Anti-Cheat Verified",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "By signing in, you agree to DesiGamers Terms of Service & Privacy Policy",
                    color = TextMuted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Google Login Simulation Modal
        if (showGoogleDialog) {
            AlertDialog(
                onDismissRequest = { if (!isAuthenticating) showGoogleDialog = false },
                containerColor = Color(0xFF22163B),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🔴", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Google One-Tap Safe Sign In", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Choose a Google Account to sign in with DesiGamers securely with cloud save enabled:",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Google Account Option 1 (User's Verified Account)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isAuthenticating = true
                                    coroutineScope.launch {
                                        delay(600)
                                        repository.loginWithGoogle(
                                            email = "loveme19727723@gmail.com",
                                            displayName = "Gamer Desi Pro",
                                            avatarId = 0
                                        )
                                        isAuthenticating = false
                                        showGoogleDialog = false
                                        onLoginSuccess()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(NeonViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🦁", fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Gamer Desi Pro", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("✓ Verified", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text("loveme19727723@gmail.com", color = CyberTeal, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Google Account Option 2
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isAuthenticating = true
                                    coroutineScope.launch {
                                        delay(600)
                                        repository.loginWithGoogle(
                                            email = "gamer.desi@gmail.com",
                                            displayName = "Sabbir Ahmed",
                                            avatarId = 1
                                        )
                                        isAuthenticating = false
                                        showGoogleDialog = false
                                        onLoginSuccess()
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(NeonPink),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🐯", fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Sabbir Ahmed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("gamer.desi@gmail.com", color = TextMuted, fontSize = 11.sp)
                                }
                            }
                        }

                        if (isAuthenticating) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = RadiantGold)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Securing connection...", color = RadiantGold, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showGoogleDialog = false }, enabled = !isAuthenticating) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        // Facebook Login Modal
        if (showFacebookDialog) {
            AlertDialog(
                onDismissRequest = { if (!isAuthenticating) showFacebookDialog = false },
                containerColor = Color(0xFF1E2640),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("f", color = Color(0xFF1877F2), fontWeight = FontWeight.Black, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Facebook Login", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "DesiGamers will receive your name and profile picture to connect you with Facebook gaming buddies.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("👑", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Log in as Tanvir Hossain", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Connected with Facebook", color = Color(0xFF1877F2), fontSize = 11.sp)
                                }
                            }
                        }

                        if (isAuthenticating) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color(0xFF1877F2))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Logging in with Facebook...", color = TextPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            isAuthenticating = true
                            coroutineScope.launch {
                                delay(800)
                                repository.loginWithFacebook("Tanvir_FB_King", avatarId = 2)
                                isAuthenticating = false
                                showFacebookDialog = false
                                onLoginSuccess()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                        enabled = !isAuthenticating
                    ) {
                        Text("Continue as Tanvir", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showFacebookDialog = false }, enabled = !isAuthenticating) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        // Phone / OTP Login Modal
        if (showPhoneDialog) {
            var phoneInput by remember { mutableStateOf("+880 1712-987654") }
            var otpInput by remember { mutableStateOf("") }
            var isOtpSent by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = { if (!isAuthenticating) showPhoneDialog = false },
                containerColor = DarkSurface,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, contentDescription = "Phone", tint = CyberTeal)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(if (!isOtpSent) "Enter Phone Number" else "Verify 6-Digit OTP", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        if (!isOtpSent) {
                            Text(
                                text = "We will send a safe 6-digit verification code to protect your account coins & trophies.",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it },
                                label = { Text("Mobile Number") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = CyberTeal,
                                    unfocusedBorderColor = TextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Text(
                                text = "Code sent to $phoneInput. Enter OTP:",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { if (it.length <= 6) otpInput = it },
                                placeholder = { Text("e.g. 583921") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = RadiantGold,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = RadiantGold,
                                    unfocusedBorderColor = TextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        if (isAuthenticating) {
                            Spacer(modifier = Modifier.height(12.dp))
                            CircularProgressIndicator(modifier = Modifier.size(20.dp).align(Alignment.CenterHorizontally), color = CyberTeal)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (!isOtpSent) {
                                isOtpSent = true
                                otpInput = "583921" // Auto fill for smooth demo
                            } else {
                                isAuthenticating = true
                                coroutineScope.launch {
                                    delay(700)
                                    repository.loginWithPhone(phoneInput, "DesiGamer_${phoneInput.takeLast(4)}")
                                    isAuthenticating = false
                                    showPhoneDialog = false
                                    onLoginSuccess()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberTeal, contentColor = Color.Black)
                    ) {
                        Text(if (!isOtpSent) "SEND OTP" else "VERIFY & ENTER", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPhoneDialog = false }, enabled = !isAuthenticating) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }
    }
}
