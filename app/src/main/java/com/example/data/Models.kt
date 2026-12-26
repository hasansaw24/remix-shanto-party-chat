package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole(val titleEn: String, val titleBn: String, val badgeEmoji: String) {
    USER("Member", "সদস্য", "🎉"),
    HOST("Party Host", "পার্টি হোস্ট", "🎤"),
    AGENCY_MANAGER("Agency Manager", "এজেন্সি ম্যানেজার", "🏢"),
    VD_MANAGER("VD Manager", "ভিডি ম্যানেজার", "🎬"),
    BD_MANAGER("BD Manager", "বিডি ম্যানেজার", "🇧🇩"),
    ADMIN("Admin", "অ্যাডমিন", "🛡️"),
    SUPER_ADMIN("Super Admin", "সুপার অ্যাডমিন", "👑");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: USER
    }
}

enum class RoomCategory(val titleEn: String, val titleBn: String) {
    VOICE("Voice", "ভয়েস"),
    VIDEO("Video Live", "ভিডিও লাইভ"),
    DJ("DJ Music", "ডিজে মিউজিক"),
    KARAOKE("Karaoke", "কারাওকে"),
    VIP("VIP Room", "ভিআইপি রুম");

    companion object {
        fun fromRaw(raw: String?): RoomCategory =
            entries.firstOrNull { it.name == raw } ?: VOICE
    }
}

enum class MusicCategory(val titleEn: String, val titleBn: String) {
    DJ("DJ", "ডিজে"),
    KARAOKE("Karaoke", "কারাওকে"),
    BANGLA("Bangla", "বাংলা"),
    PARTY("Party", "পার্টি");

    companion object {
        fun fromRaw(raw: String?): MusicCategory =
            entries.firstOrNull { it.name == raw } ?: PARTY
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val uniqueUserId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val role: String = UserRole.USER.name,
    val coins: Long = 10000L,
    val vipLevel: Long = 1L,
    val vipFrame: String = "GOLD_PULSE",
    val agencyId: String = "",
    val blocked: Boolean = false,
    val privacyHideOnline: Boolean = false,
    val privacyAllowDm: Boolean = true,
    val lastDailyClaimDay: String = "",
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class AdminRoleRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = UserRole.ADMIN.name,
    val displayName: String = "",
    val appointedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PartyRoom(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = RoomCategory.VOICE.name,
    val hostId: String = "",
    val hostName: String = "",
    val vipOnly: Boolean = false,
    val youtubeVideoId: String = "",
    val activeListeners: Long = 1L,
    val status: String = "LIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedCategory: RoomCategory get() = RoomCategory.fromRaw(category)
}

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderVip: Long = 1L,
    val text: String = "",
    val kind: String = "CHAT",
    val giftId: String = "",
    val giftName: String = "",
    val giftCost: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val seatIndex: Long = 0L,
    val userId: String = "",
    val displayName: String = "",
    val vipLevel: Long = 0L,
    val muted: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VirtualGift(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameBn: String = "",
    val emoji: String = "🎁",
    val coinCost: Long = 100L,
    val category: String = "CLASSIC",
    val vipRequired: Long = 1L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoinTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetUserId: String = "",
    val delta: Long = 0L,
    val txType: String = "REWARD_CLAIM",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RoleApplication(
    @DocumentId val id: String = "",
    val applicantId: String = "",
    val applicantName: String = "",
    val applicantUniqueId: String = "",
    val requestedRole: String = UserRole.AGENCY_MANAGER.name,
    val agencyName: String = "",
    val region: String = "Dhaka, Bangladesh",
    val experience: String = "",
    val motivation: String = "",
    val contactHandle: String = "",
    val status: String = "PENDING",
    val reviewedBy: String = "",
    val reviewNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRequestedRole: UserRole get() = UserRole.fromRaw(requestedRole)
}

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val agencyCode: String = "",
    val name: String = "",
    val region: String = "Bangladesh",
    val managerId: String = "",
    val managerName: String = "",
    val hostCount: Long = 0L,
    val totalCoins: Long = 0L,
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AgencyHost(
    @DocumentId val id: String = "",
    val userId: String = "",
    val uniqueUserId: String = "",
    val displayName: String = "",
    val roomType: String = "VOICE",
    val agencyId: String = "",
    val managerId: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FriendEdge(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val friendId: String = "",
    val friendName: String = "",
    val friendUniqueId: String = "",
    val friendVip: Long = 1L,
    val status: String = "FRIEND",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val participants: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val participants: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "USER",
    val targetId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val resolvedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MusicTrack(
    @DocumentId val id: String = "",
    val title: String = "",
    val artist: String = "",
    val youtubeVideoId: String = "",
    val category: String = MusicCategory.PARTY.name,
    val addedBy: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class VipConfig(
    @DocumentId val id: String = "",
    val level: Long = 1L,
    val titleEn: String = "",
    val titleBn: String = "",
    val badgeEmoji: String = "👑",
    val minCoins: Long = 0L,
    val perks: String = "",
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GameConfig(
    @DocumentId val id: String = "",
    val nameEn: String = "",
    val nameBn: String = "",
    val entryCoins: Long = 100L,
    val maxWinCoins: Long = 1000L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
