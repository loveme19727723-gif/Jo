package com.example.ui.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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

data class TriviaQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val category: String
)

@Composable
fun DesiTriviaGame(
    userProfile: UserProfile,
    opponentName: String,
    onGameOver: (won: Boolean, score: Int, coinsEarned: Long) -> Unit,
    onExit: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    val questions = remember {
        listOf(
            TriviaQuestion(
                question = "Who is known as the 'World's No. 1 All-Rounder' in cricket from Bangladesh?",
                options = listOf("Tamim Iqbal", "Shakib Al Hasan", "Mashrafe Mortaza", "Mushfiqur Rahim"),
                correctIndex = 1,
                category = "🏏 Cricket"
            ),
            TriviaQuestion(
                question = "In Free Fire & Battle Royale games, what is the term for the final safe zone circle?",
                options = listOf("Red Zone", "Shrinking Zone", "End Zone", "Danger Area"),
                correctIndex = 1,
                category = "🎮 Gaming"
            ),
            TriviaQuestion(
                question = "Which traditional South Asian board game uses cowrie shells or dice and has a cross shape?",
                options = listOf("Pachisi / Ludo", "Carrom", "Chess", "Snakes & Ladders"),
                correctIndex = 0,
                category = "🎲 Desi Heritage"
            ),
            TriviaQuestion(
                question = "Which iconic river flows through Dhaka city?",
                options = listOf("Padma", "Meghna", "Buriganga", "Jamuna"),
                correctIndex = 2,
                category = "🌍 General Knowledge"
            ),
            TriviaQuestion(
                question = "What is the national sport of Bangladesh?",
                options = listOf("Cricket", "Football", "Kabaddi (Ha-du-du)", "Badminton"),
                correctIndex = 2,
                category = "🏆 Sports"
            )
        )
    }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }

    var playerScore by remember { mutableIntStateOf(0) }
    var enemyScore by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var isGameOver by remember { mutableStateOf(false) }

    val currentQ = questions[currentQuestionIndex]

    // Question Timer
    LaunchedEffect(currentQuestionIndex, isGameOver) {
        if (isGameOver) return@LaunchedEffect
        timeLeft = 10
        selectedOption = null
        isAnswerSubmitted = false

        while (timeLeft > 0 && !isAnswerSubmitted && !isGameOver) {
            delay(1000)
            timeLeft--
        }

        if (!isAnswerSubmitted && !isGameOver) {
            // Time ran out
            isAnswerSubmitted = true
            // Opponent may answer
            if (Random.nextBoolean()) enemyScore += 60
            delay(1200)
            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
            } else {
                isGameOver = true
            }
        }
    }

    fun submitAnswer(index: Int) {
        if (isAnswerSubmitted || isGameOver) return
        selectedOption = index
        isAnswerSubmitted = true

        val isCorrect = index == currentQ.correctIndex
        if (isCorrect) {
            val speedBonus = timeLeft * 10
            playerScore += 100 + speedBonus
        }

        // Enemy simulated answer
        val enemyCorrect = Random.nextInt(100) < 70
        if (enemyCorrect) {
            enemyScore += 100 + Random.nextInt(20, 80)
        }

        coroutineScope.launch {
            delay(1500)
            if (currentQuestionIndex < questions.size - 1) {
                currentQuestionIndex++
            } else {
                isGameOver = true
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
                        .testTag("exit_trivia_game_button")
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
                            text = "ROUND ${currentQuestionIndex + 1}/${questions.size}",
                            color = RadiantGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }

                Text(
                    text = "⏱️ ${timeLeft}s",
                    color = if (timeLeft <= 3) NeonPink else CyberTeal,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score Duel Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(userProfile.name, color = CyberTeal, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("$playerScore pts", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                    Text("VS", color = RadiantGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                    Column(horizontalAlignment = Alignment.End) {
                        Text(opponentName, color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("$enemyScore pts", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Question Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF3F2B66)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = currentQ.category,
                        color = RadiantGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = currentQ.question,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4 Option Cards
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentQ.options.forEachIndexed { index, option ->
                    val isSelected = selectedOption == index
                    val isCorrect = index == currentQ.correctIndex

                    val cardBg by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> NeonGreen.copy(alpha = 0.25f)
                            isAnswerSubmitted && isSelected && !isCorrect -> NeonPink.copy(alpha = 0.25f)
                            isSelected -> CyberTeal.copy(alpha = 0.2f)
                            else -> DarkSurface
                        },
                        animationSpec = tween(300),
                        label = "option_bg"
                    )

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> NeonGreen
                            isAnswerSubmitted && isSelected && !isCorrect -> NeonPink
                            isSelected -> CyberTeal
                            else -> Color(0xFF3D2766)
                        },
                        animationSpec = tween(300),
                        label = "option_border"
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardBg,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAnswerSubmitted) { submitAnswer(index) }
                            .testTag("trivia_option_$index")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(DarkSurfaceVariant)
                            ) {
                                Text(
                                    text = when (index) {
                                        0 -> "A"
                                        1 -> "B"
                                        2 -> "C"
                                        else -> "D"
                                    },
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Game Over Overlay
        if (isGameOver) {
            val won = playerScore >= enemyScore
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
                        text = if (won) "🧠 TRIVIA MASTER!" else "📚 ROUND FINISHED",
                        color = if (won) RadiantGold else CyberTeal,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (won) "You outsmarted $opponentName with speed and accuracy!" else "$opponentName scored higher this round!",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (won) RadiantGold else CyberTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Your Score", color = TextMuted, fontSize = 12.sp)
                                Text("$playerScore", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Coins", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+280 🪙" else "+50 🪙", color = RadiantGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("XP", color = TextMuted, fontSize = 12.sp)
                                Text(if (won) "+160 XP" else "+60 XP", color = CyberTeal, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val earned = if (won) 280L else 50L
                            onGameOver(won, playerScore, earned)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (won) RadiantGold else NeonViolet,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("claim_trivia_reward_button")
                    ) {
                        Text("COLLECT REWARDS", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
