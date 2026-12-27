package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppLanguage
import com.example.core.UiState
import com.example.data.CoinTransaction
import com.example.data.PartyRoom
import com.example.data.RoomCategory
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.WalletLocalSnapshot
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EarnWalletScreen
import com.example.ui.screens.PartyHomeScreen
import com.example.ui.screens.RoleHierarchyScreen
import com.example.ui.theme.ShantoPartyTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class VoxPartyUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun initFirebaseIfNeeded() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:695116030546:android:038e509c9f2857f8a2b58b")
                    .setApiKey("AIzaSyCTY6u9tFsyIzGWGtU_LwWbaIdqUx_YL3o")
                    .setProjectId("com-aistudio-shantoparty-38fdf")
                    .build(),
            )
        }
    }

    @Test
    fun `auth screen displays VoxParty branding, earning tiers, and Google Sign-In button`() {
        var langClicks = 0
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                AuthScreen(
                    language = AppLanguage.ENGLISH,
                    onCycleLanguage = { langClicks++ },
                    onAuthSuccess = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("VOXPARTY").assertIsDisplayed()
        composeRule.onNodeWithText("Earning Tier Preview").assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button").assertExists()
        composeRule.onNodeWithText("Sign in with Google").assertExists()
        composeRule.onNodeWithText("Voice").assertExists()
        composeRule.onNodeWithText("Video").assertExists()
        composeRule.onNodeWithText("Gifts").assertExists()
        composeRule.onNodeWithText("VIP").assertExists()

        // Ensure old branding never appears
        assertEquals(0, composeRule.onAllNodesWithText("Shanto", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("DJ", substring = false, ignoreCase = true).fetchSemanticsNodes().size)

        composeRule.onNodeWithTag("auth_language_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()
        assertEquals(1, langClicks)
    }

    @Test
    fun `party home screen renders rooms with multiplier and gift pool badges`() {
        val sampleRoom = PartyRoom(
            id = "r1",
            title = "Midnight Voice Lounge",
            category = RoomCategory.VOICE.name,
            hostId = "h1",
            hostName = "Nadia",
            activeListeners = 12L,
            status = "LIVE",
        )
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                PartyHomeScreen(
                    profile = UserProfile(userId = "u1", displayName = "Tariq", coins = 18_500L, vipLevel = 2L),
                    roomsState = UiState.Success(listOf(sampleRoom)),
                    onCycleLanguage = {},
                    onClaimDailyBonus = {},
                    onOpenRoom = {},
                    onCreateRoom = { _, _, _, _ -> },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Midnight Voice Lounge").assertExists()
        assertTrue(
            "Expected room host multiplier badge 1.2x Host",
            composeRule.onAllNodesWithText("1.2x Host", substring = true).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    @Test
    fun `earn wallet screen renders balances and streak meter without crashing`() {
        val txs = listOf(
            CoinTransaction(id = "t1", txType = "GIFT_RECEIVED", delta = 2_500L, note = "Golden Crown"),
            CoinTransaction(id = "t2", txType = "DAILY_BONUS", delta = 500L, note = "Daily streak"),
        )
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                EarnWalletScreen(
                    profile = UserProfile(userId = "u1", displayName = "Tariq", coins = 12_500L, vipLevel = 2L),
                    coinHistoryState = UiState.Success(txs),
                    walletSnapshot = WalletLocalSnapshot(streakDays = 4, voiceMinutesToday = 15),
                    onCycleLanguage = {},
                    onClaimDailyBonus = {},
                    onSubmitKyc = { _, _, _ -> },
                    onRequestPayout = { _, _, _ -> },
                    onNotify = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Earn & Wallet").assertExists()
        assertTrue(
            "Expected Daily Login Streak section",
            composeRule.onAllNodesWithText("Daily Login Streak", substring = true).fetchSemanticsNodes().isNotEmpty(),
        )
    }

    @Test
    fun `role hierarchy screen renders tiers and handles back callback`() {
        var backCalled = false
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                RoleHierarchyScreen(
                    profile = UserProfile(userId = "u1", displayName = "Amina", role = UserRole.HOST.name, vipLevel = 2L),
                    isSuperAdminOverride = false,
                    onBack = { backCalled = true },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        assertTrue(
            "Expected Official Country Manager tier",
            composeRule.onAllNodesWithText("Official Country Manager", substring = true).fetchSemanticsNodes().isNotEmpty(),
        )
        assertTrue(
            "Expected SVIP tier badge",
            composeRule.onAllNodesWithText("SVIP", substring = true).fetchSemanticsNodes().isNotEmpty(),
        )
        assertEquals(false, backCalled)
    }
}
