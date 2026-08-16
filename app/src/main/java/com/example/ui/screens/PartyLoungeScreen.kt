package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.GameRepository
import com.example.model.GiftItem
import com.example.model.RoomMessage
import com.example.model.UserProfile
import com.example.model.VoiceRoom
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyLoungeScreen(
    repository: GameRepository,
    userProfile: UserProfile,
    activeRoom: VoiceRoom?,
    onJoinRoom: (VoiceRoom) -> Unit,
    onLeaveRoom: () -> Unit,
    onStartGameFromRoom: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val rooms by repository.rooms.collectAsState()

    var selectedFilter by remember { mutableStateOf("All Rooms") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showSfxSheet by remember { mutableStateOf(false) }
    var chatInputText by remember { mutableStateOf("") }
    var floatingGiftNotice by remember { mutableStateOf<String?>(null) }

    val filterTags = listOf("All Rooms", "🔥 Hot", "🎙️ LIVE", "🎶 MUSIC", "⚡ MATCHES")

    val talkingTransition = rememberInfiniteTransition(label = "talking")
    val talkingScale by talkingTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "talking_scale"
    )

    fun sendChatMessage() {
        if (chatInputText.isBlank() || activeRoom == null) return
        val msg = RoomMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = userProfile.name,
            senderAvatar = userProfile.avatarId,
            text = chatInputText.trim()
        )
        repository.addRoomMessage(activeRoom.id, msg)
        chatInputText = ""
    }

    fun sendGift(gift: GiftItem) {
        if (activeRoom == null) return
        val success = repository.deductCoins(gift.coinPrice.toLong())
        if (success) {
            val msg = RoomMessage(
                id = "gift_${System.currentTimeMillis()}",
                senderName = userProfile.name,
                senderAvatar = userProfile.avatarId,
                text = "Sent ${gift.emoji} ${gift.name} to the room! 🎉",
                giftType = gift.emoji
            )
            repository.addRoomMessage(activeRoom.id, msg)
            floatingGiftNotice = "${gift.emoji} ${userProfile.name} sent ${gift.name}!"
            showGiftSheet = false

            coroutineScope.launch {
                delay(2500)
                floatingGiftNotice = null
            }
        }
    }

    fun playSfx(emoji: String, name: String) {
        if (activeRoom == null) return
        val msg = RoomMessage(
            id = "sfx_${System.currentTimeMillis()}",
            senderName = userProfile.name,
            senderAvatar = userProfile.avatarId,
            text = "$emoji Played sound: $name"
        )
        repository.addRoomMessage(activeRoom.id, msg)
        showSfxSheet = false
    }

    if (activeRoom == null) {
        // Rooms Explorer List View
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg),
            contentPadding = PaddingValues(bottom = 90.dp, top = 12.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "🎙️ Desi Party Lounges",
                                color = TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Voice chat, live gifts, music & 1v1 challenges",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filterTags) { tag ->
                            val isSelected = selectedFilter == tag
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) CyberTeal else DarkSurface,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) CyberTeal else Color(0xFF3B2766)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedFilter = tag }
                            ) {
                                Text(
                                    text = tag,
                                    color = if (isSelected) Color.Black else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            items(rooms) { room ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B2766)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clickable { onJoinRoom(room) }
                        .testTag("room_item_${room.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(NeonViolet.copy(alpha = 0.4f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                    Text(
                                        text = room.category,
                                        color = CyberTeal,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = room.tag,
                                    color = RadiantGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(NeonGreen)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${room.listenerCount} online",
                                    color = NeonGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = room.title,
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 8 Mic preview circles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                room.seats.take(5).forEach { seat ->
                                    val isOccupied = seat.userName != null
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isOccupied) DarkSurfaceVariant else DarkBg
                                            )
                                            .border(
                                                1.dp,
                                                if (seat.isTalking) CyberTeal else Color(0xFF3B2766),
                                                CircleShape
                                            )
                                    ) {
                                        Text(
                                            text = if (isOccupied) "🎙️" else "+",
                                            color = if (isOccupied) CyberTeal else TextMuted,
                                            fontSize = if (isOccupied) 12.sp else 14.sp
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { onJoinRoom(room) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberTeal,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Text("JOIN", fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Active In-Room Full View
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
                    .padding(12.dp)
            ) {
                // Room Top Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onLeaveRoom,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                            .testTag("leave_room_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Leave", tint = TextPrimary)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = activeRoom.title,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "Host: ${activeRoom.hostName} | 👥 ${activeRoom.listenerCount} in room",
                            color = CyberTeal,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = onStartGameFromRoom,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RadiantGold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("room_1v1_duel_btn")
                    ) {
                        Text("⚔️ 1v1 DUEL", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Floating Gift Notice Banner
                AnimatedVisibility(visible = floatingGiftNotice != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RadiantGold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = floatingGiftNotice ?: "",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }

                // 8 Mic Seats Stage
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF3D2766)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Top 4 seats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (i in 0..3) {
                                val seat = activeRoom.seats.getOrNull(i)
                                MicSeatView(
                                    seat = seat,
                                    index = i,
                                    isTalking = seat?.isTalking == true,
                                    scale = if (seat?.isTalking == true) talkingScale else 1.0f,
                                    onSeatClick = { repository.toggleSeat(activeRoom.id, i, userProfile) }
                                )
                            }
                        }

                        // Bottom 4 seats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            for (i in 4..7) {
                                val seat = activeRoom.seats.getOrNull(i)
                                MicSeatView(
                                    seat = seat,
                                    index = i,
                                    isTalking = seat?.isTalking == true,
                                    scale = if (seat?.isTalking == true) talkingScale else 1.0f,
                                    onSeatClick = { repository.toggleSeat(activeRoom.id, i, userProfile) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live Chat Messages Feed
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DarkSurface.copy(alpha = 0.8f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        reverseLayout = true
                    ) {
                        items(activeRoom.messages.reversed()) { msg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (msg.isHost) "👑 ${msg.senderName}: " else "${msg.senderName}: ",
                                    color = if (msg.isHost) RadiantGold else CyberTeal,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = msg.text,
                                    color = if (msg.giftType != null) RadiantGold else TextPrimary,
                                    fontWeight = if (msg.giftType != null) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Action Bar: Text input, Gift button, Sound FX button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = chatInputText,
                        onValueChange = { chatInputText = it },
                        placeholder = { Text("Say something in room...", color = TextMuted, fontSize = 12.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("room_chat_input")
                    )

                    // Send Chat Button
                    IconButton(
                        onClick = { sendChatMessage() },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NeonViolet)
                            .testTag("send_chat_msg_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                    }

                    // Sound FX Board Button
                    IconButton(
                        onClick = { showSfxSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DarkSurfaceVariant)
                            .border(1.dp, CyberTeal, CircleShape)
                            .testTag("sfx_sheet_btn")
                    ) {
                        Text(text = "📯", fontSize = 18.sp)
                    }

                    // Gift Shop Button
                    IconButton(
                        onClick = { showGiftSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(FlameOrange, RadiantGold)))
                            .testTag("open_gifts_btn")
                    ) {
                        Text(text = "🎁", fontSize = 18.sp)
                    }
                }
            }

            // Gifts Sheet Dialog
            if (showGiftSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showGiftSheet = false },
                    containerColor = DarkSurface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "🎁 Send Gifts to Room",
                            color = RadiantGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Your Balance: 🪙 ${userProfile.coins} Coins",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            repository.gifts.take(3).forEach { gift ->
                                GiftCard(gift = gift, onSend = { sendGift(gift) })
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            repository.gifts.drop(3).forEach { gift ->
                                GiftCard(gift = gift, onSend = { sendGift(gift) })
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Sound FX Sheet Dialog
            if (showSfxSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSfxSheet = false },
                    containerColor = DarkSurface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "🎧 Party Soundboard",
                            color = CyberTeal,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val sfxList = listOf(
                                "👏" to "Applause",
                                "😂" to "Laugh",
                                "📯" to "Air Horn",
                                "🥁" to "Drumroll"
                            )
                            sfxList.forEach { (emoji, label) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DarkSurfaceVariant)
                                        .clickable { playSfx(emoji, label) }
                                        .padding(12.dp)
                                ) {
                                    Text(text = emoji, fontSize = 28.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MicSeatView(
    seat: com.example.model.MicSeat?,
    index: Int,
    isTalking: Boolean,
    scale: Float,
    onSeatClick: () -> Unit
) {
    val isOccupied = seat?.userName != null

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onSeatClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .scale(if (isTalking) scale else 1.0f)
                .clip(CircleShape)
                .background(
                    if (isOccupied) Brush.linearGradient(listOf(NeonViolet, NeonPink)) else Brush.linearGradient(listOf(DarkBg, DarkSurfaceVariant))
                )
                .border(
                    width = if (isTalking) 2.dp else 1.dp,
                    color = if (isTalking) CyberTeal else if (isOccupied) RadiantGold else Color(0xFF3B2766),
                    shape = CircleShape
                )
        ) {
            if (isOccupied) {
                Text(
                    text = when (seat?.userAvatar) {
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
            } else {
                Text(
                    text = "${index + 1}",
                    color = TextMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isOccupied) seat?.userName?.split("_")?.first() ?: "Player" else "Seat ${index + 1}",
            color = if (isOccupied) TextPrimary else TextMuted,
            fontSize = 10.sp,
            fontWeight = if (isOccupied) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun GiftCard(
    gift: GiftItem,
    onSend: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = DarkSurfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, RadiantGold.copy(alpha = 0.4f)),
        modifier = Modifier
            .width(100.dp)
            .clickable { onSend() }
            .testTag("gift_${gift.id}")
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = gift.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = gift.name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = "🪙 ${gift.coinPrice}", color = RadiantGold, fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
    }
}
