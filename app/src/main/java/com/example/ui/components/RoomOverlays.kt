package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.PartyRoom
import com.example.data.VirtualGift
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.VelvetSurface
import kotlin.math.roundToInt

val PARTY_QUICK_EMOJIS = listOf("❤️", "🔥", "🎉", "👏", "😂", "😍", "🎵", "👑")

val EMOJI_PICKER_LIST = listOf(
    "😀", "😂", "😍", "🥰", "🤩", "😎", "🥳", "😭",
    "❤️", "💖", "💜", "🔥", "✨", "🎉", "🎊", "👑",
    "👏", "🙌", "🫶", "👍", "💯", "🌹", "🎤", "🎧",
    "🎵", "🎶", "💃", "🕺", "⭐", "💎", "🚀", "🎁",
)

data class FloatingEmojiEvent(
    val id: Long,
    val emoji: String,
    val xFraction: Float,
)

@Composable
fun EmojiReactionPanel(
    onQuickReact: (String) -> Unit,
    onInsertEmoji: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    Surface(
        color = VelvetSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("room_emoji_panel"),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = tr(lang, "Quick Party Reactions"),
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                PARTY_QUICK_EMOJIS.forEach { emoji ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PlumContainerHigh)
                            .clickable { onQuickReact(emoji) }
                            .testTag("quick_react_$emoji"),
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                }
            }
            Text(
                text = tr(lang, "Tap to add to chat"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(8),
                contentPadding = PaddingValues(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            ) {
                items(EMOJI_PICKER_LIST) { emoji ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onInsertEmoji(emoji) },
                    ) {
                        Text(emoji, fontSize = 21.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingEmojiOverlay(
    events: List<FloatingEmojiEvent>,
    onEventFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        events.forEach { event ->
            FloatingEmojiItem(
                event = event,
                onFinished = { onEventFinished(event.id) },
            )
        }
    }
}

@Composable
private fun FloatingEmojiItem(
    event: FloatingEmojiEvent,
    onFinished: () -> Unit,
) {
    val progress = remember(event.id) { Animatable(0f) }
    LaunchedEffect(event.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
        )
        onFinished()
    }
    val p = progress.value
    val yOffset = (-220f * p).roundToInt()
    val xOffset = ((event.xFraction - 0.5f) * 180f).roundToInt()
    val alpha = if (p < 0.7f) 1f else ((1f - p) / 0.3f).coerceIn(0f, 1f)
    val scale = 0.75f + (p * 0.55f)

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(
            text = event.emoji,
            fontSize = 32.sp,
            modifier = Modifier
                .padding(bottom = 120.dp)
                .offset { IntOffset(xOffset, yOffset) }
                .scale(scale)
                .alpha(alpha),
        )
    }
}

@Composable
fun GiftAnnouncementBanner(
    visible: Boolean,
    senderName: String,
    giftText: String,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(animationSpec = spring()) { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier,
    ) {
        Surface(
            color = Color.Transparent,
            shape = CircleShape,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                ElectricMagenta.copy(alpha = 0.92f),
                                RoyalViolet.copy(alpha = 0.92f),
                                Color(0xFF4F3400).copy(alpha = 0.92f),
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "✨ $senderName • $giftText",
                    color = ChampagneGold,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftBottomSheet(
    gifts: List<VirtualGift>,
    hostName: String,
    userCoins: Long,
    userVip: Long,
    onDismiss: () -> Unit,
    onSendGift: (VirtualGift) -> Unit,
) {
    val lang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelvetSurface,
        contentColor = Color.White,
        modifier = Modifier.testTag("room_gift_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "Send Virtual Gift"),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "${tr(lang, "To Host")}: $hostName",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                CoinPill(coins = userCoins)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp),
            ) {
                items(gifts, key = { it.id }) { gift ->
                    val vipLocked = userVip < gift.vipRequired
                    val canAfford = userCoins >= gift.coinCost
                    val enabled = !vipLocked && canAfford
                    Surface(
                        color = if (enabled) PlumContainerHigh else PlumContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            when {
                                vipLocked -> PlumOutline.copy(alpha = 0.65f)
                                !canAfford -> ElectricMagenta.copy(alpha = 0.5f)
                                else -> ChampagneGold.copy(alpha = 0.72f)
                            },
                        ),
                        modifier = Modifier
                            .alpha(if (enabled) 1f else 0.55f)
                            .clickable(enabled = enabled) { onSendGift(gift) }
                            .testTag("gift_item_${gift.id}"),
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                            if (vipLocked) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "VIP Locked",
                                    tint = ChampagneGold,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.TopEnd),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(gift.emoji, fontSize = 28.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = tr(lang, gift.nameEn, gift.nameBn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (vipLocked) "VIP ${gift.vipRequired}" else "${gift.coinCost} 🪙",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (canAfford || vipLocked) ChampagneGold else ElectricMagenta,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = tr(lang, "Free virtual coins only • No real money purchase"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MinimizedRoomBar(
    room: PartyRoom,
    micOn: Boolean,
    onToggleMic: () -> Unit,
    onExpand: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val pulse = rememberInfiniteTransition(label = "live_pulse")
    val dotScale by pulse.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "dot_scale",
    )

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ElectricMagenta.copy(alpha = 0.65f)),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onExpand)
            .testTag("minimized_room_bar"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF1F2A5E), Color(0xFF101630)))
                )
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(ElectricMagenta, RoyalViolet))),
            ) {
                Icon(
                    Icons.Filled.HeadsetMic,
                    contentDescription = "Live Party Room",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .scale(dotScale)
                        .clip(CircleShape)
                        .background(LiveEmerald),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = tr(lang, "LIVE"),
                        color = LiveEmerald,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(Icons.Filled.People, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                    Text(
                        text = "${room.activeListeners}",
                        color = NeonCyan,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Text(
                        text = "• ${room.hostName}",
                        color = MistText,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onToggleMic,
                modifier = Modifier.testTag("mini_room_mic_toggle"),
            ) {
                Icon(
                    if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                    contentDescription = tr(lang, "Toggle Mic"),
                    tint = if (micOn) LiveEmerald else MistText,
                )
            }
            IconButton(
                onClick = onExpand,
                modifier = Modifier.testTag("mini_room_expand_button"),
            ) {
                Icon(
                    Icons.Filled.OpenInFull,
                    contentDescription = tr(lang, "Expand Room"),
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("mini_room_exit_button"),
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = tr(lang, "Exit Room"),
                    tint = ElectricMagenta,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun RoomExitDialog(
    roomTitle: String,
    isHost: Boolean,
    onDismiss: () -> Unit,
    onMinimize: () -> Unit,
    onLeave: () -> Unit,
    onEndRoom: () -> Unit,
) {
    val lang = LocalAppLanguage.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PlumContainer,
        title = {
            Text(
                text = if (isHost) tr(lang, "Host Room Controls") else tr(lang, "Leave Party Room?"),
                color = Color.White,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = roomTitle,
                    color = NeonCyan,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isHost) {
                        tr(lang, "Minimize to keep your room running while browsing, leave quietly, or end the room for everyone.")
                    } else {
                        tr(lang, "Minimize to keep listening while browsing the app, or exit this room.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                )
                OutlinedButton(
                    onClick = onMinimize,
                    modifier = Modifier.fillMaxWidth().testTag("dialog_minimize_room_button"),
                ) {
                    Text(tr(lang, "Minimize Room"), color = NeonCyan)
                }
                if (isHost) {
                    Button(
                        onClick = onEndRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E)),
                        modifier = Modifier.fillMaxWidth().testTag("dialog_end_room_button"),
                    ) {
                        Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(lang, "End Room for Everyone"), color = Color.White)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onLeave,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricMagenta),
                modifier = Modifier.testTag("dialog_leave_room_button"),
            ) {
                Text(tr(lang, "Exit Room"), color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "Stay"), color = MistText)
            }
        },
    )
}
