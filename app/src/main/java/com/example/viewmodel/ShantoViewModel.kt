package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppLanguage
import com.example.core.OWNER_EMAIL
import com.example.core.UiState
import com.example.core.extractFriendlyFirestoreError
import com.example.data.AdminLog
import com.example.data.Agency
import com.example.data.AgencyHost
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CoinTransaction
import com.example.data.FriendEdge
import com.example.data.GameConfig
import com.example.data.MusicCategory
import com.example.data.MusicTrack
import com.example.data.PartyRoom
import com.example.data.RoleApplication
import com.example.data.RoomCategory
import com.example.data.RoomMessage
import com.example.data.RoomSeat
import com.example.data.ShantoDefaults
import com.example.data.ShantoManagementRepository
import com.example.data.ShantoRepository
import com.example.data.UserProfile
import com.example.data.UserReport
import com.example.data.UserRole
import com.example.data.VipConfig
import com.example.data.VirtualGift
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ShantoViewModel(
    val repo: ShantoRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val emailVerified: Boolean,
) : ViewModel() {

    val mgmtRepo = ShantoManagementRepository(repo)

    val isOwner: Boolean = currentUserEmail.equals(OWNER_EMAIL, ignoreCase = true) && emailVerified

    private val _language = MutableStateFlow(AppLanguage.BILINGUAL)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _selectedAgencyId = MutableStateFlow<String?>(null)

    private fun <T> Flow<T>.asSafeUiState(fallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error(extractFriendlyFirestoreError(error, fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repo.observeMyProfile(currentUserId).asSafeUiState("Failed to load profile")

    val currentProfile: UserProfile?
        get() = (profileState.value as? UiState.Success)?.data

    val roomsState: StateFlow<UiState<List<PartyRoom>>> =
        repo.observeLiveRooms(currentUserId).asSafeUiState("Failed to load rooms")

    val publicUsersState: StateFlow<UiState<List<UserProfile>>> =
        repo.observePublicUsers(currentUserId).asSafeUiState("Failed to load members")

    val giftsState: StateFlow<UiState<List<VirtualGift>>> =
        repo.observeGifts(currentUserId)
            .map { if (it.isEmpty()) ShantoDefaults.defaultGifts else it }
            .asSafeUiState("Failed to load gifts")

    val musicTracksState: StateFlow<UiState<List<MusicTrack>>> =
        repo.observeMusicTracks(currentUserId)
            .map { ShantoDefaults.defaultTracks + it }
            .asSafeUiState("Failed to load music tracks")

    val coinHistoryState: StateFlow<UiState<List<CoinTransaction>>> =
        repo.observeMyCoinTransactions(currentUserId).asSafeUiState("Failed to load coin history")

    val friendsState: StateFlow<UiState<List<FriendEdge>>> =
        repo.observeMyFriends(currentUserId).asSafeUiState("Failed to load friends")

    val chatsState: StateFlow<UiState<List<ChatThread>>> =
        repo.observeMyChats(currentUserId).asSafeUiState("Failed to load chats")

    val myApplicationsState: StateFlow<UiState<List<RoleApplication>>> =
        mgmtRepo.observeMyApplications(currentUserId).asSafeUiState("Failed to load applications")

    val agenciesState: StateFlow<UiState<List<Agency>>> =
        mgmtRepo.observeAgencies().asSafeUiState("Failed to load agencies")

    val vipConfigsState: StateFlow<UiState<List<VipConfig>>> =
        mgmtRepo.observeVipConfigs()
            .map { if (it.isEmpty()) ShantoDefaults.defaultVipTiers else it }
            .asSafeUiState("Failed to load VIP tiers")

    val gameConfigsState: StateFlow<UiState<List<GameConfig>>> =
        mgmtRepo.observeGameConfigs()
            .map { if (it.isEmpty()) ShantoDefaults.defaultGames else it }
            .asSafeUiState("Failed to load mini games")

    // Management streams (only actively return data when user has required role in rules)
    val pendingApplicationsState: StateFlow<UiState<List<RoleApplication>>> =
        profileState.flatMapLatest { state ->
            val role = (state as? UiState.Success)?.data?.parsedRole
            val canReview = isOwner || role in listOf(
                UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.BD_MANAGER, UserRole.VD_MANAGER
            )
            if (canReview) mgmtRepo.observePendingApplications() else flowOf(emptyList())
        }.asSafeUiState("Applications unavailable")

    val reportsState: StateFlow<UiState<List<UserReport>>> =
        profileState.flatMapLatest { state ->
            val role = (state as? UiState.Success)?.data?.parsedRole
            val canView = isOwner || role in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN)
            if (canView) mgmtRepo.observeReports() else flowOf(emptyList())
        }.asSafeUiState("Reports unavailable")

    val adminLogsState: StateFlow<UiState<List<AdminLog>>> =
        profileState.flatMapLatest { state ->
            val role = (state as? UiState.Success)?.data?.parsedRole
            val canView = isOwner || role in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN)
            if (canView) mgmtRepo.observeAdminLogs() else flowOf(emptyList())
        }.asSafeUiState("Audit logs unavailable")

    val activeRoomMessages: StateFlow<UiState<List<RoomMessage>>> =
        _activeRoomId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repo.observeRoomMessages(id, currentUserId)
        }.asSafeUiState("Room chat error")

    val activeRoomSeats: StateFlow<UiState<List<RoomSeat>>> =
        _activeRoomId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repo.observeRoomSeats(id, currentUserId)
        }.asSafeUiState("Room seats error")

    val activeChatMessages: StateFlow<UiState<List<ChatMessage>>> =
        _activeChatId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repo.observeChatMessages(id, currentUserId)
        }.asSafeUiState("Private chat error")

    val agencyHostsState: StateFlow<UiState<List<AgencyHost>>> =
        _selectedAgencyId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else mgmtRepo.observeAgencyHosts(id, currentUserId)
        }.asSafeUiState("Agency hosts error")

    init {
        viewModelScope.launch {
            repo.ensureUserProfile().onFailure { err ->
                _toastMessage.value = extractFriendlyFirestoreError(err, "Could not initialize profile")
            }
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _language.value = lang
    }

    fun cycleLanguage() {
        _language.value = when (_language.value) {
            AppLanguage.BILINGUAL -> AppLanguage.BENGALI
            AppLanguage.BENGALI -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.BILINGUAL
        }
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun postToast(msg: String) {
        _toastMessage.value = msg
    }

    fun openRoom(roomId: String?) {
        _activeRoomId.value = roomId
    }

    fun openChat(chatId: String?) {
        _activeChatId.value = chatId
    }

    fun selectAgency(agencyId: String?) {
        _selectedAgencyId.value = agencyId
    }

    private fun launchResult(successMsg: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            block()
                .onSuccess { _toastMessage.value = successMsg }
                .onFailure { _toastMessage.value = extractFriendlyFirestoreError(it, "Action failed") }
        }
    }

    fun claimDailyBonus() {
        val profile = currentProfile ?: return
        launchResult("+1,000 Free Coins Claimed! 🎉") {
            repo.claimDailyLoginBonus(profile)
        }
    }

    fun updateProfile(name: String, bio: String, frame: String, hideOnline: Boolean, allowDm: Boolean) {
        launchResult("Profile updated / প্রোফাইল আপডেট হয়েছে") {
            repo.updateProfile(name, bio, frame, hideOnline, allowDm)
        }
    }

    fun createRoom(title: String, category: RoomCategory, vipOnly: Boolean, youtubeInput: String, onCreated: (String) -> Unit) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            repo.createRoom(profile, title, category, vipOnly, youtubeInput)
                .onSuccess { id ->
                    _toastMessage.value = "Room is LIVE! • রুম চালু হয়েছে"
                    onCreated(id)
                }
                .onFailure {
                    _toastMessage.value = extractFriendlyFirestoreError(it, "Could not create room")
                }
        }
    }

    fun sendRoomMessage(roomId: String, text: String) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            repo.sendRoomMessage(roomId, profile, text).onFailure {
                _toastMessage.value = extractFriendlyFirestoreError(it, "Failed to send message")
            }
        }
    }

    fun sendGiftInRoom(roomId: String, hostId: String, gift: VirtualGift) {
        val profile = currentProfile ?: return
        launchResult("Sent ${gift.emoji} ${gift.nameEn}! (-${gift.coinCost} coins)") {
            repo.sendVirtualGiftInRoom(roomId, hostId, profile, gift)
        }
    }

    fun toggleRoomSeat(roomId: String, seatIndex: Int, leave: Boolean, muted: Boolean = false) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            repo.toggleSeat(roomId, seatIndex, profile, leave, muted).onFailure {
                _toastMessage.value = extractFriendlyFirestoreError(it, "Seat update failed")
            }
        }
    }

    fun updateRoomYoutube(roomId: String, input: String) {
        launchResult("YouTube track updated") { repo.updateRoomYoutube(roomId, input) }
    }

    fun endRoom(roomId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.endRoom(roomId)
                .onSuccess {
                    _toastMessage.value = "Room ended"
                    onDone()
                }
                .onFailure { _toastMessage.value = extractFriendlyFirestoreError(it, "Failed to end room") }
        }
    }

    fun addMusicTrack(title: String, artist: String, youtubeInput: String, category: MusicCategory) {
        launchResult("Track added to catalog") {
            repo.addMusicTrack(title, artist, youtubeInput, category)
        }
    }

    fun playMiniGame(gameName: String, entryCoins: Long, winCoins: Long, onResult: (Long) -> Unit) {
        val profile = currentProfile ?: return
        viewModelScope.launch {
            repo.recordMiniGameResult(profile, gameName, entryCoins, winCoins)
                .onSuccess { newBal -> onResult(newBal) }
                .onFailure { _toastMessage.value = extractFriendlyFirestoreError(it, "Game error") }
        }
    }

    fun setFriendStatus(target: UserProfile, status: String) {
        launchResult(if (status == "BLOCKED") "User blocked" else "Friend added / বন্ধু যুক্ত হয়েছে") {
            repo.setFriendEdge(target, status)
        }
    }

    fun removeFriend(friendId: String) {
        launchResult("Removed from list") { repo.removeFriendEdge(friendId) }
    }

    fun openPrivateChatWith(target: UserProfile, onReady: (String) -> Unit) {
        val me = currentProfile ?: return
        viewModelScope.launch {
            repo.openOrCreateChat(me, target)
                .onSuccess { chatId ->
                    _activeChatId.value = chatId
                    onReady(chatId)
                }
                .onFailure { _toastMessage.value = extractFriendlyFirestoreError(it, "Could not open chat") }
        }
    }

    fun sendPrivateMessage(chatId: String, participants: List<String>, text: String) {
        viewModelScope.launch {
            repo.sendPrivateMessage(chatId, participants, text).onFailure {
                _toastMessage.value = extractFriendlyFirestoreError(it, "Failed to send message")
            }
        }
    }

    fun submitReport(targetType: String, targetId: String, reason: String, details: String) {
        launchResult("Report submitted / রিপোর্ট জমা হয়েছে") {
            repo.submitReport(targetType, targetId, reason, details)
        }
    }

    fun submitRoleApplication(
        role: UserRole,
        agencyName: String,
        region: String,
        experience: String,
        motivation: String,
        contact: String,
    ) {
        val profile = currentProfile ?: return
        launchResult("${role.titleEn} application submitted!") {
            mgmtRepo.submitRoleApplication(profile, role, agencyName, region, experience, motivation, contact)
        }
    }

    fun reviewApplication(app: RoleApplication, approve: Boolean, note: String) {
        val actor = currentProfile ?: return
        launchResult(if (approve) "Application approved" else "Application rejected") {
            mgmtRepo.reviewApplication(actor, app, approve, note)
        }
    }

    fun appointRole(target: UserProfile, role: UserRole) {
        val actor = currentProfile ?: return
        launchResult("${target.displayName} is now ${role.titleEn}") {
            mgmtRepo.appointRoleDirectly(actor, target, role)
        }
    }

    fun superAdminAdjustUser(target: UserProfile, coins: Long, vipLevel: Long, blocked: Boolean) {
        val actor = currentProfile ?: return
        launchResult("Updated ${target.displayName}") {
            mgmtRepo.superAdminAdjustUser(actor, target, coins, vipLevel, blocked)
        }
    }

    fun toggleBlockUser(target: UserProfile, blocked: Boolean) {
        val actor = currentProfile ?: return
        launchResult(if (blocked) "User blocked" else "User unblocked") {
            mgmtRepo.adminToggleUserBlock(actor, target, blocked)
        }
    }

    fun createGift(nameEn: String, nameBn: String, emoji: String, cost: Long, vipReq: Long) {
        val actor = currentProfile ?: return
        launchResult("Gift created") {
            mgmtRepo.createOrUpdateGift(actor, nameEn, nameBn, emoji, cost, vipReq)
        }
    }

    fun saveVipConfig(tier: VipConfig) {
        val actor = currentProfile ?: return
        launchResult("VIP Level ${tier.level} saved") { mgmtRepo.saveVipConfig(actor, tier) }
    }

    fun saveGameConfig(id: String, config: GameConfig) {
        val actor = currentProfile ?: return
        launchResult("${config.nameEn} config updated") { mgmtRepo.saveGameConfig(actor, id, config) }
    }

    fun registerAgency(name: String, region: String) {
        val actor = currentProfile ?: return
        launchResult("Agency registered / এজেন্সি নিবন্ধিত") { mgmtRepo.registerAgency(actor, name, region) }
    }

    fun registerHost(agency: Agency, hostUser: UserProfile, roomType: RoomCategory) {
        val actor = currentProfile ?: return
        launchResult("${hostUser.displayName} registered as host") {
            mgmtRepo.registerHostToAgency(actor, agency, hostUser, roomType)
        }
    }

    fun resolveReport(reportId: String, status: String) {
        val actor = currentProfile ?: return
        launchResult("Report marked $status") { mgmtRepo.resolveReport(actor, reportId, status) }
    }
}
