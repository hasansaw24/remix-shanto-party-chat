package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.AppLanguage
import com.example.core.InAppUpdateController
import com.example.core.InAppUpdateState
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.trShort
import com.example.data.ChatThread
import com.example.data.PartyRoom
import com.example.data.ShantoDefaults
import com.example.data.ShantoRepository
import com.example.data.UserRole
import com.example.data.signOutUser
import com.google.firebase.auth.FirebaseAuth
import com.example.ui.components.AmbientPartyBackground
import com.example.ui.components.MinimizedRoomBar
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import com.example.data.EarningTier
import com.example.data.MeHubPreferences
import com.example.data.WalletEconomics
import com.example.data.WalletLocalStore
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EarnWalletScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.ManagementDashboardScreen
import com.example.ui.screens.PartyHomeScreen
import com.example.ui.screens.PrivateChatDetailScreen
import com.example.ui.screens.ProfileHubScreen
import com.example.ui.screens.RoleApplicationFormScreen
import com.example.ui.screens.RoleHierarchyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialChatScreen
import com.example.ui.screens.UserProfileDetailScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.GlassSurfaceHigh
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.ShantoPartyTheme
import com.example.ui.theme.SnowText
import com.example.ui.theme.VelvetSurface
import com.example.viewmodel.ShantoViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private data class NavTab(
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector,
    val tag: String,
)

private val mainTabs = listOf(
    NavTab("Live", "Live", Icons.Filled.HeadsetMic, "nav_live"),
    NavTab("Explore", "Explore", Icons.Filled.Explore, "nav_explore"),
    NavTab("Messages", "Messages", Icons.Filled.ChatBubble, "nav_messages"),
    NavTab("Me", "Me", Icons.Filled.Person, "nav_me"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShantoPartyTheme(darkTheme = true) {
                ShantoRootApp()
            }
        }
    }
}

@Composable
private fun ShantoRootApp() {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var authLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = authLanguage,
            onCycleLanguage = { authLanguage = AppLanguage.ENGLISH },
            onAuthSuccess = { currentUser = auth.currentUser },
        )
    } else {
        key(user.uid) {
            val vm: ShantoViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val repo = ShantoRepository(app.applicationContext)
                        ShantoViewModel(
                            repo = repo,
                            currentUserId = user.uid,
                            currentUserEmail = user.email.orEmpty(),
                            emailVerified = user.isEmailVerified,
                        )
                    }
                },
            )
            ShantoAppShell(vm = vm)
        }
    }
}

