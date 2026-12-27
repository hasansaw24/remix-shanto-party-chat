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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.EarningTier
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.UserProfile
import com.example.data.WalletEconomics
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.GoldVipGradient
import com.example.ui.components.LiveWaveIndicator
import com.example.ui.components.PartyAsyncImage
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.VipBadge
import com.example.ui.components.VoxPartyHexEmblem
import com.example.ui.components.formatCoins
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular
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
    onOpenWallet: () -> Unit = {},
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

    val currentTier = remember(profile) { EarningTier.resolve(profile) }
    val nextTier = remember(currentTier) { EarningTier.nextTier(currentTier) }
    val tierProgress = remember(profile) { EarningTier.progressFraction(profile) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                ShantoTopHeader(
                    title = tr(lang, "Live Rooms"),
                    coins = profile?.coins ?: 10000L,
                    onCycleLanguage = onCycleLanguage,
                    onCoinClick = onOpenWallet,
                )
            }

            // Live VIP Earning Tier Progress Bar
            item {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.38f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable(onClick = onOpenWallet)
                        .testTag("vip_tier_progress_card"),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VoxPartyHexEmblem(size = 30.dp)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${currentTier.title} Earning Tier",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SnowText,
                                    )
                                    Text(
                                        text = if (nextTier != null) {
                                            "Next: ${nextTier.title} (${formatCoins(currentTier.nextMilestoneCoins)} coins)"
                                        } else {
                                            "Max tier unlocked • Priority payouts active"
                                        },
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = DimText,
                                    )
                                }
                            }
                            Surface(
                                color = NeonEmerald.copy(alpha = 0.14f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        Icons.Filled.TrendingUp,
                                        contentDescription = null,
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = currentTier.multiplierLabel,
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = NeonEmerald,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(SurfaceHigh)
                                .border(0.5.dp, CardBorder, CircleShape),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(tierProgress)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(MetallicGold, AmberHighlight, NeonEmerald)
                                        )
                                    ),
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${currentTier.coinToGemPercent}% Gift→Gems",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = MetallicGold,
                            )
                            Text(
                                text = "${currentTier.platformFeePercent}% Platform Fee • Open Wallet →",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = ElectricCyan,
                            )
                        }
                    }
                }
            }

            // Sleek Obsidian & Gold Host Spotlight Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedSurface,
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(MetallicGold.copy(alpha = 0.48f), CardBorder, ElectricCyan.copy(alpha = 0.4f))
                        ),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { showCreateDialog = true },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(MetallicGold.copy(alpha = 0.12f), ElevatedSurface, ElectricCyan.copy(alpha = 0.08f))
                                )
                            )
                            .padding(16.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(color = NeonEmerald, shape = CircleShape) {
                                    Text(
                                        text = "● LIVE",
                                        color = VoidObsidian,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                if (profile != null) VipBadge(level = profile.vipLevel)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = tr(lang, "Host & Earn Live"),
                                style = MaterialTheme.typography.titleLarge,
                                color = SnowText,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tr(lang, "Voice • Video • Gifts • VIP Pools"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        VoxPartyHexEmblem(size = 64.dp)
                    }
                }
            }

            // Daily Login 1,000 Coin Claim Card
            item {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        if (claimedToday) NeonEmerald.copy(alpha = 0.45f) else MetallicGold.copy(alpha = 0.48f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .animateContentSize(animationSpec = spring()),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (claimedToday) NeonEmerald.copy(alpha = 0.16f)
                                    else MetallicGold.copy(alpha = 0.16f)
                                ),
                        ) {
                            Icon(
                                Icons.Filled.CardGiftcard,
                                contentDescription = "Daily Bonus",
                                tint = if (claimedToday) NeonEmerald else MetallicGold,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "Daily Login Bonus"),
                                style = MaterialTheme.typography.titleSmall,
                                color = SnowText,
                            )
                            Text(
                                text = if (claimedToday) {
                                    tr(lang, "Claimed +1,000 today")
                                } else {
                                    tr(lang, "Claim +1,000 Free Coins")
                                },
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = if (claimedToday) NeonEmerald else MetallicGold,
                            )
                        }
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = !claimedToday && profile != null,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MetallicGold,
                                contentColor = VoidObsidian,
                                disabledContainerColor = SurfaceHigh,
                                disabledContentColor = DimText,
                            ),
                            modifier = Modifier.testTag("claim_daily_bonus_button"),
                        ) {
                            Text(
                                text = if (claimedToday) tr(lang, "Done") else tr(lang, "Claim"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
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
                        label = { Text(tr(lang, "All Rooms")) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = ElevatedSurface,
                            labelColor = MistText,
                            selectedContainerColor = MetallicGold.copy(alpha = 0.2f),
                            selectedLabelColor = AmberHighlight,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == null,
                            borderColor = CardBorder,
                            selectedBorderColor = MetallicGold,
                        ),
                        modifier = Modifier.testTag("filter_all_rooms"),
                    )
                    listOf(
                        RoomCategory.VOICE,
                        RoomCategory.VIDEO,
                        RoomCategory.VIP,
                        RoomCategory.KARAOKE,
                    ).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(tr(lang, cat.titleEn, cat.titleBn)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedSurface,
                                labelColor = MistText,
                                selectedContainerColor = ElectricCyan.copy(alpha = 0.16f),
                                selectedLabelColor = ElectricCyan,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == cat,
                                borderColor = CardBorder,
                                selectedBorderColor = ElectricCyan,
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
                        CircularProgressIndicator(color = MetallicGold)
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
                                subtitle = tr(lang, "Tap Go Live to launch your Voice, Video, Karaoke or VIP room!"),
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
            containerColor = MetallicGold,
            contentColor = VoidObsidian,
            shape = RoundedCornerShape(16.dp),
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp, pressedElevation = 10.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("create_room_fab"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create Party Room")
                Spacer(Modifier.width(6.dp))
                Text(tr(lang, "Go Live"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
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
    val coverRes: Int? = when (room.parsedCategory) {
        RoomCategory.KARAOKE -> R.drawable.ic_room_karaoke
        RoomCategory.VIDEO -> R.drawable.ic_room_video
        RoomCategory.VIP -> R.drawable.ic_vip_crown
        RoomCategory.VOICE, RoomCategory.DJ -> null
    }
    val categoryLabel = if (room.parsedCategory == RoomCategory.DJ) "Voice" else room.parsedCategory.titleEn
    val accent = when (room.parsedCategory) {
        RoomCategory.KARAOKE -> ElectricCyan
        RoomCategory.VIDEO -> ElectricCyan
        RoomCategory.VIP -> MetallicGold
        RoomCategory.VOICE, RoomCategory.DJ -> NeonEmerald
    }
    val locked = room.vipOnly && userVip < 1L
    val multiplier = remember(room.category, room.vipOnly) { WalletEconomics.roomMultiplier(room) }
    val giftPool = remember(room.category, room.vipOnly, room.activeListeners) {
        WalletEconomics.roomGiftPoolCoins(room)
    }

    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            if (room.vipOnly) MetallicGold.copy(alpha = 0.55f) else CardBorder,
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(width = 96.dp, height = 80.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(accent.copy(alpha = 0.18f), SurfaceHigh))
                        )
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                ) {
                    if (coverRes != null) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(coverRes),
                            contentDescription = room.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.HeadsetMic,
                            contentDescription = room.title,
                            tint = accent,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(if (room.vipOnly) MetallicGold else accent)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = categoryLabel,
                            color = VoidObsidian,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = SnowText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (room.vipOnly) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(GoldVipGradient)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    if (locked) Icons.Filled.Lock else Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = VoidObsidian,
                                    modifier = Modifier.size(11.dp),
                                )
                                Spacer(Modifier.width(2.dp))
                                Text("VIP", color = VoidObsidian, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${tr(lang, "Host")}: ${room.hostName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Active Host Multiplier Badge
                        Surface(
                            color = NeonEmerald.copy(alpha = 0.14f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "$multiplier Host",
                                    color = NeonEmerald,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                )
                            }
                        }
                        // Active Gift Pool Badge
                        Surface(
                            color = MetallicGold.copy(alpha = 0.14f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Icon(
                                    Icons.Filled.CardGiftcard,
                                    contentDescription = null,
                                    tint = MetallicGold,
                                    modifier = Modifier.size(11.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${formatCoins(giftPool)} Pool",
                                    color = AmberHighlight,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (room.parsedCategory == RoomCategory.VIDEO) Icons.Filled.Videocam else Icons.Filled.People,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${formatCoins(room.activeListeners)} live",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MistText,
                    )
                }
                LiveWaveIndicator(color = accent)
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
                    listOf(
                        RoomCategory.VOICE,
                        RoomCategory.VIDEO,
                        RoomCategory.VIP,
                        RoomCategory.KARAOKE,
                    ).forEach { cat ->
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
                if (category == RoomCategory.KARAOKE) {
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
