package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CoinTransaction
import com.example.data.EarningTier
import com.example.data.EntryEffectKind
import com.example.data.EntryEffectPolicy
import com.example.data.KycStatus
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.SvipSpec
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VipSpec
import com.example.data.VoxRoleTier
import com.example.data.WalletEconomics
import com.example.data.WalletLocalStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoxPartyFeatureTest {

    @Test
    fun `earning tier resolves accurately across Starter, Host, and VIP Pro`() {
        val starter = UserProfile(userId = "u1", coins = 10_000L, vipLevel = 1L, role = UserRole.USER.name)
        val host = UserProfile(userId = "u2", coins = 16_000L, vipLevel = 1L, role = UserRole.USER.name)
        val hostByRole = UserProfile(userId = "u3", coins = 10_000L, vipLevel = 1L, role = UserRole.HOST.name)
        val vipPro = UserProfile(userId = "u4", coins = 36_000L, vipLevel = 1L, role = UserRole.USER.name)
        val vipProByVip = UserProfile(userId = "u5", coins = 10_000L, vipLevel = 3L, role = UserRole.USER.name)

        assertEquals(EarningTier.STARTER, EarningTier.resolve(starter))
        assertEquals(EarningTier.HOST, EarningTier.resolve(host))
        assertEquals(EarningTier.HOST, EarningTier.resolve(hostByRole))
        assertEquals(EarningTier.VIP_PRO, EarningTier.resolve(vipPro))
        assertEquals(EarningTier.VIP_PRO, EarningTier.resolve(vipProByVip))

        assertEquals(EarningTier.HOST, EarningTier.nextTier(EarningTier.STARTER))
        assertEquals(EarningTier.VIP_PRO, EarningTier.nextTier(EarningTier.HOST))
        assertNull(EarningTier.nextTier(EarningTier.VIP_PRO))

        val pLow = EarningTier.progressFraction(UserProfile(coins = 0L, vipLevel = 1L))
        val pMid = EarningTier.progressFraction(starter)
        val pHigh = EarningTier.progressFraction(UserProfile(coins = 500_000L, vipLevel = 5L))
        assertTrue(pLow in 0.08f..1f)
        assertTrue(pMid in 0.08f..1f)
        assertEquals(1f, pHigh, 0.0001f)
    }

    @Test
    fun `wallet economics computes gems, fees, multipliers, and gift pools correctly`() {
        assertEquals(7_000L, WalletEconomics.coinsToGems(10_000L, EarningTier.STARTER))
        assertEquals(7_500L, WalletEconomics.coinsToGems(10_000L, EarningTier.HOST))
        assertEquals(8_200L, WalletEconomics.coinsToGems(10_000L, EarningTier.VIP_PRO))
        assertEquals(0L, WalletEconomics.coinsToGems(-500L, EarningTier.VIP_PRO))

        assertEquals(10.0, WalletEconomics.grossUsdForGems(10_000L), 0.001)
        assertEquals(8.0, WalletEconomics.netUsdAfterFee(10_000L, EarningTier.STARTER), 0.001)
        assertEquals(8.5, WalletEconomics.netUsdAfterFee(10_000L, EarningTier.HOST), 0.001)
        assertEquals(9.0, WalletEconomics.netUsdAfterFee(10_000L, EarningTier.VIP_PRO), 0.001)
        assertEquals("$12.50", WalletEconomics.formatUsd(12.5))

        val vipRoom = PartyRoom(vipOnly = true, category = RoomCategory.VOICE.name, activeListeners = 10L)
        val videoRoom = PartyRoom(category = RoomCategory.VIDEO.name, activeListeners = 4L)
        val karaokeRoom = PartyRoom(category = RoomCategory.KARAOKE.name, activeListeners = 2L)
        val voiceRoom = PartyRoom(category = RoomCategory.VOICE.name, activeListeners = 0L)

        assertEquals("2.2x", WalletEconomics.roomMultiplier(vipRoom))
        assertEquals("1.8x", WalletEconomics.roomMultiplier(videoRoom))
        assertEquals("1.5x", WalletEconomics.roomMultiplier(karaokeRoom))
        assertEquals("1.2x", WalletEconomics.roomMultiplier(voiceRoom))

        assertEquals(29_500L, WalletEconomics.roomGiftPoolCoins(vipRoom))
        assertEquals(13_800L, WalletEconomics.roomGiftPoolCoins(videoRoom))
        assertEquals(9_400L, WalletEconomics.roomGiftPoolCoins(karaokeRoom))
        assertEquals(5_450L, WalletEconomics.roomGiftPoolCoins(voiceRoom))

        val txs = listOf(
            CoinTransaction(txType = "GIFT_SENT", delta = -500L),
            CoinTransaction(txType = "GIFT_RECEIVED", delta = 1_200L),
            CoinTransaction(txType = "DAILY_BONUS", delta = 300L),
        )
        assertEquals(1_700L, WalletEconomics.deriveGiftedCoinsTotal(txs))
        assertEquals(2, WalletEconomics.deriveGiftCount(txs))
    }

    @Test
    fun `wallet local store isolates users and persists KYC, voice minutes, and payout holds`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = WalletLocalStore(context)

        val userA = "test_user_a_${System.nanoTime()}"
        val userB = "test_user_b_${System.nanoTime()}"

        assertEquals(KycStatus.NOT_SUBMITTED, store.load(userA).kycStatus)

        val afterKyc = store.submitKyc(userA, "Amina Rahman", "Passport", "9876")
        assertEquals(KycStatus.PENDING_REVIEW, afterKyc.kycStatus)
        assertEquals("Amina Rahman", afterKyc.kycFullName)
        assertEquals("9876", afterKyc.kycLast4)
        // User B remains completely isolated
        assertEquals(KycStatus.NOT_SUBMITTED, store.load(userB).kycStatus)

        val afterMins = store.addVoiceMinutes(userA, 999)
        assertEquals(600, afterMins.voiceMinutesToday) // capped at 600

        val afterHold = store.queuePayoutHold(
            userId = userA,
            gemsAmount = 10_000L,
            netUsd = 9.0,
            feePercent = 10,
            method = "Bank|Wire",
            accountInput = "1234567890",
        )
        assertEquals(10_000L, afterHold.reservedGems)
        assertEquals(1, afterHold.payoutHolds.size)
        val hold = afterHold.payoutHolds.first()
        assertEquals("BankWire", hold.method) // pipe delimiter sanitized
        assertEquals("••••7890", hold.accountMasked)
        assertEquals("HOLD_72H", hold.status)
        assertEquals(WalletEconomics.HOLD_WINDOW_MILLIS, hold.holdEndsAtMillis - hold.createdAtMillis)
    }

    @Test
    fun `role hierarchy enforces 9 ordered tiers, ID formats, and entry effect policy`() {
        val tiers = VoxRoleTier.entries
        assertEquals(9, tiers.size)
        assertEquals((1..9).toList(), tiers.map { it.rank })

        // Entry effects allowed ONLY for CM and Assistant among roles
        assertEquals(EntryEffectPolicy.YES, VoxRoleTier.COUNTRY_MANAGER.entryPolicy)
        assertEquals(EntryEffectPolicy.YES, VoxRoleTier.ASSISTANT.entryPolicy)
        assertEquals(EntryEffectPolicy.NO, VoxRoleTier.COIN_SELLER.entryPolicy)
        assertEquals(EntryEffectPolicy.NO, VoxRoleTier.AGENCY.entryPolicy)
        assertEquals(EntryEffectPolicy.NO, VoxRoleTier.HOST.entryPolicy)

        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.COUNTRY_MANAGER, "42", "bd").startsWith("VP-CM-BD-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.ASSISTANT, "7", "us").startsWith("VP-AS-US-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.SUPER_ADMIN, "1").startsWith("VP-SA-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.ADMIN, "2").startsWith("VP-AD-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.BD_LEADER, "3").startsWith("VP-BDL-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.BD, "4").startsWith("VP-BD-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.COIN_SELLER, "5").startsWith("VP-CS-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.AGENCY, "6").startsWith("VP-AG-"))
        assertTrue(VoxRoleTier.formatMemberId(VoxRoleTier.HOST, "9").startsWith("VP-H-"))

        val regularHost = UserProfile(userId = "h1", role = UserRole.HOST.name, vipLevel = 0L, coins = 10_000L)
        val agencyMember = UserProfile(userId = "a1", role = UserRole.AGENCY_MANAGER.name, vipLevel = 0L, coins = 10_000L)
        val assistant = UserProfile(userId = "as1", role = UserRole.VD_MANAGER.name, vipLevel = 0L, coins = 10_000L)
        val svip = UserProfile(userId = "s1", role = UserRole.USER.name, vipLevel = 5L, coins = 5_000L)
        val vip = UserProfile(userId = "v1", role = UserRole.USER.name, vipLevel = 2L, coins = 10_000L)

        assertNull(EntryEffectKind.resolveForUser(regularHost))
        assertNull(EntryEffectKind.resolveForUser(agencyMember))
        assertEquals(EntryEffectKind.ASSISTANT, EntryEffectKind.resolveForUser(assistant))
        assertEquals(EntryEffectKind.SVIP, EntryEffectKind.resolveForUser(svip))
        assertEquals(EntryEffectKind.VIP, EntryEffectKind.resolveForUser(vip))
        assertTrue(SvipSpec.isSvipUnlocked(svip))
        assertFalse(SvipSpec.isSvipUnlocked(vip))
        assertTrue(VipSpec.isVipActive(vip))
        assertNotNull(EntryEffectKind.resolveForUser(UserProfile(vipLevel = 0L, coins = 60_000L)))
    }
}
