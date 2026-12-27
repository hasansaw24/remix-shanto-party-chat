package com.example.data

import android.content.Context
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.min

/**
 * VoxParty tiered monetization & payout rules.
 * Coins purchased/earned by viewers convert to Host Gems upon gifting.
 * Host Gems redeem to USD cash after tiered platform fee, KYC verification,
 * minimum withdrawal threshold ($10.00 / 10,000 Gems), and 72-hour anti-fraud hold.
 */
enum class EarningTier(
    val title: String,
    val badge: String,
    val multiplier: Double,
    val multiplierLabel: String,
    val coinToGemPercent: Int,
    val platformFeePercent: Int,
    val minVipLevel: Long,
    val minCoinsProgress: Long,
    val nextMilestoneCoins: Long,
    val perksSummary: String,
) {
    STARTER(
        title = "Starter",
        badge = "TIER 1",
        multiplier = 1.0,
        multiplierLabel = "1.0x",
        coinToGemPercent = 70,
        platformFeePercent = 20,
        minVipLevel = 1L,
        minCoinsProgress = 0L,
        nextMilestoneCoins = 15_000L,
        perksSummary = "10K Welcome Coins • Daily Bonus",
    ),
    HOST(
        title = "Host",
        badge = "TIER 2",
        multiplier = 1.5,
        multiplierLabel = "1.5x",
        coinToGemPercent = 75,
        platformFeePercent = 15,
        minVipLevel = 2L,
        minCoinsProgress = 15_000L,
        nextMilestoneCoins = 35_000L,
        perksSummary = "Gift→Gems • Lower 15% Fee",
    ),
    VIP_PRO(
        title = "VIP Pro",
        badge = "TIER 3",
        multiplier = 2.2,
        multiplierLabel = "2.2x",
        coinToGemPercent = 82,
        platformFeePercent = 10,
        minVipLevel = 3L,
        minCoinsProgress = 35_000L,
        nextMilestoneCoins = 60_000L,
        perksSummary = "Priority Payouts • Gift Pools",
    );

    companion object {
        fun resolve(profile: UserProfile?): EarningTier {
            val role = profile?.parsedRole ?: UserRole.USER
            val vip = profile?.vipLevel ?: 1L
            val coins = profile?.coins ?: 0L
            return when {
                vip >= 3L || coins >= 35_000L || role in listOf(
                    UserRole.SUPER_ADMIN,
                    UserRole.ADMIN,
                    UserRole.BD_MANAGER,
                    UserRole.VD_MANAGER,
                ) -> VIP_PRO
                vip >= 2L || coins >= 15_000L || role in listOf(
                    UserRole.HOST,
                    UserRole.AGENCY_MANAGER,
                ) -> HOST
                else -> STARTER
            }
        }

        fun nextTier(current: EarningTier): EarningTier? = when (current) {
            STARTER -> HOST
            HOST -> VIP_PRO
            VIP_PRO -> null
        }

        fun progressFraction(profile: UserProfile?): Float {
            val coins = profile?.coins ?: 10_000L
            val current = resolve(profile)
            val span = max(1L, current.nextMilestoneCoins - current.minCoinsProgress).toFloat()
            return min(1f, max(0.08f, (coins - current.minCoinsProgress).toFloat() / span))
        }
    }
}

enum class KycStatus(val label: String) {
    NOT_SUBMITTED("Not Verified"),
    PENDING_REVIEW("Pending Review"),
    VERIFIED("Verified"),
}

data class PayoutHoldItem(
    val id: String,
    val gemsAmount: Long,
    val netUsd: Double,
    val feePercent: Int,
    val method: String,
    val accountMasked: String,
    val createdAtMillis: Long,
    val holdEndsAtMillis: Long,
    val status: String, // "HOLD_72H"
)

data class WalletLocalSnapshot(
    val kycStatus: KycStatus = KycStatus.NOT_SUBMITTED,
    val kycFullName: String = "",
    val kycDocType: String = "National ID",
    val kycLast4: String = "",
    val voiceMinutesToday: Int = 0,
    val streakDays: Int = 1,
    val referralCount: Int = 0,
    val reservedGems: Long = 0L,
    val payoutHolds: List<PayoutHoldItem> = emptyList(),
)

