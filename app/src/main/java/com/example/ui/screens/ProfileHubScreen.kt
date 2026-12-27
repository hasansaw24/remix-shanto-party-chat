package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.core.AppLanguage
import com.example.core.InAppUpdateState
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.CoinTransaction
import com.example.data.EarningTier
import com.example.data.SvipSpec
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VipConfig
import com.example.data.VoxRoleTier
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.SvipBadgePill
import com.example.ui.components.VipBadge
import com.example.ui.components.VoxFramedAvatar
import com.example.ui.components.VoxRoleBadgeVector
import com.example.ui.components.VoxRoleIdPill
import com.example.ui.components.formatCoins
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldGlowBorder
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileHubScreen(
    profile: UserProfile?,
    isOwner: Boolean,
    coinHistoryState: UiState<List<CoinTransaction>>,
    vipConfigs: List<VipConfig>,
    onSetLanguage: (AppLanguage) -> Unit,
    onCycleLanguage: () -> Unit,
    onUpdateProfile: (name: String, bio: String, frame: String, hideOnline: Boolean, allowDm: Boolean) -> Unit,
    onOpenApplicationForm: (UserRole) -> Unit,
    onOpenDashboard: (UserRole) -> Unit,
    onOpenRoleHierarchy: () -> Unit = {},
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
    updateState: InAppUpdateState = InAppUpdateState.Idle,
    onCheckForUpdates: () -> Unit = {},
    onStartUpdate: () -> Unit = {},
    onCompleteUpdate: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }

    val frameBrush = when (profile?.vipFrame) {
        "NEON_CYAN" -> Brush.sweepGradient(listOf(NeonCyan, RoyalViolet, NeonCyan))
        "MAGMA_ROSE" -> Brush.sweepGradient(listOf(ElectricMagenta, ChampagneGold, ElectricMagenta))
        else -> Brush.sweepGradient(listOf(ChampagneGold, ElectricMagenta, RoyalViolet, ChampagneGold))
    }

    val history = (coinHistoryState as? UiState.Success)?.data.orEmpty().take(12)

    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ShantoTopHeader(
                title = tr(lang, "Profile & Hub"),
                coins = profile?.coins ?: 10000L,
                onCycleLanguage = onCycleLanguage,
            )
        }

        // VIP Decorated Profile Card
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.2.dp, GoldGlowBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(Color(0xFF1F2B5E), PlumContainer)))
                        .padding(18.dp),
                ) {
                    val effectiveRole = if (isOwner) UserRole.SUPER_ADMIN else (profile?.parsedRole ?: UserRole.USER)
                    val voxTier = remember(effectiveRole) { VoxRoleTier.fromUserRole(effectiveRole) }
                    val isSvip = remember(profile) { SvipSpec.isSvipUnlocked(profile) }
                    val earningTier = remember(profile) { EarningTier.resolve(profile) }
                    val roleIdCode = remember(voxTier, profile?.uniqueUserId) {
                        VoxRoleTier.formatMemberId(voxTier, profile?.uniqueUserId)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VoxFramedAvatar(
                            displayName = profile?.displayName ?: "V",
                            photoUrl = profile?.photoUrl.orEmpty(),
                            tier = voxTier,
                            isSvip = isSvip,
                            size = 62.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName ?: "VoxParty Member",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                VipBadge(level = profile?.vipLevel ?: 1L)
                                if (isSvip) SvipBadgePill()
                                VoxRoleBadgeVector(
                                    tier = voxTier,
                                    multiplierTag = if (voxTier == VoxRoleTier.HOST) earningTier.multiplierLabel else null,
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VoxRoleIdPill(idCode = roleIdCode, tier = voxTier)
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("VoxParty ID", roleIdCode))
                                        onNotify("Copied ID: $roleIdCode")
                                    },
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("edit_profile_button")) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = ChampagneGold)
                        }
                    }
                    if (!profile?.bio.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(profile?.bio.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniStatBox(tr(lang, "Free Coins"), formatCoins(profile?.coins ?: 0L), ChampagneGold, Modifier.weight(1f))
                        MiniStatBox(tr(lang, "VIP Tier"), "Lv.${profile?.vipLevel ?: 1L}", ElectricMagenta, Modifier.weight(1f))
                        MiniStatBox(tr(lang, "Frame"), profile?.vipFrame?.take(6) ?: "GOLD", NeonCyan, Modifier.weight(1f))
                    }
                }
            }
        }

        // Role Hierarchy & SVIP Showcase Entry
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("open_role_hierarchy_button"),
            ) {
                HubActionRow(
                    icon = Icons.Filled.VerifiedUser,
                    title = "Role Hierarchy & SVIP Tiers",
                    subtitle = "9 role tiers (CM → Host), frames, ID pills & SVIP crest",
                    accent = ChampagneGold,
                    onClick = onOpenRoleHierarchy,
                )
            }
        }

        // Management Dashboards Section (5 Separate Dashboards)
        item {
            Text(
                text = tr(lang, "Management Dashboards"),
                style = MaterialTheme.typography.titleMedium,
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.72f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column {
                    HubActionRow(Icons.Filled.VerifiedUser, tr(lang, "Super Admin Dashboard"), tr(lang, "Full VoxParty platform control"), ChampagneGold) { onOpenDashboard(UserRole.SUPER_ADMIN) }
                    HorizontalDivider(color = PlumOutline.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 14.dp))
                    HubActionRow(Icons.Filled.AdminPanelSettings, tr(lang, "Admin Dashboard"), tr(lang, "Users, rooms, gifts & moderation"), ElectricMagenta) { onOpenDashboard(UserRole.ADMIN) }
                    HorizontalDivider(color = PlumOutline.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 14.dp))
                    HubActionRow(Icons.Filled.Public, tr(lang, "BD Manager Dashboard"), tr(lang, "Bangladesh agencies & hosts"), LiveEmerald) { onOpenDashboard(UserRole.BD_MANAGER) }
                    HorizontalDivider(color = PlumOutline.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 14.dp))
                    HubActionRow(Icons.Filled.LiveTv, tr(lang, "VD Manager Dashboard"), tr(lang, "Video & voice room control"), NeonCyan) { onOpenDashboard(UserRole.VD_MANAGER) }
                    HorizontalDivider(color = PlumOutline.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 14.dp))
                    HubActionRow(Icons.Filled.Business, tr(lang, "Agency Manager Dashboard"), tr(lang, "Agency ID, hosts & reports"), RoyalViolet) { onOpenDashboard(UserRole.AGENCY_MANAGER) }
                }
            }
        }

        // Role Application Forms Section (5 Separate Forms)
        item {
            Text(
                text = tr(lang, "Role Application Forms"),
                style = MaterialTheme.typography.titleMedium,
                color = NeonCyan,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            val formRoles = listOf(
                UserRole.SUPER_ADMIN to ChampagneGold,
                UserRole.ADMIN to ElectricMagenta,
                UserRole.BD_MANAGER to LiveEmerald,
                UserRole.VD_MANAGER to NeonCyan,
                UserRole.AGENCY_MANAGER to RoyalViolet,
            )
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.72f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column {
                    formRoles.forEachIndexed { idx, (role, color) ->
                        HubActionRow(
                            icon = Icons.Filled.Assignment,
                            title = tr(lang, "${role.titleEn} Application Form"),
                            subtitle = tr(lang, "Verified by backend approval"),
                            accent = color,
                            onClick = { onOpenApplicationForm(role) },
                        )
                        if (idx < formRoles.lastIndex) {
                            HorizontalDivider(color = PlumOutline.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 14.dp))
                        }
                    }
                }
            }
        }

        // VIP Membership Showcase
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.ic_vip_crown),
                            contentDescription = "VIP Crown",
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(tr(lang, "VIP Membership Levels"), style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    vipConfigs.forEach { tier ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${tier.badgeEmoji} Lv.${tier.level}", color = ChampagneGold, fontWeight = FontWeight.Bold, modifier = Modifier.width(68.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tier.titleEn, color = Color.White, style = MaterialTheme.typography.labelMedium)
                                Text(tier.perks, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Language & Privacy Settings
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = LiveEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text("Privacy Settings", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }
                    if (profile != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(tr(lang, "Hide Online Status"), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = profile.privacyHideOnline,
                                onCheckedChange = { onUpdateProfile(profile.displayName, profile.bio, profile.vipFrame, it, profile.privacyAllowDm) },
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(tr(lang, "Allow Private Messages"), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = profile.privacyAllowDm,
                                onCheckedChange = { onUpdateProfile(profile.displayName, profile.bio, profile.vipFrame, profile.privacyHideOnline, it) },
                            )
                        }
                    }
                }
            }
        }

        // Coin Transaction History
        if (history.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Recent Coin Ledger"), style = MaterialTheme.typography.titleSmall, color = Color.White)
                }
            }
            items(history, key = { it.id }) { tx ->
                Surface(
                    color = PlumContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.note, color = Color.White, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            Text(tx.txType, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(
                            text = if (tx.delta >= 0) "+${tx.delta}" else "${tx.delta}",
                            color = if (tx.delta >= 0) LiveEmerald else ElectricMagenta,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // App Updates (Google Play In-App Updates)
        item {
            val updateSubtitle = when (updateState) {
                InAppUpdateState.Idle -> "Version ${BuildConfig.VERSION_NAME} • Tap to check"
                InAppUpdateState.Checking -> "Checking Google Play for updates..."
                InAppUpdateState.UpToDate -> "Version ${BuildConfig.VERSION_NAME} • Up to date"
                is InAppUpdateState.Available -> "New update ready (code ${updateState.versionCode}) • Tap to install"
                is InAppUpdateState.Downloading -> "Downloading update (${(updateState.progress * 100).toInt()}%)..."
                InAppUpdateState.Downloaded -> "Update downloaded • Tap to restart & install"
                is InAppUpdateState.Info -> updateState.message
            }
            val updateAccent = when (updateState) {
                InAppUpdateState.Downloaded -> LiveEmerald
                is InAppUpdateState.Available -> ChampagneGold
                else -> NeonCyan
            }
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, updateAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("in_app_update_card"),
            ) {
                HubActionRow(
                    icon = Icons.Filled.SystemUpdate,
                    title = if (updateState is InAppUpdateState.Downloaded) {
                        tr(lang, "Restart to Finish Update")
                    } else {
                        tr(lang, "App Updates")
                    },
                    subtitle = updateSubtitle,
                    accent = updateAccent,
                    onClick = {
                        when (updateState) {
                            InAppUpdateState.Downloaded -> onCompleteUpdate()
                            is InAppUpdateState.Available -> onStartUpdate()
                            else -> onCheckForUpdates()
                        }
                    },
                )
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, ElectricMagenta.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = ElectricMagenta)
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "Sign Out"), color = ElectricMagenta)
            }
        }
    }

    if (showEditDialog && profile != null) {
        var name by remember { mutableStateOf(profile.displayName) }
        var bio by remember { mutableStateOf(profile.bio) }
        var frame by remember { mutableStateOf(profile.vipFrame) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(tr(lang, "Edit Profile & VIP Frame")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GOLD_PULSE", "NEON_CYAN", "MAGMA_ROSE").forEach { f ->
                            FilterChip(selected = frame == f, onClick = { frame = f }, label = { Text(f.substringBefore("_")) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(name, bio, frame, profile.privacyHideOnline, profile.privacyAllowDm)
                    showEditDialog = false
                }) { Text(tr(lang, "Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(tr(lang, "Cancel")) }
            },
        )
    }
}

@Composable
private fun MiniStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = PlumContainerHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.55f)),
        modifier = modifier,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 8.dp)) {
            Text(value, color = color, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
            Text(label, color = MistText, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun HubActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.2f))
                .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(12.dp)),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = SnowText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MistText, style = MaterialTheme.typography.bodySmall)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
        )
    }
}
