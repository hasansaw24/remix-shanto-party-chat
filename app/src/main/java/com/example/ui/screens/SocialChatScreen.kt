package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.FriendEdge
import com.example.data.UserProfile
import com.example.ui.components.EMOJI_PICKER_LIST
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.ReportDialog
import com.example.ui.components.RoleBadge
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.VipBadge
import com.example.ui.theme.BubbleMineBorder
import com.example.ui.theme.BubbleMineEnd
import com.example.ui.theme.BubbleMineStart
import com.example.ui.theme.BubbleOther
import com.example.ui.theme.BubbleOtherBorder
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
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmAmber

@Composable
fun SocialChatScreen(
    profile: UserProfile?,
    publicUsersState: UiState<List<UserProfile>>,
    friendsState: UiState<List<FriendEdge>>,
    chatsState: UiState<List<ChatThread>>,
    onCycleLanguage: () -> Unit,
    onAddFriend: (UserProfile) -> Unit,
    onBlockUser: (UserProfile) -> Unit,
    onRemoveEdge: (friendId: String) -> Unit,
    onOpenChatWithUser: (UserProfile) -> Unit,
    onOpenChatThread: (ChatThread) -> Unit,
    onReportUser: (targetId: String, reason: String, details: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf<UserProfile?>(null) }

    val users = (publicUsersState as? UiState.Success)?.data.orEmpty()
        .filter { it.userId != profile?.userId }
    val friends = (friendsState as? UiState.Success)?.data.orEmpty()
    val blockedIds = remember(friends) { friends.filter { it.status == "BLOCKED" }.map { it.friendId }.toSet() }
    val friendIds = remember(friends) { friends.filter { it.status == "FRIEND" }.map { it.friendId }.toSet() }
    val chats = (chatsState as? UiState.Success)?.data.orEmpty()

    Column(modifier = modifier.fillMaxSize()) {
        ShantoTopHeader(
            title = tr(lang, "Friends & Chat"),
            coins = profile?.coins ?: 10000L,
            onCycleLanguage = onCycleLanguage,
        )

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = VelvetSurface,
            contentColor = NeonCyan,
            indicator = { tabPositions ->
                if (tabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                        color = NeonCyan,
                        height = 3.dp,
                    )
                }
            },
            divider = { HorizontalDivider(color = PlumOutline.copy(alpha = 0.55f)) },
        ) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                selectedContentColor = SnowText,
                unselectedContentColor = MistText,
                text = { Text(tr(lang, "Chats"), fontWeight = if (tabIndex == 0) FontWeight.Bold else FontWeight.Medium) },
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                selectedContentColor = SnowText,
                unselectedContentColor = MistText,
                text = { Text(tr(lang, "Friends"), fontWeight = if (tabIndex == 1) FontWeight.Bold else FontWeight.Medium) },
            )
            Tab(
                selected = tabIndex == 2,
                onClick = { tabIndex = 2 },
                selectedContentColor = SnowText,
                unselectedContentColor = MistText,
                text = { Text(tr(lang, "Discover"), fontWeight = if (tabIndex == 2) FontWeight.Bold else FontWeight.Medium) },
            )
        }

        when (tabIndex) {
            0 -> {
                if (chats.isEmpty()) {
                    EmptyPartyState(
                        icon = Icons.AutoMirrored.Filled.Chat,
                        title = tr(lang, "No Private Chats Yet"),
                        subtitle = tr(lang, "Open Discover tab to message any member!"),
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(chats, key = { it.id }) { thread ->
                            val otherIndex = if (thread.participants.firstOrNull() == profile?.userId) 1 else 0
                            val otherName = thread.participantNames.getOrNull(otherIndex) ?: "Friend"
                            Surface(
                                color = PlumContainer,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenChatThread(thread) },
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(ElectricMagenta, RoyalViolet))),
                                    ) {
                                        Text(otherName.take(1).uppercase(), color = SnowText, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(otherName, style = MaterialTheme.typography.titleSmall, color = SnowText, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = thread.lastMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val activeFriends = friends.filter { it.status == "FRIEND" }
                val blockedList = friends.filter { it.status == "BLOCKED" }
                if (activeFriends.isEmpty() && blockedList.isEmpty()) {
                    EmptyPartyState(
                        icon = Icons.Filled.People,
                        title = tr(lang, "Your Friends List is Empty"),
                        subtitle = tr(lang, "Add members by Unique ID (SP-...)"),
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(activeFriends, key = { it.id }) { edge ->
                            Surface(
                                color = PlumContainer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(LiveEmerald.copy(alpha = 0.25f)),
                                    ) {
                                        Text(edge.friendName.take(1).uppercase(), color = LiveEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(edge.friendName, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                            VipBadge(level = edge.friendVip)
                                        }
                                        Text(edge.friendUniqueId, color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { onRemoveEdge(edge.friendId) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove Friend", tint = ElectricMagenta)
                                    }
                                }
                            }
                        }
                        if (blockedList.isNotEmpty()) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Text(tr(lang, "Blocked Users"), color = ElectricMagenta, style = MaterialTheme.typography.labelLarge)
                            }
                            items(blockedList, key = { it.id }) { edge ->
                                Surface(color = PlumContainerHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                        Text("${edge.friendName} (${edge.friendUniqueId})", color = Color.White, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { onRemoveEdge(edge.friendId) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Unblock", tint = NeonCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                val filteredUsers = users.filter {
                    val q = search.trim().lowercase()
                    q.isBlank() || it.displayName.lowercase().contains(q) || it.uniqueUserId.lowercase().contains(q)
                }
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
                        placeholder = { Text(tr(lang, "Search name or ID (SP-...)"), color = DimText) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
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
                            .fillMaxWidth()
                            .padding(16.dp)
                            .testTag("discover_user_search"),
                    )
                    if (filteredUsers.isEmpty()) {
                        EmptyPartyState(
                            icon = Icons.Filled.People,
                            title = tr(lang, "No Other Members Found"),
                            subtitle = tr(lang, "New members appear here after Google sign-in"),
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filteredUsers, key = { it.userId }) { user ->
                                val isFriend = friendIds.contains(user.userId)
                                val isBlocked = blockedIds.contains(user.userId)
                                Surface(
                                    color = PlumContainer,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(listOf(RoyalViolet, ElectricMagenta))),
                                            ) {
                                                Text(user.displayName.take(1).uppercase(), color = SnowText, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(user.displayName, color = SnowText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                                    VipBadge(level = user.vipLevel)
                                                }
                                                Text(user.uniqueUserId, color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                                                RoleBadge(role = user.parsedRole, modifier = Modifier.padding(top = 3.dp))
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            if (!isBlocked) {
                                                IconButton(onClick = { onOpenChatWithUser(user) }) {
                                                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Private Chat", tint = NeonCyan)
                                                }
                                            }
                                            IconButton(onClick = { if (isFriend) onRemoveEdge(user.userId) else onAddFriend(user) }) {
                                                Icon(
                                                    Icons.Filled.PersonAdd,
                                                    contentDescription = "Add Friend",
                                                    tint = if (isFriend) LiveEmerald else SnowText,
                                                )
                                            }
                                            IconButton(onClick = { onBlockUser(user) }) {
                                                Icon(Icons.Filled.Block, contentDescription = "Block User", tint = ElectricMagenta)
                                            }
                                            IconButton(onClick = { reportTarget = user }) {
                                                Icon(Icons.Filled.Report, contentDescription = "Report User", tint = WarmAmber)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { target ->
        ReportDialog(
            targetType = "USER",
            targetLabel = "${target.displayName} (${target.uniqueUserId})",
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                onReportUser(target.userId, reason, details)
                reportTarget = null
            },
        )
    }
}

@Composable
fun PrivateChatDetailScreen(
    thread: ChatThread,
    currentUserId: String,
    messagesState: UiState<List<ChatMessage>>,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
) {
    BackHandler { onBack() }

    val lang = LocalAppLanguage.current
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var showEmojiStrip by remember { mutableStateOf(false) }
    val otherIndex = if (thread.participants.firstOrNull() == currentUserId) 1 else 0
    val otherName = thread.participantNames.getOrNull(otherIndex) ?: "Friend"
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
    ) {
        Surface(color = VelvetSurface, tonalElevation = 4.dp) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("private_chat_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SnowText)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricMagenta, RoyalViolet))),
                    ) {
                        Text(otherName.take(1).uppercase(), color = SnowText, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(otherName, style = MaterialTheme.typography.titleMedium, color = SnowText, fontWeight = FontWeight.Bold)
                        Text(tr(lang, "Direct Message"), style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                }
                HorizontalDivider(color = PlumOutline.copy(alpha = 0.6f))
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
            items(messages, key = { it.id }) { msg ->
                val mine = msg.senderId == currentUserId
                val bubbleShape = if (mine) {
                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 5.dp)
                } else {
                    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 5.dp, bottomEnd = 18.dp)
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = Color.Transparent,
                        shape = bubbleShape,
                        border = BorderStroke(1.dp, if (mine) BubbleMineBorder else BubbleOtherBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .widthIn(max = 296.dp)
                            .align(if (mine) Alignment.CenterEnd else Alignment.CenterStart),
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    if (mine) Brush.linearGradient(listOf(BubbleMineStart, BubbleMineEnd))
                                    else Brush.linearGradient(listOf(BubbleOther, Color(0xFF172142)))
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            if (!mine) {
                                Text(
                                    text = otherName,
                                    color = NeonCyan,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = msg.text,
                                color = SnowText,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 21.sp),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = showEmojiStrip) {
            Surface(color = VelvetSurface) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("private_chat_emoji_strip"),
                ) {
                    EMOJI_PICKER_LIST.forEach { emoji ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PlumContainerHigh)
                                .clickable { input += emoji },
                        ) {
                            Text(emoji, fontSize = 20.sp)
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = PlumOutline.copy(alpha = 0.55f))
        Surface(color = VelvetSurface) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp)) {
                IconButton(
                    onClick = { showEmojiStrip = !showEmojiStrip },
                    modifier = Modifier.testTag("private_chat_emoji_button"),
                ) {
                    Icon(
                        Icons.Filled.Mood,
                        contentDescription = tr(lang, "Emojis"),
                        tint = if (showEmojiStrip) NeonCyan else MistText,
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text(tr(lang, "Type a message..."), color = DimText) },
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
                    modifier = Modifier.weight(1f).testTag("private_chat_input"),
                )
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSend(input)
                            input = ""
                            showEmojiStrip = false
                        }
                    },
                    modifier = Modifier.testTag("private_chat_send"),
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
                            contentDescription = "Send Message",
                            tint = SnowText,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}