@Composable
private fun ShantoAppShell(vm: ShantoViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val updateController = remember(context) { InAppUpdateController(context.applicationContext) }
    val updateState by updateController.state.collectAsStateWithLifecycle()
    val updateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) {
            vm.postToast("Update dismissed. You can update anytime from Hub.")
        }
    }
    DisposableEffect(updateController) {
        updateController.startListening()
        updateController.checkForUpdates(launcher = updateLauncher, manual = false, autoStartFlow = false)
        onDispose { updateController.stopListening() }
    }

    val language by vm.language.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val roomsState by vm.roomsState.collectAsStateWithLifecycle()
    val usersState by vm.publicUsersState.collectAsStateWithLifecycle()
    val giftsState by vm.giftsState.collectAsStateWithLifecycle()
    val tracksState by vm.musicTracksState.collectAsStateWithLifecycle()
    val coinHistoryState by vm.coinHistoryState.collectAsStateWithLifecycle()
    val friendsState by vm.friendsState.collectAsStateWithLifecycle()
    val chatsState by vm.chatsState.collectAsStateWithLifecycle()
    val myAppsState by vm.myApplicationsState.collectAsStateWithLifecycle()
    val pendingAppsState by vm.pendingApplicationsState.collectAsStateWithLifecycle()
    val agenciesState by vm.agenciesState.collectAsStateWithLifecycle()
    val agencyHostsState by vm.agencyHostsState.collectAsStateWithLifecycle()
    val reportsState by vm.reportsState.collectAsStateWithLifecycle()
    val logsState by vm.adminLogsState.collectAsStateWithLifecycle()
    val vipConfigsState by vm.vipConfigsState.collectAsStateWithLifecycle()
    val gameConfigsState by vm.gameConfigsState.collectAsStateWithLifecycle()
    val roomMessagesState by vm.activeRoomMessages.collectAsStateWithLifecycle()
    val roomSeatsState by vm.activeRoomSeats.collectAsStateWithLifecycle()
    val chatMessagesState by vm.activeChatMessages.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toast) {
        val msg = toast
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeToast()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeRoom by remember { mutableStateOf<PartyRoom?>(null) }
    var activeRoomStartedAtMs by remember { mutableStateOf(0L) }
    var isRoomMinimized by remember { mutableStateOf(false) }
    var roomMicOn by remember { mutableStateOf(false) }
    var activeChat by remember { mutableStateOf<ChatThread?>(null) }
    var openAppFormRole by remember { mutableStateOf<UserRole?>(null) }
    var openDashboardRole by remember { mutableStateOf<UserRole?>(null) }
    var showRoleHierarchy by remember { mutableStateOf(false) }
    var showWallet by remember { mutableStateOf(false) }
    var showProfileDetail by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val walletStore = remember(context) { WalletLocalStore(context.applicationContext) }
    var walletSnapshot by remember(vm.currentUserId) { mutableStateOf(walletStore.load(vm.currentUserId)) }
    val meHubPrefs = remember(context) { MeHubPreferences(context.applicationContext) }
    var meHubSnapshot by remember(vm.currentUserId) { mutableStateOf(meHubPrefs.load(vm.currentUserId)) }

    val profile = (profileState as? UiState.Success)?.data
    val gifts = (giftsState as? UiState.Success)?.data ?: ShantoDefaults.defaultGifts
    val allUsers = (usersState as? UiState.Success)?.data.orEmpty()
    val rooms = (roomsState as? UiState.Success)?.data.orEmpty()
    val friendsList = (friendsState as? UiState.Success)?.data.orEmpty()
    val friendsCount = friendsList.count { it.status == "FRIEND" }
    val blockedEdges = friendsList.filter { it.status == "BLOCKED" }
    val userEmail = Firebase.auth.currentUser?.email.orEmpty()
    val myApps = (myAppsState as? UiState.Success)?.data.orEmpty()
    val pendingApps = (pendingAppsState as? UiState.Success)?.data.orEmpty()
    val agencies = (agenciesState as? UiState.Success)?.data.orEmpty()
    val agencyHosts = (agencyHostsState as? UiState.Success)?.data.orEmpty()
    val reports = (reportsState as? UiState.Success)?.data.orEmpty()
    val logs = (logsState as? UiState.Success)?.data.orEmpty()
    val vipConfigs = (vipConfigsState as? UiState.Success)?.data ?: ShantoDefaults.defaultVipTiers
    val gameConfigs = (gameConfigsState as? UiState.Success)?.data ?: ShantoDefaults.defaultGames

    val exitCurrentRoom: () -> Unit = {
        val room = activeRoom
        if (room != null && activeRoomStartedAtMs > 0L) {
            val mins = ((System.currentTimeMillis() - activeRoomStartedAtMs) / 60_000L).toInt()
            if (mins >= 1) {
                walletSnapshot = walletStore.addVoiceMinutes(vm.currentUserId, mins)
            }
        }
        val mySeat = (roomSeatsState as? UiState.Success)?.data
            ?.firstOrNull { it.userId.isNotBlank() && it.userId == vm.currentUserId }
        if (room != null && mySeat != null) {
            vm.toggleRoomSeat(room.id, mySeat.seatIndex.toInt(), leave = true, muted = false)
        }
        vm.openRoom(null)
        activeRoom = null
        activeRoomStartedAtMs = 0L
        isRoomMinimized = false
        roomMicOn = false
    }

    val toggleMiniRoomMic: () -> Unit = {
        val nextMic = !roomMicOn
        roomMicOn = nextMic
        val room = activeRoom
        val mySeat = (roomSeatsState as? UiState.Success)?.data
            ?.firstOrNull { it.userId.isNotBlank() && it.userId == vm.currentUserId }
        if (room != null && mySeat != null) {
            vm.toggleRoomSeat(room.id, mySeat.seatIndex.toInt(), leave = false, muted = !nextMic)
        }
    }

    CompositionLocalProvider(LocalAppLanguage provides language) {
        when {
            activeRoom != null && !isRoomMinimized -> {
                val room = activeRoom!!
                LiveRoomScreen(
                    room = room,
                    profile = profile,
                    messagesState = roomMessagesState,
                    seatsState = roomSeatsState,
                    gifts = gifts,
                    micOn = roomMicOn,
                    onMicChange = { roomMicOn = it },
                    onMinimize = { isRoomMinimized = true },
                    onLeave = exitCurrentRoom,
                    onSendMessage = { vm.sendRoomMessage(room.id, it) },
                    onSendGift = { vm.sendGiftInRoom(room.id, room.hostId, it) },
                    onToggleSeat = { idx, leave, muted -> vm.toggleRoomSeat(room.id, idx, leave, muted) },
                    onUpdateYoutube = { vm.updateRoomYoutube(room.id, it) },
                    onEndRoom = {
                        vm.endRoom(room.id) {
                            exitCurrentRoom()
                        }
                    },
                    onReportRoom = { r, d -> vm.submitReport("ROOM", room.id, r, d) },
                )
            }

            activeChat != null -> {
                val thread = activeChat!!
                PrivateChatDetailScreen(
                    thread = thread,
                    currentUserId = vm.currentUserId,
                    messagesState = chatMessagesState,
                    onBack = {
                        vm.openChat(null)
                        activeChat = null
                    },
                    onSend = { vm.sendPrivateMessage(thread.id, thread.participants, it) },
                )
            }

            showRoleHierarchy -> {
                RoleHierarchyScreen(
                    profile = profile,
                    isSuperAdminOverride = vm.isOwner,
                    onBack = { showRoleHierarchy = false },
                )
            }

            openAppFormRole != null -> {
                val role = openAppFormRole!!
                RoleApplicationFormScreen(
                    requestedRole = role,
                    profile = profile,
                    myApplications = myApps,
                    onBack = { openAppFormRole = null },
                    onSubmit = { ag, reg, exp, mot, contact ->
                        vm.submitRoleApplication(role, ag, reg, exp, mot, contact)
                    },
                )
            }

            openDashboardRole != null -> {
                val dashRole = openDashboardRole!!
                ManagementDashboardScreen(
                    dashboardRole = dashRole,
                    profile = profile,
                    isOwner = vm.isOwner,
                    allUsers = allUsers,
                    rooms = rooms,
                    pendingApplications = pendingApps,
                    agencies = agencies,
                    agencyHosts = agencyHosts,
                    reports = reports,
                    logs = logs,
                    vipConfigs = vipConfigs,
                    gameConfigs = gameConfigs,
                    onBack = { openDashboardRole = null },
                    onOpenApplicationForm = {
                        openDashboardRole = null
                        openAppFormRole = it
                    },
                    onReviewApplication = vm::reviewApplication,
                    onAppointRole = vm::appointRole,
                    onSuperAdminAdjustUser = vm::superAdminAdjustUser,
                    onToggleBlockUser = vm::toggleBlockUser,
                    onCreateGift = vm::createGift,
                    onSaveVip = vm::saveVipConfig,
                    onSaveGame = vm::saveGameConfig,
                    onRegisterAgency = vm::registerAgency,
                    onRegisterHost = vm::registerHost,
                    onSelectAgency = vm::selectAgency,
                    onEndRoom = { vm.endRoom(it) },
                    onResolveReport = vm::resolveReport,
                )
            }

            showWallet -> {
                BackHandler { showWallet = false }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianBg)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        IconButton(
                            onClick = { showWallet = false },
                            modifier = Modifier.testTag("wallet_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = SnowText,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Wallet & Earnings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SnowText,
                        )
                    }
                    EarnWalletScreen(
                        profile = profile,
                        coinHistoryState = coinHistoryState,
                        walletSnapshot = walletSnapshot,
                        onCycleLanguage = vm::cycleLanguage,
                        onClaimDailyBonus = {
                            walletSnapshot = walletStore.recordClaimedStreak(vm.currentUserId, profile?.lastDailyClaimDay)
                            vm.claimDailyBonus()
                        },
                        onSubmitKyc = { name, docType, last4 ->
                            walletSnapshot = walletStore.submitKyc(vm.currentUserId, name, docType, last4)
                            vm.postToast("KYC submitted for review (preview)")
                        },
                        onRequestPayout = { gems, method, account ->
                            val tier = EarningTier.resolve(profile)
                            val netUsd = WalletEconomics.netUsdAfterFee(gems, tier)
                            walletSnapshot = walletStore.queuePayoutHold(
                                userId = vm.currentUserId,
                                gemsAmount = gems,
                                netUsd = netUsd,
                                feePercent = tier.platformFeePercent,
                                method = method,
                                accountInput = account,
                            )
                            vm.postToast("Queued ${WalletEconomics.formatUsd(netUsd)} into 72h anti-fraud hold")
                        },
                        onNotify = vm::postToast,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            showProfileDetail -> {
                UserProfileDetailScreen(
                    profile = profile,
                    isOwner = vm.isOwner,
                    friendsCount = friendsCount,
                    snapshot = meHubSnapshot,
                    onBack = { showProfileDetail = false },
                    onCycleSeason = {
                        meHubSnapshot = meHubPrefs.cycleSeasonalTheme(vm.currentUserId)
                    },
                    onUpdateIdentity = { name, bio, frame, gender, region ->
                        meHubSnapshot = meHubPrefs.updateIdentity(vm.currentUserId, gender, region)
                        vm.updateProfile(
                            name = name,
                            bio = bio,
                            frame = frame,
                            hideOnline = profile?.privacyHideOnline ?: false,
                            allowDm = profile?.privacyAllowDm ?: true,
                        )
                    },
                    onAddWallOfFameSlot = { item ->
                        meHubSnapshot = meHubPrefs.addWallOfFameSlot(vm.currentUserId, item)
                        vm.postToast("Added '${item.title}' to Wall of Fame")
                    },
                    onRemoveWallOfFameSlot = { id ->
                        meHubSnapshot = meHubPrefs.removeWallOfFameSlot(vm.currentUserId, id)
                    },
                    onAddAlbumUri = { uri ->
                        meHubSnapshot = meHubPrefs.addAlbumUri(vm.currentUserId, uri)
                        vm.postToast("Photo added to Album")
                    },
                    onRemoveAlbumUri = { uri ->
                        meHubSnapshot = meHubPrefs.removeAlbumUri(vm.currentUserId, uri)
                    },
                    onNotify = vm::postToast,
                )
            }

            showSettings -> {
                SettingsScreen(
                    language = language,
                    profile = profile,
                    userEmail = userEmail,
                    userId = vm.currentUserId,
                    snapshot = meHubSnapshot,
                    blockedEdges = blockedEdges,
                    updateState = updateState,
                    onBack = { showSettings = false },
                    onSetLanguage = vm::setLanguage,
                    onToggleSystemFilePicker = { enabled ->
                        meHubSnapshot = meHubPrefs.setUseSystemFilePicker(vm.currentUserId, enabled)
                        vm.postToast(if (enabled) "System file picker enabled" else "In-app picker enabled")
                    },
                    onVerifySecurityCode = { code ->
                        meHubPrefs.verifySecurityCode(vm.currentUserId, code)
                    },
                    onSaveSecurityCode = { code ->
                        meHubSnapshot = meHubPrefs.setSecurityCode(vm.currentUserId, code)
                        vm.postToast("Security code updated")
                    },
                    onVerifyVaultPassword = { password ->
                        meHubPrefs.verifyVaultPassword(vm.currentUserId, password)
                    },
                    onSaveVaultPassword = { password ->
                        meHubSnapshot = meHubPrefs.setVaultPassword(vm.currentUserId, password)
                        vm.postToast("Password updated")
                    },
                    onUnblockUser = { targetId ->
                        vm.removeFriend(targetId)
                        vm.postToast("Account removed from blacklist")
                    },
                    onCheckForUpdates = {
                        updateController.checkForUpdates(
                            launcher = updateLauncher,
                            manual = true,
                            autoStartFlow = true,
                        )
                    },
                    onSignOut = {
                        showSettings = false
                        signOutUser(credentialManager, scope)
                    },
                    onNotify = vm::postToast,
                )
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                    val useRail = maxWidth >= 600.dp
                    Scaffold(
                        containerColor = ObsidianBg,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = PlumContainerHigh,
                                    contentColor = Color.White,
                                )
                            }
                        },
                        bottomBar = {
                            if (!useRail) {
                                Column(modifier = Modifier.background(ObsidianBg)) {
                                    val miniRoom = activeRoom
                                    if (miniRoom != null && isRoomMinimized) {
                                        MinimizedRoomBar(
                                            room = miniRoom,
                                            micOn = roomMicOn,
                                            onToggleMic = toggleMiniRoomMic,
                                            onExpand = { isRoomMinimized = false },
                                            onExit = exitCurrentRoom,
                                        )
                                    }
                                    HorizontalDivider(color = PlumOutline)
                                    NavigationBar(
                                        containerColor = VelvetSurface,
                                        windowInsets = WindowInsets.navigationBars,
                                    ) {
                                        mainTabs.forEachIndexed { idx, tab ->
                                            NavigationBarItem(
                                                selected = selectedTab == idx,
                                                onClick = { selectedTab = idx },
                                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                                label = { Text(trShort(language, tab.labelEn, tab.labelBn), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = ChampagneGold,
                                                    selectedTextColor = ChampagneGold,
                                                    indicatorColor = ChampagneGold.copy(alpha = 0.16f),
                                                    unselectedIconColor = MistText.copy(alpha = 0.72f),
                                                    unselectedTextColor = MistText.copy(alpha = 0.72f),
                                                ),
                                                modifier = Modifier.testTag(tab.tag),
                                            )
                                        }
                                    }
                                }
                            }
                        },
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .windowInsetsPadding(WindowInsets.statusBars),
                        ) {
                            if (useRail) {
                                NavigationRail(
                                    containerColor = VelvetSurface,
                                    modifier = Modifier.fillMaxHeight(),
                                ) {
                                    mainTabs.forEachIndexed { idx, tab ->
                                        NavigationRailItem(
                                            selected = selectedTab == idx,
                                            onClick = { selectedTab = idx },
                                            icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                            label = { Text(trShort(language, tab.labelEn, tab.labelBn)) },
                                            colors = NavigationRailItemDefaults.colors(
                                                selectedIconColor = ChampagneGold,
                                                selectedTextColor = ChampagneGold,
                                                indicatorColor = ChampagneGold.copy(alpha = 0.16f),
                                                unselectedIconColor = MistText.copy(alpha = 0.72f),
                                                unselectedTextColor = MistText.copy(alpha = 0.72f),
                                            ),
                                        )
                                    }
                                }
                            }
                            AmbientPartyBackground(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 720.dp)
                                        .align(Alignment.TopCenter),
                                ) {
                                AnimatedContent(
                                    targetState = selectedTab,
                                    transitionSpec = {
                                        val dir = if (targetState > initialState) 1 else -1
                                        (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 18 * dir })
                                            .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -it / 24 * dir })
                                    },
                                    label = "tab_transition",
                                ) { currentTab ->
                                when (currentTab) {
                                    0 -> PartyHomeScreen(
                                        profile = profile,
                                        roomsState = roomsState,
                                        onCycleLanguage = vm::cycleLanguage,
                                        onClaimDailyBonus = {
                                            walletSnapshot = walletStore.recordClaimedStreak(vm.currentUserId, profile?.lastDailyClaimDay)
                                            vm.claimDailyBonus()
                                        },
                                        onOpenRoom = { r ->
                                            vm.openRoom(r.id)
                                            activeRoom = r
                                            activeRoomStartedAtMs = System.currentTimeMillis()
                                            isRoomMinimized = false
                                        },
                                        onOpenWallet = { showWallet = true },
                                        onCreateRoom = { title, cat, vipOnly, yt ->
                                            vm.createRoom(title, cat, vipOnly, yt) { newId ->
                                                val created = PartyRoom(
                                                    id = newId,
                                                    title = title,
                                                    category = cat.name,
                                                    hostId = vm.currentUserId,
                                                    hostName = profile?.displayName ?: "Host",
                                                    vipOnly = vipOnly,
                                                    youtubeVideoId = ShantoDefaults.extractSafeYoutubeId(yt),
                                                    activeListeners = 1L,
                                                    status = "LIVE",
                                                )
                                                vm.openRoom(newId)
                                                activeRoom = created
                                                activeRoomStartedAtMs = System.currentTimeMillis()
                                                isRoomMinimized = false
                                            }
                                        },
                                    )

                                    1 -> ExploreScreen(
                                        profile = profile,
                                        tracksState = tracksState,
                                        gifts = gifts,
                                        onCycleLanguage = vm::cycleLanguage,
                                        onAddTrack = vm::addMusicTrack,
                                        onPlayGame = vm::playMiniGame,
                                    )

                                    2 -> SocialChatScreen(
                                        profile = profile,
                                        publicUsersState = usersState,
                                        friendsState = friendsState,
                                        chatsState = chatsState,
                                        onCycleLanguage = vm::cycleLanguage,
                                        onAddFriend = { vm.setFriendStatus(it, "FRIEND") },
                                        onBlockUser = { vm.setFriendStatus(it, "BLOCKED") },
                                        onRemoveEdge = vm::removeFriend,
                                        onOpenChatWithUser = { target ->
                                            vm.openPrivateChatWith(target) { cid ->
                                                val sorted = listOf(vm.currentUserId, target.userId).sorted()
                                                val names = if (sorted[0] == vm.currentUserId) {
                                                    listOf(profile?.displayName ?: "Me", target.displayName)
                                                } else {
                                                    listOf(target.displayName, profile?.displayName ?: "Me")
                                                }
                                                activeChat = ChatThread(id = cid, participants = sorted, participantNames = names)
                                            }
                                        },
                                        onOpenChatThread = { thread ->
                                            vm.openChat(thread.id)
                                            activeChat = thread
                                        },
                                        onReportUser = { id, reason, details -> vm.submitReport("USER", id, reason, details) },
                                    )

                                    3 -> ProfileHubScreen(
                                        profile = profile,
                                        isOwner = vm.isOwner,
                                        friendsCount = friendsCount,
                                        coinHistoryState = coinHistoryState,
                                        snapshot = meHubSnapshot,
                                        onOpenProfileDetail = { showProfileDetail = true },
                                        onOpenWallet = { showWallet = true },
                                        onOpenSettings = { showSettings = true },
                                        onOpenDashboard = { openDashboardRole = it },
                                        onOpenRoleHierarchy = { showRoleHierarchy = true },
                                        onCycleSeason = {
                                            meHubSnapshot = meHubPrefs.cycleSeasonalTheme(vm.currentUserId)
                                        },
                                        onUpdateIdentity = { name, bio, frame, gender, region ->
                                            meHubSnapshot = meHubPrefs.updateIdentity(vm.currentUserId, gender, region)
                                            vm.updateProfile(
                                                name = name,
                                                bio = bio,
                                                frame = frame,
                                                hideOnline = profile?.privacyHideOnline ?: false,
                                                allowDm = profile?.privacyAllowDm ?: true,
                                            )
                                        },
                                        onUpdateChatPrice = { coins ->
                                            meHubSnapshot = meHubPrefs.setChatPrice(vm.currentUserId, coins)
                                            vm.postToast("Chat price set to $coins Coins/min")
                                        },
                                        onAddWallOfFameSlot = { item ->
                                            meHubSnapshot = meHubPrefs.addWallOfFameSlot(vm.currentUserId, item)
                                            vm.postToast("Added '${item.title}' to Wall of Fame")
                                        },
                                        onRemoveWallOfFameSlot = { id ->
                                            meHubSnapshot = meHubPrefs.removeWallOfFameSlot(vm.currentUserId, id)
                                        },
                                        onAddAlbumUri = { uri ->
                                            meHubSnapshot = meHubPrefs.addAlbumUri(vm.currentUserId, uri)
                                            vm.postToast("Photo added to Album")
                                        },
                                        onRemoveAlbumUri = { uri ->
                                            meHubSnapshot = meHubPrefs.removeAlbumUri(vm.currentUserId, uri)
                                        },
                                        onNotify = vm::postToast,
                                    )
                                }
                                }
                                // Seamless Play In-App Update banner (shown only when downloading/ready)
                                when (val st = updateState) {
                                    is InAppUpdateState.Downloading -> {
                                        Surface(
                                            color = GlassSurfaceHigh,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                                .fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = "Downloading VoxParty update (${(st.progress * 100).toInt()}%)...",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = SnowText,
                                                )
                                                LinearProgressIndicator(
                                                    progress = { st.progress },
                                                    color = NeonCyan,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                    InAppUpdateState.Downloaded -> {
                                        Surface(
                                            color = GlassSurfaceHigh,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, LiveEmerald.copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                                .fillMaxWidth()
                                                .testTag("update_ready_banner"),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            ) {
                                                Text(
                                                    text = "VoxParty update ready",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = LiveEmerald,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Button(
                                                    onClick = { updateController.completeDownloadedUpdate() },
                                                    modifier = Modifier.testTag("update_restart_button"),
                                                ) {
                                                    Text("Restart", color = SnowText)
                                                }
                                            }
                                        }
                                    }
                                    is InAppUpdateState.Available -> {
                                        Surface(
                                            color = GlassSurfaceHigh,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                                .fillMaxWidth(),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            ) {
                                                Text(
                                                    text = "Update available",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = ChampagneGold,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Button(onClick = { updateController.startAvailableUpdate(updateLauncher) }) {
                                                    Text("Update", color = SnowText)
                                                }
                                            }
                                        }
                                    }
                                    else -> Unit
                                }
                                val railMiniRoom = activeRoom
                                if (useRail && railMiniRoom != null && isRoomMinimized) {
                                    MinimizedRoomBar(
                                        room = railMiniRoom,
                                        micOn = roomMicOn,
                                        onToggleMic = toggleMiniRoomMic,
                                        onExpand = { isRoomMinimized = false },
                                        onExit = exitCurrentRoom,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .navigationBarsPadding(),
                                    )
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
