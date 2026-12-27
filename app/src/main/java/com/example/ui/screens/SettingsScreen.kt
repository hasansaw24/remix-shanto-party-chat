package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.InAppUpdateState
import com.example.data.FriendEdge
import com.example.data.MeHubSnapshot
import com.example.data.SecurityUtils
import com.example.data.UserProfile
import com.example.data.VOXPARTY_VERSION_DISPLAY
import com.example.ui.components.BespokeSettingIcon
import com.example.ui.components.CustomStyledSwitch
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular

@Composable
fun SettingsScreen(
    language: AppLanguage,
    profile: UserProfile?,
    userEmail: String,
    userId: String,
    snapshot: MeHubSnapshot,
    blockedEdges: List<FriendEdge>,
    updateState: InAppUpdateState,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onToggleSystemFilePicker: (Boolean) -> Unit,
    onVerifySecurityCode: (String) -> Boolean,
    onSaveSecurityCode: (String) -> Unit,
    onVerifyVaultPassword: (String) -> Boolean,
    onSaveVaultPassword: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onCheckForUpdates: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var cacheBytes by remember { mutableLongStateOf(SecurityUtils.computeCacheSizeBytes(context)) }
    val cacheLabel = remember(cacheBytes) { SecurityUtils.formatByteSize(cacheBytes) }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var showSecurityCodeDialog by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showBlacklistDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showAgreementDialog by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .statusBarsPadding()
            .testTag("settings_screen"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SnowText)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = SnowText,
                fontWeight = FontWeight.Bold,
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize().testTag("settings_list"),
        ) {
            // Group 1: Preferences
            item {
                SettingsGroupHeader("Preferences")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Filled.Language,
                        accent = ElectricCyan,
                        title = "Language",
                        trailingValue = language.label,
                        tag = "setting_language",
                        onClick = { showLanguageDialog = true },
                    )
                    GroupDivider()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .clickable { onToggleSystemFilePicker(!snapshot.useSystemFilePicker) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("setting_system_file_picker"),
                    ) {
                        BespokeSettingIcon(icon = Icons.Filled.FolderOpen, accent = MetallicGold)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Use system file picker", color = SnowText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Uses Android's zero-permission media & document picker",
                                color = DimText,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        CustomStyledSwitch(
                            checked = snapshot.useSystemFilePicker,
                            onCheckedChange = onToggleSystemFilePicker,
                        )
                    }
                }
            }

            // Group 2: Security & Account
            item {
                SettingsGroupHeader("Security & Account")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Filled.NetworkCheck,
                        accent = NeonEmerald,
                        title = "Network diagnosis",
                        trailingValue = "Check",
                        tag = "setting_network_diagnosis",
                        onClick = { showNetworkDialog = true },
                    )
                    GroupDivider()
                    SettingsActionRow(
                        icon = Icons.Filled.Shield,
                        accent = MetallicGold,
                        title = "Security code",
                        trailingValue = if (snapshot.hasSecurityCode) "Active" else "Set up",
                        tag = "setting_security_code",
                        onClick = { showSecurityCodeDialog = true },
                    )
                    GroupDivider()
                    SettingsActionRow(
                        icon = Icons.Filled.AccountCircle,
                        accent = ElectricCyan,
                        title = "Account",
                        trailingValue = userEmail.ifBlank { "Google" },
                        tag = "setting_account",
                        onClick = { showAccountDialog = true },
                    )
                    GroupDivider()
                    SettingsActionRow(
                        icon = Icons.Filled.Lock,
                        accent = RoyalViolet,
                        title = "Change password",
                        trailingValue = if (snapshot.hasVaultPassword) "Update" else "Set",
                        tag = "setting_change_password",
                        onClick = { showPasswordDialog = true },
                    )
                }
            }

            // Group 3: Storage & Moderation
            item {
                SettingsGroupHeader("Storage & Moderation")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Filled.CleaningServices,
                        accent = NeonEmerald,
                        title = "Clear cache",
                        trailingValue = cacheLabel,
                        tag = "setting_clear_cache",
                        onClick = {
                            cacheBytes = SecurityUtils.computeCacheSizeBytes(context)
                            showClearCacheDialog = true
                        },
                    )
                    GroupDivider()
                    SettingsActionRow(
                        icon = Icons.Filled.Block,
                        accent = CoralAlert,
                        title = "Blacklist",
                        trailingValue = "${blockedEdges.size}",
                        tag = "setting_blacklist",
                        onClick = { showBlacklistDialog = true },
                    )
                }
            }

            // Group 4: Info & Session
            item {
                SettingsGroupHeader("Info & Session")
                Spacer(Modifier.height(6.dp))
                SettingsGroupCard {
                    SettingsActionRow(
                        icon = Icons.Filled.Info,
                        accent = MetallicGold,
                        title = "About us $VOXPARTY_VERSION_DISPLAY",
                        trailingValue = VOXPARTY_VERSION_DISPLAY,
                        tag = "setting_about_us",
                        onClick = { showAboutDialog = true },
                    )
                    GroupDivider()
                    SettingsActionRow(
                        icon = Icons.Filled.Description,
                        accent = MistText,
                        title = "User Agreement",
                        tag = "setting_user_agreement",
                        onClick = { showAgreementDialog = true },
                    )
                }
                Spacer(Modifier.height(14.dp))
                // Visually separated destructive Sign out row
                Surface(
                    onClick = { showSignOutDialog = true },
                    color = CoralAlert.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("setting_sign_out"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        BespokeSettingIcon(icon = Icons.AutoMirrored.Filled.ExitToApp, accent = CoralAlert)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Sign out",
                            color = CoralAlert,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CoralAlert)
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(
            current = language,
            onDismiss = { showLanguageDialog = false },
            onApply = { selected ->
                onSetLanguage(selected)
                showLanguageDialog = false
                onNotify("Language updated to ${selected.label}")
            },
        )
    }
    if (showNetworkDialog) {
        NetworkDiagnosisDialog(onDismiss = { showNetworkDialog = false })
    }
    if (showSecurityCodeDialog) {
        SecurityCodeDialog(
            hasExistingCode = snapshot.hasSecurityCode,
            onVerifyExisting = onVerifySecurityCode,
            onSaveNewCode = {
                onSaveSecurityCode(it)
                onNotify("Security code saved")
            },
            onDismiss = { showSecurityCodeDialog = false },
        )
    }
    if (showAccountDialog) {
        AccountDetailsDialog(
            profile = profile,
            userEmail = userEmail,
            userId = userId,
            onCopyId = { id ->
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("VoxParty ID", id))
                onNotify("Copied ID:$id")
            },
            onDismiss = { showAccountDialog = false },
        )
    }
    if (showPasswordDialog) {
        ChangePasswordDialog(
            hasExistingPassword = snapshot.hasVaultPassword,
            onVerifyExisting = onVerifyVaultPassword,
            onSavePassword = {
                onSaveVaultPassword(it)
                onNotify("Vault password updated")
            },
            onDismiss = { showPasswordDialog = false },
        )
    }
    if (showClearCacheDialog) {
        ClearCacheConfirmDialog(
            cacheSizeLabel = cacheLabel,
            onConfirm = {
                val freed = SecurityUtils.clearCacheAndMeasureReclaimed(context)
                cacheBytes = SecurityUtils.computeCacheSizeBytes(context)
                showClearCacheDialog = false
                onNotify("Cleared ${SecurityUtils.formatByteSize(freed)} of cached data")
            },
            onDismiss = { showClearCacheDialog = false },
        )
    }
    if (showBlacklistDialog) {
        BlacklistDialog(
            blockedEdges = blockedEdges,
            onUnblock = { friendId ->
                onUnblockUser(friendId)
                onNotify("Account unblocked")
            },
            onDismiss = { showBlacklistDialog = false },
        )
    }
    if (showAboutDialog) {
        AboutUsDialog(
            updateState = updateState,
            onCheckForUpdates = onCheckForUpdates,
            onDismiss = { showAboutDialog = false },
        )
    }
    if (showAgreementDialog) {
        UserAgreementDialog(onDismiss = { showAgreementDialog = false })
    }
    if (showSignOutDialog) {
        SignOutConfirmDialog(
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false },
        )
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing * 1.4f),
        color = MetallicGold,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 6.dp),
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column { content() }
    }
}

@Composable
private fun GroupDivider() {
    HorizontalDivider(color = CardBorder.copy(alpha = 0.7f), modifier = Modifier.padding(horizontal = 14.dp))
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    trailingValue: String? = null,
    tag: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(tag),
    ) {
        BespokeSettingIcon(icon = icon, accent = accent)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = SnowText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (!trailingValue.isNullOrBlank()) {
            Text(
                text = trailingValue,
                color = MistText,
                style = MaterialTheme.typography.bodySmall.tabular(),
                maxLines = 1,
                modifier = Modifier.padding(end = 4.dp),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = DimText,
            modifier = Modifier.size(20.dp),
        )
    }
}
