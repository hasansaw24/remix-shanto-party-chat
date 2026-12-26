package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.UserProfile
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.GoldVipGradient
import com.example.ui.components.LiveWaveIndicator
import com.example.ui.components.PartyAsyncImage
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.VipBadge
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun PartyHomeScreen(
    profile: UserProfile?,
    roomsState: UiState<List<PartyRoom>>,
    onCycleLanguage: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onOpenRoom: (PartyRoom) -> Unit,
    onCreateRoom: (title: String, category: RoomCategory, vipOnly: Boolean, youtubeId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    var selectedCategory by remember { mutableStateOf<RoomCategory?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = profile?.lastDailyClaimDay == todayUtc

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                ShantoTopHeader(
                    title = tr(lang, "Party Stage"),
                    coins = profile?.coins ?: 10000L,
                    onCycleLanguage = onCycleLanguage,
                )
            }

            // Hero Spotlight Banner
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    shadowElevation = 10.dp,
                    border = BorderStroke(
                        1.2.dp,
                        Brush.horizontalGradient(listOf(ElectricMagenta, RoyalViolet, NeonCyan)),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(178.dp)
                        .clickable { showCreateDialog = true },
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        PartyAsyncImage(
                            resId = R.drawable.img_party_hero,
                            contentDescription = "VoxParty live stage banner",
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.94f), ObsidianBg.copy(alpha = 0.58f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = ElectricMagenta, shape = CircleShape, shadowElevation = 4.dp) {
                                    Text(
                                        text = "● LIVE",
                                        color = SnowText,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    )
                                }
                                if (profile != null) VipBadge(level = profile.vipLevel)
                            }
                            Column {
                                Text(
                                    text = tr(lang, "Host Your Live Party Room"),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SnowText,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = tr(lang, "Voice, Video, DJ & Karaoke • Free Coins"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistText,
                                )
                            }
                        }
                    }
                }
            }

            // Daily Login 1,000 Coin Claim Card
            item {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.2.dp, if (claimedToday) LiveEmerald.copy(alpha = 0.65f) else ChampagneGold.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .animateContentSize(animationSpec = spring()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(PlumContainerHigh, PlumContainer)))
                            .padding(14.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (claimedToday) LiveEmerald.copy(alpha = 0.22f) else ChampagneGold.copy(alpha = 0.22f)),
                        ) {
                            Icon(
                                Icons.Filled.CardGiftcard,
                                contentDescription = "Daily Bonus",
                                tint = if (claimedToday) LiveEmerald else ChampagneGold,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "Daily Login Bonus"),
                                style = MaterialTheme.typography.titleSmall,
                                color = SnowText,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (claimedToday) {
                                    tr(lang, "Claimed +1,000 today")
                                } else {
                                    tr(lang, "Claim +1,000 Free Coins")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (claimedToday) LiveEmerald else ChampagneGold,
                            )
                        }
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = !claimedToday && profile != null,
                            shape = CircleShape,
                            modifier = Modifier.testTag("claim_daily_bonus_button"),
                        ) {
                            Text(
                                text = if (claimedToday) tr(lang, "Done") else tr(lang, "Claim"),
                                style = MaterialTheme.typography.labelMedium,
                                color = SnowText,
                            )
                        }
                    }
                }
            }

            // Room Category Filter Chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(tr(lang, "All Rooms"), fontWeight = if (selectedCategory == null) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PlumContainer,
                            labelColor = MistText,
                            selectedContainerColor = ElectricMagenta.copy(alpha = 0.34f),
                            selectedLabelColor = SnowText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == null,
                            borderColor = PlumOutline.copy(alpha = 0.7f),
                            selectedBorderColor = ElectricMagenta,
                        ),
                        modifier = Modifier.testTag("filter_all_rooms"),
                    )
                    RoomCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(tr(lang, cat.titleEn, cat.titleBn), fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = PlumContainer,
                                labelColor = MistText,
                                selectedContainerColor = RoyalViolet.copy(alpha = 0.38f),
                                selectedLabelColor = SnowText,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == cat,
                                borderColor = PlumOutline.copy(alpha = 0.7f),
                                selectedBorderColor = NeonCyan,
                            ),
                            modifier = Modifier.testTag("filter_${cat.name.lowercase()}"),
                        )
                    }
                }
            }

            // Rooms List
            when (roomsState) {
                UiState.Loading -> item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = ElectricMagenta)
                    }
                }

                is UiState.Error -> item {
                    EmptyPartyState(
                        icon = Icons.Filled.HeadsetMic,
                        title = tr(lang, "Could not load rooms"),
                        subtitle = roomsState.message,
                    )
                }

                is UiState.Success -> {
                    val filtered = if (selectedCategory == null) {
                        roomsState.data
                    } else {
                        roomsState.data.filter { it.parsedCategory == selectedCategory }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            EmptyPartyState(
                                icon = Icons.Filled.MusicNote,
                                title = tr(lang, "No Live Rooms Yet"),
                                subtitle = tr(lang, "Tap + to launch your Voice, Video, DJ, Karaoke or VIP party room!"),
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { room ->
                            AnimatedVisibility(visible = true, enter = fadeIn()) {
                                PartyRoomCard(
                                    room = room,
                                    userVip = profile?.vipLevel ?: 1L,
                                    onClick = { onOpenRoom(room) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = ElectricMagenta,
            contentColor = SnowText,
            shape = RoundedCornerShape(18.dp),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp, pressedElevation = 12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(18.dp))
                .testTag("create_room_fab"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Party Room")
                Spacer(Modifier.width(6.dp))
                Text(tr(lang, "Go Live"), style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showCreateDialog) {
        CreateRoomDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, cat, vipOnly, yt ->
                showCreateDialog = false
                onCreateRoom(title, cat, vipOnly, yt)
            },
        )
    }
}

@Composable
private fun PartyRoomCard(
    room: PartyRoom,
    userVip: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val coverRes = when (room.parsedCategory) {
        RoomCategory.DJ -> R.drawable.img_dj_stage
        RoomCategory.KARAOKE -> R.drawable.img_karaoke_stage
        RoomCategory.VIDEO -> R.drawable.img_video_live
        RoomCategory.VIP -> R.drawable.img_vip_crown
        RoomCategory.VOICE -> R.drawable.img_party_hero
    }
    val accent = when (room.parsedCategory) {
        RoomCategory.DJ -> RoyalViolet
        RoomCategory.KARAOKE -> ElectricMagenta
        RoomCategory.VIDEO -> NeonCyan
        RoomCategory.VIP -> ChampagneGold
        RoomCategory.VOICE -> LiveEmerald
    }
    val locked = room.vipOnly && userVip < 1L

    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.62f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(PlumContainerHigh, PlumContainer)))
                .padding(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = 104.dp, height = 84.dp)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                PartyAsyncImage(
                    resId = coverRes,
                    contentDescription = room.title,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(if (room.vipOnly) Brush.horizontalGradient(listOf(ChampagneGold, ElectricMagenta)) else Brush.horizontalGradient(listOf(accent, accent)))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = room.parsedCategory.titleEn,
                        color = ObsidianBg,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SnowText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${tr(lang, "Host")}: ${room.hostName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (room.parsedCategory == RoomCategory.VIDEO) Icons.Filled.Videocam else Icons.Filled.People,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${room.activeListeners}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                        )
                    }
                    if (room.vipOnly) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GoldVipGradient)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Icon(if (locked) Icons.Filled.Lock else Icons.Filled.Star, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("VIP", color = Color(0xFF1A1000), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    LiveWaveIndicator(color = accent)
                }
            }
        }
    }
}

@Composable
private fun CreateRoomDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, RoomCategory, Boolean, String) -> Unit,
) {
    val lang = LocalAppLanguage.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(RoomCategory.VOICE) }
    var vipOnly by remember { mutableStateOf(false) }
    var ytInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(lang, "Start Party Room")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr(lang, "Room Title")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("room_title_input"),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    RoomCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (cat == RoomCategory.VIP) vipOnly = true
                            },
                            label = { Text(cat.titleEn) },
                        )
                    }
                }
                if (category == RoomCategory.DJ || category == RoomCategory.KARAOKE) {
                    OutlinedTextField(
                        value = ytInput,
                        onValueChange = { ytInput = it },
                        label = { Text(tr(lang, "YouTube URL / Video ID")) },
                        placeholder = { Text("jfKfPfyJRdk") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(tr(lang, "VIP Room Only"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = vipOnly, onCheckedChange = { vipOnly = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, category, vipOnly, ytInput) },
                enabled = title.trim().length >= 2,
                modifier = Modifier.testTag("confirm_create_room_button"),
            ) {
                Text(tr(lang, "Launch Live"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr(lang, "Cancel")) }
        },
    )
}
