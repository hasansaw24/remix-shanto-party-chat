package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.UserProfile
import com.example.data.VirtualGift
import com.example.ui.components.CoinPill
import com.example.ui.components.ReportDialog
import com.example.ui.components.VipBadge
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.VelvetSurface

@Composable
fun LiveRoomScreen(
    room: PartyRoom,
    profile: UserProfile?,
    messagesState: UiState<List<RoomMessage>>,
    seatsState: UiState<List<RoomSeat>>,
    gifts: List<VirtualGift>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (VirtualGift) -> Unit,
    onToggleSeat: (seatIndex: Int, leave: Boolean, muted: Boolean) -> Unit,
    onUpdateYoutube: (String) -> Unit,
    onEndRoom: () -> Unit,
    onReportRoom: (reason: String, details: String) -> Unit,
) {
    BackHandler { onBack() }

    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showYtDialog by remember { mutableStateOf(false) }
    var micOn by remember { mutableStateOf(false) }
    var camOn by remember { mutableStateOf(false) }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micOn = granted
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        camOn = granted
    }

    val isHost = profile?.userId == room.hostId
    val seats = (seatsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A0E38), ObsidianBg)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        // Room Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("room_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Leave Room", tint = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${room.parsedCategory.titleEn} • Host: ${room.hostName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan,
                    maxLines = 1,
                )
            }
            CoinPill(coins = profile?.coins ?: 0L)
            IconButton(onClick = { showReportDialog = true }) {
                Icon(Icons.Filled.Report, contentDescription = "Report Room", tint = ElectricMagenta)
            }
            if (isHost) {
                IconButton(onClick = onEndRoom) {
                    Icon(Icons.Filled.Close, contentDescription = "End Room", tint = ChampagneGold)
                }
            }
        }

        // Embedded YouTube Player for DJ / Karaoke / active video rooms
        if (room.youtubeVideoId.isNotBlank() || room.parsedCategory == RoomCategory.DJ || room.parsedCategory == RoomCategory.KARAOKE) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                YouTubeEmbedPlayer(
                    rawVideoId = room.youtubeVideoId.ifBlank { "jfKfPfyJRdk" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                )
                if (isHost) {
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.78f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .clickable { showYtDialog = true },
                    ) {
                        Text(
                            text = tr(lang, "Change Song", "গান বদলান"),
                            color = ChampagneGold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // 8-Seat Voice / Video Stage Grid
        Surface(
            color = PlumContainer.copy(alpha = 0.72f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (rowIdx in 0..1) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        for (colIdx in 0..3) {
                            val seatIdx = rowIdx * 4 + colIdx
                            val seat = seats.firstOrNull { it.seatIndex.toInt() == seatIdx }
                            val occupied = seat != null && seat.userId.isNotBlank()
                            val mine = occupied && seat?.userId == profile?.userId
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable {
                                        if (mine) {
                                            onToggleSeat(seatIdx, true, false)
                                        } else if (!occupied) {
                                            onToggleSeat(seatIdx, false, !micOn)
                                        }
                                    },
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (occupied) Brush.linearGradient(listOf(ElectricMagenta, RoyalViolet))
                                            else Brush.linearGradient(listOf(PlumContainerHigh, PlumContainerHigh))
                                        ),
                                ) {
                                    if (occupied) {
                                        Text(
                                            text = seat!!.displayName.take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                        )
                                    } else {
                                        Icon(Icons.Filled.PersonAdd, contentDescription = "Take Seat", tint = Color(0xFF9F95C4), modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = if (occupied) seat!!.displayName else "#${seatIdx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (mine) ChampagneGold else Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Room Chat & Gift Feed
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            items(messages, key = { it.id }) { msg ->
                val isGift = msg.kind == "GIFT"
                Surface(
                    color = if (isGift) ChampagneGold.copy(alpha = 0.16f) else VelvetSurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(14.dp),
                    border = if (isGift) BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)) else null,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        VipBadge(level = msg.senderVip)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${msg.senderName}: ${msg.text}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isGift) ChampagneGold else Color.White,
                        )
                    }
                }
            }
        }

        // Bottom Controls Bar (Mic, Cam, Gift, Chat Input)
        Surface(color = VelvetSurface, tonalElevation = 6.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = {
                        val has = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (has) micOn = !micOn else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.testTag("room_mic_toggle"),
                ) {
                    Icon(
                        if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                        contentDescription = "Toggle Mic",
                        tint = if (micOn) LiveEmerald else Color.Gray,
                    )
                }
                if (room.parsedCategory == RoomCategory.VIDEO) {
                    IconButton(
                        onClick = {
                            val has = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (has) camOn = !camOn else camPermLauncher.launch(Manifest.permission.CAMERA)
                        },
                    ) {
                        Icon(
                            if (camOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                            contentDescription = "Toggle Camera",
                            tint = if (camOn) NeonCyan else Color.Gray,
                        )
                    }
                }
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text(tr(lang, "Say hi...", "মেসেজ লিখুন...")) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).testTag("room_chat_input"),
                )
                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            onSendMessage(chatInput)
                            chatInput = ""
                        }
                    },
                    modifier = Modifier.testTag("room_send_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = NeonCyan)
                }
                IconButton(
                    onClick = { showGiftSheet = true },
                    modifier = Modifier.testTag("room_gift_button"),
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = "Send Gift", tint = ChampagneGold)
                }
            }
        }
    }

    if (showGiftSheet) {
        AlertDialog(
            onDismissRequest = { showGiftSheet = false },
            title = { Text(tr(lang, "Send Virtual Gift", "ভার্চুয়াল গিফট পাঠান")) },
            text = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    gifts.forEach { gift ->
                        Surface(
                            color = PlumContainerHigh,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .width(92.dp)
                                .clickable {
                                    onSendGift(gift)
                                    showGiftSheet = false
                                },
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Text(gift.emoji, fontSize = 28.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(gift.nameEn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                Text("${gift.coinCost} 🪙", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGiftSheet = false }) { Text(tr(lang, "Close", "বন্ধ")) }
            },
        )
    }

    if (showYtDialog) {
        var input by remember { mutableStateOf(room.youtubeVideoId) }
        AlertDialog(
            onDismissRequest = { showYtDialog = false },
            title = { Text(tr(lang, "Change YouTube Track", "ইউটিউব গান পরিবর্তন")) },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("YouTube URL / ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateYoutube(input)
                    showYtDialog = false
                }) { Text(tr(lang, "Play", "চালান")) }
            },
            dismissButton = {
                TextButton(onClick = { showYtDialog = false }) { Text(tr(lang, "Cancel", "বাতিল")) }
            },
        )
    }

    if (showReportDialog) {
        ReportDialog(
            targetType = "ROOM",
            targetLabel = room.title,
            onDismiss = { showReportDialog = false },
            onSubmit = { reason, details ->
                onReportRoom(reason, details)
                showReportDialog = false
            },
        )
    }
}
