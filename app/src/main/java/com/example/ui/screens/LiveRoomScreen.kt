package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.EntryEffectKind
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.UserProfile
import com.example.data.VirtualGift
import com.example.data.VoxRoleTier
import com.example.ui.components.CoinPill
import com.example.ui.components.EmojiReactionPanel
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.FloatingEmojiEvent
import com.example.ui.components.FloatingEmojiOverlay
import com.example.ui.components.GiftAnnouncementBanner
import com.example.ui.components.GiftBottomSheet
import com.example.ui.components.PARTY_QUICK_EMOJIS
import com.example.ui.components.ReportDialog
import com.example.ui.components.RoomExitDialog
import com.example.ui.components.VipBadge
import com.example.ui.components.VoxEntryEffectOverlay
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.InputFieldBg
import com.example.ui.theme.InputFieldBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoomFeedBorder
import com.example.ui.theme.RoomFeedBubble
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LiveRoomScreen(
    room: PartyRoom,
    profile: UserProfile?,
    messagesState: UiState<List<RoomMessage>>,
    seatsState: UiState<List<RoomSeat>>,
    gifts: List<VirtualGift>,
    micOn: Boolean,
    onMicChange: (Boolean) -> Unit,
    onMinimize: () -> Unit,
    onLeave: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGift: (VirtualGift) -> Unit,
    onToggleSeat: (seatIndex: Int, leave: Boolean, muted: Boolean) -> Unit,
    onUpdateYoutube: (String) -> Unit,
    onEndRoom: () -> Unit,
    onReportRoom: (reason: String, details: String) -> Unit,
) {
    // Hardware Back minimizes the room so users stay connected while browsing.
    BackHandler { onMinimize() }

    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    val chatListState = rememberLazyListState()

    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showEmojiPanel by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showYtDialog by remember { mutableStateOf(false) }
    var camOn by remember { mutableStateOf(false) }

    val floatingEvents = remember { mutableStateListOf<FloatingEmojiEvent>() }
    var nextEventId by remember { mutableLongStateOf(1L) }
    var lastSeenMsgId by remember { mutableStateOf<String?>(null) }
    var giftBannerText by remember { mutableStateOf<Pair<String, String>?>(null) }

    fun spawnEmojiBurst(emoji: String, count: Int = 3) {
        repeat(count) {
            val id = nextEventId++
            floatingEvents.add(
                FloatingEmojiEvent(
                    id = id,
                    emoji = emoji,
                    xFraction = 0.2f + Random.nextFloat() * 0.6f,
                )
            )
        }
    }

    val isHost = profile?.userId == room.hostId
    val seats = (seatsState as? UiState.Success)?.data.orEmpty()
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val mySeat = seats.firstOrNull { it.userId.isNotBlank() && it.userId == profile?.userId }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onMicChange(granted)
        mySeat?.let { onToggleSeat(it.seatIndex.toInt(), false, !granted) }
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        camOn = granted
    }

    // Auto-scroll chat & animate incoming emoji reactions / gifts.
    LaunchedEffect(messages.lastOrNull()?.id) {
        val newest = messages.lastOrNull() ?: return@LaunchedEffect
        if (messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
        val prevId = lastSeenMsgId
        lastSeenMsgId = newest.id
        if (prevId != null && prevId != newest.id) {
            if (newest.kind == "GIFT") {
                giftBannerText = newest.senderName to newest.text
                spawnEmojiBurst("🎁", count = 3)
            } else if (newest.text.trim() in PARTY_QUICK_EMOJIS) {
                spawnEmojiBurst(newest.text.trim(), count = 3)
            }
        }
    }

    LaunchedEffect(giftBannerText) {
        if (giftBannerText != null) {
            delay(3200L)
            giftBannerText = null
        }
    }

    var activeEntryEffect by remember(room.id) { mutableStateOf<EntryEffectKind?>(null) }
    var entryEffectShown by remember(room.id) { mutableStateOf(false) }
    LaunchedEffect(room.id, profile?.userId) {
        if (!entryEffectShown && profile != null) {
            entryEffectShown = true
            activeEntryEffect = EntryEffectKind.resolveForUser(profile)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF141C42), ObsidianBg)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Room Header with Minimize + Exit Navigation Controls
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.testTag("room_minimize_button"),
                ) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = tr(lang, "Minimize Room"),
                        tint = NeonCyan,
                    )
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
                        text = "${tr(lang, room.parsedCategory.titleEn, room.parsedCategory.titleBn)} • ${room.hostName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                CoinPill(coins = profile?.coins ?: 0L, onClick = { showGiftSheet = true })
                IconButton(
                    onClick = { showReportDialog = true },
                    modifier = Modifier.testTag("room_report_button"),
                ) {
                    Icon(
                        Icons.Filled.Report,
                        contentDescription = tr(lang, "Report Room"),
                        tint = WarmAmber,
                        modifier = Modifier.size(21.dp),
                    )
                }
                IconButton(
                    onClick = { showExitDialog = true },
                    modifier = Modifier.testTag("room_exit_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = tr(lang, "Exit Room"),
                        tint = ElectricMagenta,
                    )
                }
            }

            // Animated Gift Announcement Banner
            GiftAnnouncementBanner(
                visible = giftBannerText != null,
                senderName = giftBannerText?.first.orEmpty(),
                giftText = giftBannerText?.second.orEmpty(),
                modifier = Modifier.padding(bottom = 4.dp),
            )

            // Embedded YouTube Player for Karaoke / active video rooms
            if (room.youtubeVideoId.isNotBlank() || room.parsedCategory == RoomCategory.DJ || room.parsedCategory == RoomCategory.KARAOKE) {
                Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    YouTubeEmbedPlayer(
                        rawVideoId = room.youtubeVideoId.ifBlank { "jfKfPfyJRdk" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp),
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
                                text = tr(lang, "Change Song"),
                                color = ChampagneGold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // 8-Seat Voice / Video Stage Grid with live Mic Status Badges
            Surface(
                color = PlumContainer.copy(alpha = 0.88f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.72f)),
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
                                        }
                                        .testTag("room_seat_$seatIdx"),
                                ) {
                                    val isHostSeat = seatIdx == 0 || (occupied && seat?.userId == room.hostId)
                                    val isSpeaking = occupied && seat?.muted == false
                                    val speakTransition = rememberInfiniteTransition(label = "speak_$seatIdx")
                                    val ringScale by speakTransition.animateFloat(
                                        initialValue = 1.0f,
                                        targetValue = if (isSpeaking) 1.18f else 1.0f,
                                        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
                                        label = "rs",
                                    )
                                    val ringAlpha by speakTransition.animateFloat(
                                        initialValue = if (isSpeaking) 0.7f else 0f,
                                        targetValue = if (isSpeaking) 0.15f else 0f,
                                        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
                                        label = "ra",
                                    )
                                    Box(modifier = Modifier.size(56.dp)) {
                                        if (isSpeaking) {
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .align(Alignment.Center)
                                                    .scale(ringScale)
                                                    .alpha(ringAlpha)
                                                    .clip(CircleShape)
                                                    .border(2.dp, LiveEmerald, CircleShape),
                                            )
                                        }
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .align(Alignment.Center)
                                                .clip(CircleShape)
                                                .background(
                                                    if (occupied) Brush.linearGradient(
                                                        if (isHostSeat) listOf(ChampagneGold, ElectricMagenta)
                                                        else listOf(ElectricMagenta, RoyalViolet)
                                                    )
                                                    else Brush.linearGradient(listOf(PlumContainerHigh, PlumContainerHigh)),
                                                )
                                                .border(
                                                    width = if (isHostSeat) 2.dp else 1.dp,
                                                    color = if (isHostSeat) ChampagneGold else Color.Transparent,
                                                    shape = CircleShape,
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
                                                Icon(
                                                    Icons.Filled.PersonAdd,
                                                    contentDescription = tr(lang, "Take Seat"),
                                                    tint = MistText,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                        if (isHostSeat) {
                                            Text(
                                                text = "👑",
                                                fontSize = 12.sp,
                                                modifier = Modifier.align(Alignment.TopCenter),
                                            )
                                        }
                                        if (occupied) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .clip(CircleShape)
                                                    .background(if (seat!!.muted) Color(0xFF4A2533) else LiveEmerald),
                                            ) {
                                                Icon(
                                                    if (seat.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                    contentDescription = if (seat.muted) "Muted" else "Mic On",
                                                    tint = if (seat.muted) ElectricMagenta else ObsidianBg,
                                                    modifier = Modifier.size(11.dp),
                                                )
                                            }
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
            if (messages.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    EmptyPartyState(
                        icon = Icons.Filled.ChatBubbleOutline,
                        title = tr(lang, "Welcome to the party!"),
                        subtitle = tr(lang, "Send a message, tap an emoji reaction, or gift the host!"),
                    )
                }
            } else {
                LazyColumn(
                    state = chatListState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isGift = msg.kind == "GIFT"
                        val isPureReaction = !isGift && msg.text.trim() in PARTY_QUICK_EMOJIS
                        val isHostMsg = msg.senderName == room.hostName
                        Surface(
                            color = if (isGift) Color(0x38FFD05B) else RoomFeedBubble,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isGift) 1.2.dp else 1.dp,
                                color = if (isGift) ChampagneGold.copy(alpha = 0.82f) else RoomFeedBorder,
                            ),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                VipBadge(level = msg.senderVip)
                                Spacer(Modifier.width(7.dp))
                                if (isPureReaction) {
                                    Text(
                                        text = "${msg.senderName}: ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isHostMsg) ChampagneGold else NeonCyan,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(text = msg.text.trim(), fontSize = 21.sp)
                                } else {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isGift || isHostMsg) ChampagneGold else NeonCyan,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            ) {
                                                append("${msg.senderName}: ")
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    color = if (isGift) ChampagneGold else SnowText,
                                                    fontWeight = if (isGift) FontWeight.Bold else FontWeight.Medium,
                                                )
                                            ) {
                                                append(msg.text)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expandable Emoji Reaction & Picker Panel
            AnimatedVisibility(
                visible = showEmojiPanel,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                EmojiReactionPanel(
                    onQuickReact = { emoji ->
                        spawnEmojiBurst(emoji, count = 3)
                        onSendMessage(emoji)
                    },
                    onInsertEmoji = { emoji ->
                        chatInput += emoji
                    },
                )
            }

            // Bottom Controls Bar (Mic, Cam, Chat Input, Emoji, Send, Gift)
            HorizontalDivider(color = PlumOutline.copy(alpha = 0.55f))
            Surface(color = VelvetSurface, tonalElevation = 6.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    IconButton(
                        onClick = {
                            val has = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (has) {
                                val nextMic = !micOn
                                onMicChange(nextMic)
                                mySeat?.let { onToggleSeat(it.seatIndex.toInt(), false, !nextMic) }
                            } else {
                                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier.testTag("room_mic_toggle"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (micOn) LiveEmerald.copy(alpha = 0.22f) else PlumContainerHigh)
                                .border(1.dp, if (micOn) LiveEmerald else PlumOutline, CircleShape),
                        ) {
                            Icon(
                                if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                                contentDescription = tr(lang, "Toggle Mic"),
                                tint = if (micOn) LiveEmerald else MistText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (room.parsedCategory == RoomCategory.VIDEO) {
                        IconButton(
                            onClick = {
                                val has = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (has) camOn = !camOn else camPermLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.testTag("room_cam_toggle"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (camOn) NeonCyan.copy(alpha = 0.22f) else PlumContainerHigh)
                                    .border(1.dp, if (camOn) NeonCyan else PlumOutline, CircleShape),
                            ) {
                                Icon(
                                    if (camOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                    contentDescription = tr(lang, "Toggle Camera"),
                                    tint = if (camOn) NeonCyan else MistText,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text(tr(lang, "Say hi..."), color = DimText) },
                        singleLine = true,
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = SnowText,
                            unfocusedTextColor = SnowText,
                            focusedContainerColor = InputFieldBg,
                            unfocusedContainerColor = InputFieldBg,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = InputFieldBorder,
                            cursorColor = NeonCyan,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("room_chat_input"),
                    )
                    IconButton(
                        onClick = { showEmojiPanel = !showEmojiPanel },
                        modifier = Modifier.testTag("room_emoji_button"),
                    ) {
                        Icon(
                            Icons.Filled.Mood,
                            contentDescription = tr(lang, "Emoji Reactions"),
                            tint = if (showEmojiPanel) ChampagneGold else MistText,
                        )
                    }
                    IconButton(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                onSendMessage(chatInput)
                                chatInput = ""
                                showEmojiPanel = false
                            }
                        },
                        modifier = Modifier.testTag("room_send_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(ElectricMagenta, RoyalViolet))),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Send,
                                contentDescription = tr(lang, "Send"),
                                tint = SnowText,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            showEmojiPanel = false
                            showGiftSheet = true
                        },
                        modifier = Modifier.testTag("room_gift_button"),
                    ) {
                        Icon(
                            Icons.Filled.CardGiftcard,
                            contentDescription = tr(lang, "Send Gift"),
                            tint = ChampagneGold,
                        )
                    }
                }
            }
        }

        // Animated Floating Emoji Reactions Layer
        FloatingEmojiOverlay(
            events = floatingEvents,
            onEventFinished = { id -> floatingEvents.removeAll { it.id == id } },
        )

        // Policy-enforced bespoke vector room entry effect (CM / Assistant / SVIP / VIP)
        val userTier = remember(profile?.role) {
            VoxRoleTier.fromUserRole(profile?.parsedRole ?: com.example.data.UserRole.USER)
        }
        VoxEntryEffectOverlay(
            kind = activeEntryEffect,
            displayName = profile?.displayName ?: "Member",
            idCode = VoxRoleTier.formatMemberId(userTier, profile?.uniqueUserId),
            vipLevel = profile?.vipLevel ?: 1L,
            onDismiss = { activeEntryEffect = null },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }

    if (showGiftSheet) {
        GiftBottomSheet(
            gifts = gifts,
            hostName = room.hostName,
            userCoins = profile?.coins ?: 0L,
            userVip = profile?.vipLevel ?: 1L,
            onDismiss = { showGiftSheet = false },
            onSendGift = { gift ->
                onSendGift(gift)
                spawnEmojiBurst(gift.emoji, count = 4)
                showGiftSheet = false
            },
        )
    }

    if (showExitDialog) {
        RoomExitDialog(
            roomTitle = room.title,
            isHost = isHost,
            onDismiss = { showExitDialog = false },
            onMinimize = {
                showExitDialog = false
                onMinimize()
            },
            onLeave = {
                showExitDialog = false
                onLeave()
            },
            onEndRoom = {
                showExitDialog = false
                onEndRoom()
            },
        )
    }

    if (showYtDialog) {
        var input by remember { mutableStateOf(room.youtubeVideoId) }
        AlertDialog(
            onDismissRequest = { showYtDialog = false },
            title = { Text(tr(lang, "Change YouTube Track")) },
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
                }) { Text(tr(lang, "Play")) }
            },
            dismissButton = {
                TextButton(onClick = { showYtDialog = false }) { Text(tr(lang, "Cancel")) }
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
