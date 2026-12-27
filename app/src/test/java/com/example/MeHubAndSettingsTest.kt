package com.example

import android.content.Context
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.core.AppLanguage
import com.example.core.InAppUpdateState
import com.example.core.UiState
import com.example.data.DEFAULT_PROFILE_ID
import com.example.data.DEFAULT_REGION_CODE
import com.example.data.MeHubPreferences
import com.example.data.MeHubSnapshot
import com.example.data.PasswordStrength
import com.example.data.ProfileGender
import com.example.data.SecurityUtils
import com.example.data.UserProfile
import com.example.data.VOXPARTY_VERSION_DISPLAY
import com.example.data.WallOfFameItem
import com.example.data.resolveDisplayNumericId
import com.example.ui.screens.ProfileHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ShantoPartyTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class MeHubAndSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `security utils hashes secrets with salt isolation and scores password strength`() {
        val h1 = SecurityUtils.hashSecret("1234", "sc:userA")
        val h2 = SecurityUtils.hashSecret("1234", "sc:userA")
        val h3 = SecurityUtils.hashSecret("1234", "sc:userB")
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)

        assertEquals(PasswordStrength.EMPTY, SecurityUtils.evaluatePasswordStrength(""))
        assertEquals(PasswordStrength.WEAK, SecurityUtils.evaluatePasswordStrength("abc"))
        assertEquals(PasswordStrength.FAIR, SecurityUtils.evaluatePasswordStrength("Vox12345"))
        assertEquals(PasswordStrength.STRONG, SecurityUtils.evaluatePasswordStrength("VoxParty!2026"))
    }

    @Test
    fun `security utils measures and clears app cache directory`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cacheFile = File(context.cacheDir, "test_cache_blob.tmp")
        cacheFile.writeBytes(ByteArray(2048) { 7 })

        val before = SecurityUtils.computeCacheSizeBytes(context)
        assertTrue("Expected cache size >= 2048 bytes, got $before", before >= 2048L)
        assertTrue(SecurityUtils.formatByteSize(1024L).contains("KB", ignoreCase = true))

        val reclaimed = SecurityUtils.clearCacheAndMeasureReclaimed(context)
        assertTrue("Expected reclaimed bytes > 0, got $reclaimed", reclaimed >= 2048L)
        assertFalse(cacheFile.exists())
    }

    @Test
    fun `me hub preferences isolates users and persists all fields`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = MeHubPreferences(context)

        val defaultA = prefs.load("user_a")
        assertEquals(0, defaultA.cubeLevel)
        assertEquals(0, defaultA.emblemLevel)
        assertEquals(DEFAULT_REGION_CODE, defaultA.regionCode)
        assertEquals(ProfileGender.FEMALE, defaultA.gender)

        assertTrue(defaultA.useSystemFilePicker)
        prefs.updateIdentity("user_a", ProfileGender.MALE, "us")
        prefs.setUseSystemFilePicker("user_a", false)
        prefs.setChatPrice("user_a", 250L)
        prefs.setSecurityCode("user_a", "4321")
        prefs.setVaultPassword("user_a", "Strong!Pass1")
        val item = WallOfFameItem(
            id = "w1",
            title = "Crown Legend",
            category = "VIP",
            badgeCode = "CROWN",
            accentHex = 0xFFF5C451L,
        )
        prefs.addWallOfFameSlot("user_a", item)
        prefs.addAlbumUri("user_a", "content://media/picker/1")

        val loadedA = prefs.load("user_a")
        assertEquals(ProfileGender.MALE, loadedA.gender)
        assertEquals("US", loadedA.regionCode)
        assertFalse(loadedA.useSystemFilePicker)
        assertEquals(250L, loadedA.chatPriceCoins)
        assertTrue(prefs.verifySecurityCode("user_a", "4321"))
        assertFalse(prefs.verifySecurityCode("user_a", "9999"))
        assertTrue(prefs.verifyVaultPassword("user_a", "Strong!Pass1"))
        assertFalse(prefs.verifyVaultPassword("user_a", "wrong"))
        assertEquals(1, loadedA.wallOfFameItems.size)
        assertEquals("Crown Legend", loadedA.wallOfFameItems.first().title)
        assertEquals(listOf("content://media/picker/1"), loadedA.albumUris)

        // Ensure user_b stays isolated from user_a
        val loadedB = prefs.load("user_b")
        assertEquals(DEFAULT_REGION_CODE, loadedB.regionCode)
        assertTrue(loadedB.useSystemFilePicker)
        assertTrue(loadedB.wallOfFameItems.isEmpty())
        assertTrue(loadedB.albumUris.isEmpty())
        assertFalse(prefs.verifySecurityCode("user_b", "4321"))

        val afterRemove = prefs.removeWallOfFameSlot("user_a", "w1")
        assertTrue(afterRemove.wallOfFameItems.isEmpty())
        val afterAlbumRemove = prefs.removeAlbumUri("user_a", "content://media/picker/1")
        assertTrue(afterAlbumRemove.albumUris.isEmpty())
    }

    @Test
    fun `resolveDisplayNumericId falls back to default 4682328 when blank`() {
        assertEquals(DEFAULT_PROFILE_ID, resolveDisplayNumericId(null))
        assertEquals(DEFAULT_PROFILE_ID, resolveDisplayNumericId(UserProfile(uniqueUserId = "VP-01")))
        assertEquals("9876543", resolveDisplayNumericId(UserProfile(uniqueUserId = "ID:9876543")))
    }

    @Test
    fun `profile hub screen renders required header, levels, tabs, grid options, and VoxParty branding`() {
        var walletClicked = false
        var settingsClicked = false

        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                ProfileHubScreen(
                    profile = UserProfile(
                        userId = "u1",
                        displayName = "Elena",
                        uniqueUserId = "",
                        coins = 5_000L,
                        bio = "Voice party host",
                    ),
                    isOwner = false,
                    friendsCount = 4,
                    coinHistoryState = UiState.Success(emptyList()),
                    snapshot = MeHubSnapshot(),
                    onOpenProfileDetail = {},
                    onOpenWallet = { walletClicked = true },
                    onOpenSettings = { settingsClicked = true },
                    onOpenDashboard = {},
                    onOpenRoleHierarchy = {},
                    onCycleSeason = {},
                    onUpdateIdentity = { _, _, _, _, _ -> },
                    onUpdateChatPrice = {},
                    onAddWallOfFameSlot = {},
                    onRemoveWallOfFameSlot = {},
                    onAddAlbumUri = {},
                    onRemoveAlbumUri = {},
                    onNotify = {},
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(300L)
        composeRule.waitForIdle()

        // Header, region, copyable ID, counters, and level badges
        composeRule.onNodeWithText("ID:4682328", substring = true).assertExists()
        composeRule.onNodeWithText("FR", substring = true).assertExists()
        composeRule.onNodeWithText("Friends").assertExists()
        composeRule.onNodeWithText("Fans").assertExists()
        composeRule.onNodeWithText("Following").assertExists()
        assertTrue(
            "Expected Lv.0 badges for cube and circular emblem",
            composeRule.onAllNodesWithText("Lv.0", substring = true).fetchSemanticsNodes().size >= 2,
        )

        // Wallet, Benefits, VoxParty VIP banner, and Showcase Tabs
        composeRule.onNodeWithText("Wallet").assertExists()
        composeRule.onNodeWithText("Benefits").assertExists()
        composeRule.onNodeWithText("VoxParty VIP Membership", substring = true).assertExists()
        composeRule.onNodeWithText("Wall of Fame").assertExists()
        composeRule.onNodeWithText("Album").assertExists()

        // Scroll to verify all 11 primary feature grid items + 2 utility items
        val listNode = composeRule.onNodeWithTag("me_hub_screen")
        val primaryItems = listOf(
            "Badge",
            "Mall",
            "My invitation",
            "Chat price",
            "My level",
            "Agency",
            "Points Center",
            "Pretty ID",
            "CP List",
            "Daily tasks",
            "Material Records",
        )
        listNode.performScrollToIndex(4)
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.waitForIdle()
        primaryItems.forEach { label ->
            composeRule.onNodeWithText(label, substring = true).assertExists()
        }
        composeRule.onNodeWithText("New").assertExists()

        // Utility items + floating Anchor Policy badge
        listNode.performScrollToIndex(5)
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Feedback").assertExists()
        composeRule.onNodeWithText("Setting").assertExists()
        composeRule.onNodeWithText("Anchor Policy").assertExists()

        // Zero old or third-party branding
        assertEquals(0, composeRule.onAllNodesWithText("Shanto", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("DJ", substring = false, ignoreCase = true).fetchSemanticsNodes().size)

        // Verify navigation callbacks
        composeRule.onNodeWithText("Setting").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()
        assertTrue(settingsClicked)

        listNode.performScrollToIndex(1)
        composeRule.mainClock.advanceTimeBy(150L)
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wallet").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()
        assertTrue(walletClicked)
    }

    @Test
    fun `settings screen renders all 11 mandatory options and opens destructive sign out dialog`() {
        var confirmedSignOut = false

        composeRule.setContent {
            ShantoPartyTheme(darkTheme = true) {
                SettingsScreen(
                    language = AppLanguage.ENGLISH,
                    profile = UserProfile(userId = "u1", displayName = "Elena"),
                    userEmail = "elena@example.com",
                    userId = "u1",
                    snapshot = MeHubSnapshot(),
                    blockedEdges = emptyList(),
                    updateState = InAppUpdateState.Idle,
                    onBack = {},
                    onSetLanguage = {},
                    onToggleSystemFilePicker = {},
                    onVerifySecurityCode = { false },
                    onSaveSecurityCode = {},
                    onVerifyVaultPassword = { false },
                    onSaveVaultPassword = {},
                    onUnblockUser = {},
                    onCheckForUpdates = {},
                    onSignOut = { confirmedSignOut = true },
                    onNotify = {},
                )
            }
        }
        composeRule.waitForIdle()

        val settingsList = composeRule.onNodeWithTag("settings_list")
        val foundOptions = mutableSetOf<String>()
        val expectedOptions = listOf(
            "Language",
            "Use system file picker",
            "Network diagnosis",
            "Security code",
            "Account",
            "Change password",
            "Clear cache",
            "Blacklist",
            "About us $VOXPARTY_VERSION_DISPLAY",
            "User Agreement",
            "Sign out",
        )
        for (idx in 0..3) {
            settingsList.performScrollToIndex(idx)
            composeRule.waitForIdle()
            expectedOptions.forEach { title ->
                if (composeRule.onAllNodesWithText(title, substring = true).fetchSemanticsNodes().isNotEmpty()) {
                    foundOptions.add(title)
                }
            }
        }
        assertEquals("Missing Settings options: ${expectedOptions - foundOptions}", expectedOptions.toSet(), foundOptions)

        // Destructive Sign out row triggers confirmation dialog
        settingsList.performScrollToIndex(3)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setting_sign_out").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Sign Out?").assertExists()
        composeRule.onNode(hasTestTag("confirm_sign_out_button")).assertExists().performClick()
        composeRule.waitForIdle()
        assertTrue(confirmedSignOut)
    }
}
