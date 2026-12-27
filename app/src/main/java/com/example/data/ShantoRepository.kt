package com.example.data

import android.content.Context
import com.example.R
import com.example.core.DAILY_LOGIN_COINS
import com.example.core.OWNER_EMAIL
import com.example.core.OperationType
import com.example.core.WELCOME_COINS
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

class ShantoRepository(
    val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun currentUtcDay(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        return fmt.format(Date())
    }

    private fun generateUniquePartyId(uid: String): String {
        val digits = (abs(uid.hashCode()) % 900000) + 100000
        return "SP-$digits"
    }

    private fun <T> Flow<T>.logFirestoreErrors(op: OperationType, path: String, expectedUid: String): Flow<T> =
        this.catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == expectedUid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // ---- PROFILE BOOTSTRAP & OBSERVATION ----
    suspend fun ensureUserProfile(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser ?: error("Not authenticated")
            val uid = user.uid
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val existing = userRef.get().await()
            val isOwnerEmail = user.email.equals(OWNER_EMAIL, ignoreCase = true) && user.isEmailVerified
            if (!existing.exists()) {
                val role = if (isOwnerEmail) UserRole.SUPER_ADMIN.name else UserRole.USER.name
                val name = user.displayName?.trim().orEmpty().ifBlank { "Party Star" }.take(60)
                val photo = user.photoUrl?.toString().orEmpty().take(500)
                val payload = mapOf(
                    "userId" to uid,
                    "uniqueUserId" to generateUniquePartyId(uid),
                    "displayName" to name,
                    "bio" to "VoxParty member • Free Coins & Music",
                    "photoUrl" to photo,
                    "role" to role,
                    "coins" to WELCOME_COINS,
                    "vipLevel" to 1L,
                    "vipFrame" to "GOLD_PULSE",
                    "agencyId" to "",
                    "blocked" to false,
                    "privacyHideOnline" to false,
                    "privacyAllowDm" to true,
                    "lastDailyClaimDay" to "",
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.set(payload).await()
                db.collection("coin_transactions").document().set(
                    mapOf(
                        "userId" to uid,
                        "delta" to WELCOME_COINS,
                        "txType" to "WELCOME_BONUS",
                        "note" to "New User Welcome Bonus",
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            // Isolated PII doc (email readable only by owner & Admin)
            val email = user.email?.take(200).orEmpty()
            if (email.contains("@")) {
                val privRef = db.collection("users_private").document(uid)
                val privSnap = privRef.get().await()
                if (!privSnap.exists()) {
                    privRef.set(
                        mapOf(
                            "userId" to uid,
                            "email" to email,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            // If verified Owner, ensure /admins/{uid} exists
            if (isOwnerEmail) {
                val adminRef = db.collection("admins").document(uid)
                val adminSnap = adminRef.get().await()
                if (!adminSnap.exists()) {
                    adminRef.set(
                        mapOf(
                            "userId" to uid,
                            "role" to UserRole.SUPER_ADMIN.name,
                            "displayName" to (user.displayName ?: "VoxParty Admin"),
                            "appointedBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.GET, "users/$uid", uid)

    fun observePublicUsers(uid: String): Flow<List<UserProfile>> =
        db.collection("users")
            .whereEqualTo("blocked", false)
            .snapshots()
            .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "users", uid)

    fun observeMyCoinTransactions(uid: String): Flow<List<CoinTransaction>> =
        db.collection("coin_transactions")
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(CoinTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "coin_transactions", uid)

    suspend fun updateProfile(
        displayName: String,
        bio: String,
        vipFrame: String,
        privacyHideOnline: Boolean,
        privacyAllowDm: Boolean,
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60)
            require(cleanName.isNotBlank()) { "Display name cannot be empty" }
            path = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "bio" to bio.trim().take(240),
                    "vipFrame" to vipFrame.take(40),
                    "privacyHideOnline" to privacyHideOnline,
                    "privacyAllowDm" to privacyAllowDm,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyLoginBonus(currentProfile: UserProfile): Result<Long> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val today = currentUtcDay()
            if (currentProfile.lastDailyClaimDay == today) {
                return Result.failure(IllegalStateException("Already claimed today"))
            }
            val newBalance = currentProfile.coins + DAILY_LOGIN_COINS
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "coins" to newBalance,
                    "lastDailyClaimDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("coin_transactions").document(),
                mapOf(
                    "userId" to uid,
                    "delta" to DAILY_LOGIN_COINS,
                    "txType" to "DAILY_BONUS",
                    "note" to "Daily Login Bonus ($today)",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMiniGameResult(
        currentProfile: UserProfile,
        gameName: String,
        entryCoins: Long,
        winCoins: Long,
    ): Result<Long> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val clampedEntry = entryCoins.coerceIn(0L, 1000L)
            val clampedWin = winCoins.coerceIn(0L, clampedEntry + 1000L)
            val netDelta = (clampedWin - clampedEntry).coerceIn(-1000L, 900L)
            if (currentProfile.coins < clampedEntry) {
                return Result.failure(IllegalStateException("Insufficient free coins"))
            }
            val newCoins = (currentProfile.coins + netDelta).coerceAtLeast(0L)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "coins" to newCoins,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("coin_transactions").document(),
                mapOf(
                    "userId" to uid,
                    "delta" to netDelta,
                    "txType" to "MINI_GAME",
                    "note" to "$gameName (Entry $clampedEntry, Won $clampedWin)".take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(newCoins)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- PARTY ROOMS ----
    fun observeLiveRooms(uid: String): Flow<List<PartyRoom>> =
        db.collection("rooms")
            .whereEqualTo("status", "LIVE")
            .snapshots()
            .map { snap ->
                snap.toObjects(PartyRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.activeListeners }
            }
            .logFirestoreErrors(OperationType.LIST, "rooms", uid)

    fun observeRoomMessages(roomId: String, uid: String): Flow<List<RoomMessage>> =
        db.collection("rooms").document(roomId).collection("messages")
            .snapshots()
            .map { snap ->
                snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "rooms/$roomId/messages", uid)

    fun observeRoomSeats(roomId: String, uid: String): Flow<List<RoomSeat>> =
        db.collection("rooms").document(roomId).collection("seats")
            .snapshots()
            .map { snap ->
                snap.toObjects(RoomSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.seatIndex }
            }
            .logFirestoreErrors(OperationType.LIST, "rooms/$roomId/seats", uid)

    suspend fun createRoom(
        profile: UserProfile,
        title: String,
        category: RoomCategory,
        vipOnly: Boolean,
        youtubeInput: String,
    ): Result<String> {
        var path = "rooms"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.length >= 2) { "Room title must be at least 2 characters" }
            val videoId = ShantoDefaults.extractSafeYoutubeId(youtubeInput)
            val docRef = db.collection("rooms").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "category" to category.name,
                "hostId" to uid,
                "hostName" to profile.displayName.ifBlank { "Host" }.take(60),
                "vipOnly" to vipOnly,
                "activeListeners" to 1L,
                "status" to "LIVE",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (videoId.isNotBlank()) {
                payload["youtubeVideoId"] = videoId
            }
            docRef.set(payload).await()
            docRef.collection("seats").document("seat_0").set(
                mapOf(
                    "seatIndex" to 0L,
                    "userId" to uid,
                    "displayName" to profile.displayName.ifBlank { "Host" }.take(60),
                    "vipLevel" to profile.vipLevel.coerceIn(1L, 10L),
                    "muted" to false,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(roomId: String, profile: UserProfile, text: String): Result<Unit> {
        val path = "rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(400)
            require(clean.isNotBlank()) { "Message cannot be empty" }
            db.collection("rooms").document(roomId).collection("messages").document().set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to profile.displayName.ifBlank { "Guest" }.take(60),
                    "senderVip" to profile.vipLevel.coerceIn(1L, 10L),
                    "text" to clean,
                    "kind" to "CHAT",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendVirtualGiftInRoom(
        roomId: String,
        hostId: String,
        profile: UserProfile,
        gift: VirtualGift,
    ): Result<Long> {
        val path = "rooms/$roomId/messages"
        return try {
            val uid = requireUserId()
            if (gift.coinCost !in 1L..10_000L) {
                return Result.failure(IllegalArgumentException("Gift cost must be between 1 and 10,000 coins"))
            }
            if (profile.coins < gift.coinCost) {
                return Result.failure(IllegalStateException("Not enough free coins"))
            }
            if (profile.vipLevel < gift.vipRequired) {
                return Result.failure(IllegalStateException("Requires VIP Level ${gift.vipRequired}"))
            }
            val safeGiftName = gift.nameEn.trim().ifBlank { "Gift" }.take(60)
            val newBalance = (profile.coins - gift.coinCost).coerceAtLeast(0L)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "coins" to newBalance,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("rooms").document(roomId).collection("messages").document(),
                mapOf(
                    "senderId" to uid,
                    "senderName" to profile.displayName.ifBlank { "Guest" }.take(60),
                    "senderVip" to profile.vipLevel.coerceIn(1L, 10L),
                    "text" to "Sent ${gift.emoji} $safeGiftName".take(400),
                    "kind" to "GIFT",
                    "giftId" to gift.id.take(64),
                    "giftName" to safeGiftName,
                    "giftCost" to gift.coinCost,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("coin_transactions").document(),
                mapOf(
                    "userId" to uid,
                    "targetUserId" to hostId.take(128),
                    "delta" to -gift.coinCost,
                    "txType" to "GIFT_SENT",
                    "note" to "Sent $safeGiftName in party room".take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSeat(roomId: String, seatIndex: Int, profile: UserProfile, leave: Boolean, muted: Boolean = false): Result<Unit> {
        val seatDocId = "seat_$seatIndex"
        val path = "rooms/$roomId/seats/$seatDocId"
        return try {
            val uid = requireUserId()
            require(seatIndex in 0..7) { "Invalid seat index" }
            val ref = db.collection("rooms").document(roomId).collection("seats").document(seatDocId)
            if (leave) {
                ref.set(
                    mapOf(
                        "seatIndex" to seatIndex.toLong(),
                        "userId" to "",
                        "displayName" to "",
                        "vipLevel" to 0L,
                        "muted" to false,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "seatIndex" to seatIndex.toLong(),
                        "userId" to uid,
                        "displayName" to profile.displayName.ifBlank { "Member" }.take(60),
                        "vipLevel" to profile.vipLevel.coerceIn(1L, 10L),
                        "muted" to muted,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomYoutube(roomId: String, rawInput: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            val vid = ShantoDefaults.extractSafeYoutubeId(rawInput)
            require(vid.isNotBlank()) { "Enter a valid YouTube link or video ID" }
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "youtubeVideoId" to vid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun endRoom(roomId: String): Result<Unit> {
        val path = "rooms/$roomId"
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).update(
                mapOf(
                    "status" to "ENDED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- MUSIC TRACKS & GIFTS ----
    fun observeMusicTracks(uid: String): Flow<List<MusicTrack>> =
        db.collection("music_tracks")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap -> snap.toObjects(MusicTrack::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "music_tracks", uid)

    suspend fun addMusicTrack(title: String, artist: String, rawYoutubeInput: String, category: MusicCategory): Result<Unit> {
        val path = "music_tracks"
        return try {
            val uid = requireUserId()
            val vid = ShantoDefaults.extractSafeYoutubeId(rawYoutubeInput)
            require(vid.isNotBlank()) { "Invalid YouTube URL or Video ID" }
            require(title.trim().isNotBlank()) { "Title required" }
            db.collection("music_tracks").document().set(
                mapOf(
                    "title" to title.trim().take(100),
                    "artist" to artist.trim().ifBlank { "Official Artist" }.take(80),
                    "youtubeVideoId" to vid,
                    "category" to category.name,
                    "addedBy" to uid,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeGifts(uid: String): Flow<List<VirtualGift>> =
        db.collection("gifts")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(VirtualGift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.coinCost }
            }
            .logFirestoreErrors(OperationType.LIST, "gifts", uid)

    // ---- FRIENDS, BLOCK & PRIVATE CHAT ----
    fun observeMyFriends(uid: String): Flow<List<FriendEdge>> =
        db.collection("friends")
            .whereEqualTo("ownerId", uid)
            .snapshots()
            .map { snap -> snap.toObjects(FriendEdge::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logFirestoreErrors(OperationType.LIST, "friends", uid)

    suspend fun setFriendEdge(target: UserProfile, status: String): Result<Unit> {
        var path = "friends"
        return try {
            val uid = requireUserId()
            require(target.userId != uid) { "Cannot add yourself" }
            val edgeId = "${uid}_${target.userId}".take(128)
            path = "friends/$edgeId"
            val ref = db.collection("friends").document(edgeId)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "status" to status,
                        "friendName" to target.displayName.trim().ifBlank { "Member" }.take(60),
                        "friendVip" to target.vipLevel.coerceIn(1L, 10L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "ownerId" to uid,
                        "friendId" to target.userId,
                        "friendName" to target.displayName.trim().ifBlank { "Member" }.take(60),
                        "friendUniqueId" to target.uniqueUserId.trim().ifBlank { "SP-000000" }.take(24),
                        "friendVip" to target.vipLevel.coerceIn(1L, 10L),
                        "status" to status,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendEdge(friendId: String): Result<Unit> {
        var path = "friends"
        return try {
            val uid = requireUserId()
            val edgeId = "${uid}_$friendId".take(128)
            path = "friends/$edgeId"
            db.collection("friends").document(edgeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeMyChats(uid: String): Flow<List<ChatThread>> =
        db.collection("chats")
            .whereArrayContains("participants", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(ChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(OperationType.LIST, "chats", uid)

    fun observeChatMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = flow {
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participants", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(OperationType.LIST, "chats/$chatId/messages", uid)
        )
    }

    suspend fun openOrCreateChat(me: UserProfile, target: UserProfile): Result<String> {
        var path = "chats"
        return try {
            val uid = requireUserId()
            val sorted = listOf(uid, target.userId).sorted()
            val chatId = "${sorted[0]}_${sorted[1]}".take(128)
            path = "chats/$chatId"
            val ref = db.collection("chats").document(chatId)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val names = if (sorted[0] == uid) {
                    listOf(me.displayName.ifBlank { "Me" }.take(60), target.displayName.ifBlank { "Friend" }.take(60))
                } else {
                    listOf(target.displayName.ifBlank { "Friend" }.take(60), me.displayName.ifBlank { "Me" }.take(60))
                }
                ref.set(
                    mapOf(
                        "participants" to sorted,
                        "participantNames" to names,
                        "lastMessage" to "Started a private chat",
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendPrivateMessage(chatId: String, participants: List<String>, text: String): Result<Unit> {
        val path = "chats/$chatId/messages"
        return try {
            val uid = requireUserId()
            val clean = text.trim().take(400)
            require(clean.isNotBlank()) { "Message cannot be empty" }
            require(participants.size == 2 && participants.contains(uid)) { "Invalid chat participants" }
            val batch = db.batch()
            batch.set(
                db.collection("chats").document(chatId).collection("messages").document(),
                mapOf(
                    "senderId" to uid,
                    "participants" to participants,
                    "text" to clean,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("chats").document(chatId),
                mapOf(
                    "lastMessage" to clean,
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitReport(targetType: String, targetId: String, reason: String, details: String): Result<Unit> {
        val path = "reports"
        return try {
            val uid = requireUserId()
            require(targetId.isNotBlank()) { "Target ID required" }
            require(reason.trim().length >= 2) { "Reason required" }
            val payload = mutableMapOf<String, Any>(
                "reporterId" to uid,
                "targetType" to targetType,
                "targetId" to targetId.take(128),
                "reason" to reason.trim().take(80),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (details.trim().isNotBlank()) {
                payload["details"] = details.trim().take(400)
            }
            db.collection("reports").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