object WalletEconomics {
    const val GEMS_PER_USD = 1_000.0
    const val MIN_WITHDRAW_GEMS = 10_000L
    const val MIN_WITHDRAW_USD = 10.0
    const val HOLD_WINDOW_HOURS = 72L
    const val HOLD_WINDOW_MILLIS = HOLD_WINDOW_HOURS * 60L * 60L * 1000L

    fun formatUsd(amount: Double): String =
        String.format(Locale.US, "$%,.2f", max(0.0, amount))

    fun formatCount(value: Long): String =
        NumberFormat.getNumberInstance(Locale.US).format(value)

    fun coinsToGems(coins: Long, tier: EarningTier): Long =
        ((max(0L, coins) * tier.coinToGemPercent) / 100L)

    fun grossUsdForGems(gems: Long): Double = max(0L, gems) / GEMS_PER_USD

    fun netUsdAfterFee(gems: Long, tier: EarningTier): Double {
        val gross = grossUsdForGems(gems)
        return gross * ((100 - tier.platformFeePercent) / 100.0)
    }

    /** Computes room multiplier badge from room category & VIP status. */
    fun roomMultiplier(room: PartyRoom): String = when {
        room.vipOnly || room.parsedCategory == RoomCategory.VIP -> "2.2x"
        room.parsedCategory == RoomCategory.VIDEO -> "1.8x"
        room.parsedCategory == RoomCategory.KARAOKE -> "1.5x"
        else -> "1.2x"
    }

    /** Computes active room gift pool indicator in coins from category & active listeners. */
    fun roomGiftPoolCoins(room: PartyRoom): Long {
        val base = when {
            room.vipOnly || room.parsedCategory == RoomCategory.VIP -> 25_000L
            room.parsedCategory == RoomCategory.VIDEO -> 12_000L
            room.parsedCategory == RoomCategory.KARAOKE -> 8_500L
            else -> 5_000L
        }
        return base + (room.activeListeners.coerceAtLeast(1L) * 450L)
    }

    fun deriveGiftedCoinsTotal(transactions: List<CoinTransaction>): Long =
        transactions
            .filter { it.txType == "GIFT_RECEIVED" || it.txType == "GIFT_SENT" }
            .sumOf { kotlin.math.abs(it.delta) }

    fun deriveGiftCount(transactions: List<CoinTransaction>): Int =
        transactions.count { it.txType == "GIFT_SENT" || it.txType == "GIFT_RECEIVED" }

    fun computeStreakDays(lastClaimDay: String?, storedStreak: Int): Int {
        if (lastClaimDay.isNullOrBlank()) return storedStreak.coerceIn(0, 7)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val today = sdf.format(Date())
        if (lastClaimDay == today) return storedStreak.coerceIn(1, 7)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterday = sdf.format(cal.time)
        return if (lastClaimDay == yesterday) storedStreak.coerceIn(1, 7) else 0
    }
}

/**
 * Lightweight device-local persistence for KYC submission preview, voice-host minutes,
 * streak count, and pending 72-hour payout hold items scoped per authenticated userId.
 */
class WalletLocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("voxparty_wallet_v1", Context.MODE_PRIVATE)

    private fun key(userId: String, name: String) = "${userId.ifBlank { "anon" }}_$name"

    private fun todayUtc(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())

    fun load(userId: String): WalletLocalSnapshot {
        val statusRaw = prefs.getString(key(userId, "kyc_status"), KycStatus.NOT_SUBMITTED.name)
        val kycStatus = KycStatus.entries.firstOrNull { it.name == statusRaw } ?: KycStatus.NOT_SUBMITTED
        val storedDate = prefs.getString(key(userId, "voice_date"), "")
        val voiceMins = if (storedDate == todayUtc()) prefs.getInt(key(userId, "voice_mins"), 0) else 0
        val streak = prefs.getInt(key(userId, "streak"), 1).coerceIn(1, 7)
        val reserved = prefs.getLong(key(userId, "reserved_gems"), 0L).coerceAtLeast(0L)
        val holdsRaw = prefs.getString(key(userId, "holds"), "").orEmpty()
        val holds = holdsRaw
            .split("\n")
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val p = line.split("|")
                if (p.size < 9) null
                else runCatching {
                    PayoutHoldItem(
                        id = p[0],
                        gemsAmount = p[1].toLong(),
                        netUsd = p[2].toDouble(),
                        feePercent = p[3].toInt(),
                        method = p[4],
                        accountMasked = p[5],
                        createdAtMillis = p[6].toLong(),
                        holdEndsAtMillis = p[7].toLong(),
                        status = p[8],
                    )
                }.getOrNull()
            }
        return WalletLocalSnapshot(
            kycStatus = kycStatus,
            kycFullName = prefs.getString(key(userId, "kyc_name"), "").orEmpty(),
            kycDocType = prefs.getString(key(userId, "kyc_doc"), "National ID").orEmpty(),
            kycLast4 = prefs.getString(key(userId, "kyc_last4"), "").orEmpty(),
            voiceMinutesToday = voiceMins,
            streakDays = streak,
            referralCount = prefs.getInt(key(userId, "ref_count"), 0),
            reservedGems = reserved,
            payoutHolds = holds,
        )
    }

    fun submitKyc(userId: String, fullName: String, docType: String, last4: String): WalletLocalSnapshot {
        val cleanName = fullName.trim().take(60)
        val cleanLast4 = last4.filter { it.isLetterOrDigit() }.takeLast(4)
        prefs.edit()
            .putString(key(userId, "kyc_status"), KycStatus.PENDING_REVIEW.name)
            .putString(key(userId, "kyc_name"), cleanName)
            .putString(key(userId, "kyc_doc"), docType.trim().take(24))
            .putString(key(userId, "kyc_last4"), cleanLast4)
            .apply()
        return load(userId)
    }

    fun addVoiceMinutes(userId: String, deltaMinutes: Int): WalletLocalSnapshot {
        val current = load(userId).voiceMinutesToday
        val next = (current + deltaMinutes).coerceIn(0, 600)
        prefs.edit()
            .putString(key(userId, "voice_date"), todayUtc())
            .putInt(key(userId, "voice_mins"), next)
            .apply()
        return load(userId)
    }

    fun recordClaimedStreak(userId: String, previousClaimDay: String?): WalletLocalSnapshot {
        val prev = WalletEconomics.computeStreakDays(previousClaimDay, load(userId).streakDays)
        val next = if (previousClaimDay == todayUtc()) prev else ((prev % 7) + 1)
        prefs.edit()
            .putInt(key(userId, "streak"), next.coerceIn(1, 7))
            .apply()
        return load(userId)
    }

    fun queuePayoutHold(
        userId: String,
        gemsAmount: Long,
        netUsd: Double,
        feePercent: Int,
        method: String,
        accountInput: String,
    ): WalletLocalSnapshot {
        val current = load(userId)
        val now = System.currentTimeMillis()
        val masked = accountInput.trim().takeLast(4).padStart(4, '•')
        val cleanMethod = method.replace("|", "").trim().take(24)
        val id = "WD-${now.toString().takeLast(6)}"
        val newItem = PayoutHoldItem(
            id = id,
            gemsAmount = gemsAmount,
            netUsd = netUsd,
            feePercent = feePercent,
            method = cleanMethod,
            accountMasked = "••••$masked",
            createdAtMillis = now,
            holdEndsAtMillis = now + WalletEconomics.HOLD_WINDOW_MILLIS,
            status = "HOLD_72H",
        )
        val updated = (listOf(newItem) + current.payoutHolds).take(10)
        val serialized = updated.joinToString("\n") {
            "${it.id}|${it.gemsAmount}|${it.netUsd}|${it.feePercent}|${it.method}|${it.accountMasked}|${it.createdAtMillis}|${it.holdEndsAtMillis}|${it.status}"
        }
        prefs.edit()
            .putLong(key(userId, "reserved_gems"), current.reservedGems + gemsAmount)
            .putString(key(userId, "holds"), serialized)
            .apply()
        return load(userId)
    }
}
