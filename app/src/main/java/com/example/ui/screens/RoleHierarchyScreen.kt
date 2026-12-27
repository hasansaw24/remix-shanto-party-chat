package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EarningTier
import com.example.data.EntryEffectKind
import com.example.data.EntryEffectPolicy
import com.example.data.RoleTierGroup
import com.example.data.SvipSpec
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VipSpec
import com.example.data.VoxRoleTier
import com.example.ui.components.AmbientPartyBackground
import com.example.ui.components.SvipBadgePill
import com.example.ui.components.SvipWingedCrest
import com.example.ui.components.VipBeveledShieldTag
import com.example.ui.components.VoxEntryEffectOverlay
import com.example.ui.components.VoxFramedAvatar
import com.example.ui.components.VoxRoleBadgeVector
import com.example.ui.components.VoxRoleIdPill
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DimText
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.tabular

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoleHierarchyScreen(
    profile: UserProfile?,
    isSuperAdminOverride: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val effectiveRole = if (isSuperAdminOverride) UserRole.SUPER_ADMIN else (profile?.parsedRole ?: UserRole.USER)
    val myTier = remember(effectiveRole) { VoxRoleTier.fromUserRole(effectiveRole) }
    val mySvip = remember(profile) { SvipSpec.isSvipUnlocked(profile) }
    val myEarningTier = remember(profile) { EarningTier.resolve(profile) }

    var selectedGroup by remember { mutableStateOf<RoleTierGroup?>(null) }
    var previewEffect by remember { mutableStateOf<EntryEffectKind?>(null) }
    var previewLabel by remember { mutableStateOf("") }
    var previewIdCode by remember { mutableStateOf("VP-SA-0001") }

    val filteredTiers = remember(selectedGroup) {
        when (selectedGroup) {
            null -> VoxRoleTier.entries
            RoleTierGroup.PRIVILEGE -> emptyList()
            RoleTierGroup.COMMERCE -> listOf(VoxRoleTier.COIN_SELLER, VoxRoleTier.AGENCY, VoxRoleTier.HOST)
            else -> VoxRoleTier.entries.filter { it.group == selectedGroup }
        }
    }

    AmbientPartyBackground(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("role_hierarchy_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SnowText)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Role Hierarchy & Visual Specs", style = MaterialTheme.typography.titleLarge, color = SnowText)
                    Text("Animated Frames • Badges • Entry Effect Policy", style = MaterialTheme.typography.labelSmall, color = MetallicGold)
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Active User Identity Preview
                item {
                    Surface(
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.2.dp, myTier.primaryColor.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(listOf(myTier.surfaceTint, ElevatedSurface))
                                )
                                .padding(14.dp),
                        ) {
                            VoxFramedAvatar(
                                displayName = profile?.displayName ?: "V",
                                photoUrl = profile?.photoUrl.orEmpty(),
                                tier = myTier,
                                isSvip = mySvip,
                                size = 56.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Your Active Identity", style = MaterialTheme.typography.labelSmall, color = DimText)
                                Text(
                                    text = profile?.displayName ?: "VoxParty Member",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SnowText,
                                )
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    VipBeveledShieldTag(level = profile?.vipLevel ?: 1L)
                                    VoxRoleBadgeVector(
                                        tier = myTier,
                                        multiplierTag = if (myTier == VoxRoleTier.HOST) myEarningTier.multiplierLabel else null,
                                    )
                                    if (mySvip) SvipBadgePill()
                                }
                                Spacer(Modifier.height(5.dp))
                                VoxRoleIdPill(
                                    idCode = VoxRoleTier.formatMemberId(myTier, profile?.uniqueUserId),
                                    tier = myTier,
                                )
                            }
                        }
                    }
                }

                // Category Filter Chips
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                    ) {
                        val chips = listOf(
                            null to "All Tiers",
                            RoleTierGroup.ADMIN to "Admin (1–4)",
                            RoleTierGroup.GROWTH to "Growth (5–6)",
                            RoleTierGroup.COMMERCE to "No Entry Effect (7–9)",
                            RoleTierGroup.PRIVILEGE to "SVIP & VIP",
                        )
                        chips.forEach { (grp, label) ->
                            val selected = selectedGroup == grp
                            FilterChip(
                                selected = selected,
                                onClick = { selectedGroup = grp },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = ElevatedSurface,
                                    labelColor = MistText,
                                    selectedContainerColor = MetallicGold.copy(alpha = 0.2f),
                                    selectedLabelColor = MetallicGold,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = CardBorder,
                                    selectedBorderColor = MetallicGold,
                                ),
                            )
                        }
                    }
                }

                // Stackable Privilege Tiers: SVIP & VIP
                if (selectedGroup == null || selectedGroup == RoleTierGroup.PRIVILEGE) {
                    item {
                        Surface(
                            color = ElevatedSurface,
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(
                                1.4.dp,
                                Brush.linearGradient(listOf(SvipSpec.MoltenGold, SvipSpec.ImperialAmber, SvipSpec.MoltenGold)),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("svip_tier_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(
                                        Brush.radialGradient(
                                            listOf(SvipSpec.MoltenGold.copy(alpha = 0.14f), ElevatedSurface)
                                        )
                                    )
                                    .padding(16.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SvipWingedCrest(size = 62.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(SvipSpec.TITLE, style = MaterialTheme.typography.titleMedium, color = SvipSpec.MoltenGold)
                                            SvipBadgePill()
                                        }
                                        Text(SvipSpec.SUBTITLE, style = MaterialTheme.typography.labelSmall, color = MistText)
                                        Spacer(Modifier.height(4.dp))
                                        EntryPolicyPill(policy = EntryEffectPolicy.YES)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = SvipSpec.MoltenGold.copy(alpha = 0.28f))
                                Spacer(Modifier.height(8.dp))
                                SpecLine("Frame", SvipSpec.FRAME_SPEC)
                                SpecLine("Badge", SvipSpec.BADGE_SPEC)
                                SpecLine("Entry Effect", SvipSpec.ENTRY_EFFECT)
                                SpecLine("Status", if (mySvip) "Unlocked on your account" else "Unlocks at VIP 5+ or 50,000 Coins")
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        previewLabel = profile?.displayName ?: "VoxParty SVIP"
                                        previewIdCode = "SVIP • HONOR"
                                        previewEffect = EntryEffectKind.SVIP
                                    },
                                    border = BorderStroke(1.dp, SvipSpec.MoltenGold.copy(alpha = 0.7f)),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("preview_svip_entry"),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = SvipSpec.MoltenGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Preview SVIP Entry", color = SvipSpec.MoltenGold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = ElevatedSurface,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, VipSpec.ChampagneGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vip_tier_spec_card"),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    VipBeveledShieldTag(level = profile?.vipLevel ?: 1L)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(VipSpec.TITLE, style = MaterialTheme.typography.titleMedium, color = VipSpec.SoftGold)
                                        Text(VipSpec.SUBTITLE, style = MaterialTheme.typography.labelSmall, color = MistText)
                                    }
                                    EntryPolicyPill(policy = EntryEffectPolicy.YES)
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = CardBorder)
                                Spacer(Modifier.height(8.dp))
                                SpecLine("Frame", VipSpec.FRAME_SPEC)
                                SpecLine("Badge", VipSpec.BADGE_SPEC)
                                SpecLine("Entry Effect", VipSpec.ENTRY_EFFECT)
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        previewLabel = profile?.displayName ?: "VoxParty VIP"
                                        previewIdCode = "VIP ${profile?.vipLevel ?: 1L}"
                                        previewEffect = EntryEffectKind.VIP
                                    },
                                    border = BorderStroke(1.dp, VipSpec.ChampagneGold.copy(alpha = 0.65f)),
                                    shape = CircleShape,
                                    modifier = Modifier.testTag("preview_vip_entry"),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, null, tint = VipSpec.SoftGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Preview VIP Ribbon", color = VipSpec.SoftGold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // 9-Tier Role Cards
                items(filteredTiers, key = { it.name }) { tier ->
                    RoleTierSpecCard(
                        tier = tier,
                        isCurrentUserTier = tier == myTier,
                        sampleId = if (tier == myTier) VoxRoleTier.formatMemberId(tier, profile?.uniqueUserId) else tier.idPattern,
                        onPreviewEntry = when (tier) {
                            VoxRoleTier.COUNTRY_MANAGER -> {
                                {
                                    previewLabel = profile?.displayName ?: "Country Manager"
                                    previewIdCode = "VP-CM-BD-001"
                                    previewEffect = EntryEffectKind.COUNTRY_MANAGER
                                }
                            }
                            VoxRoleTier.ASSISTANT -> {
                                {
                                    previewLabel = profile?.displayName ?: "Assistant"
                                    previewIdCode = "VP-AS-BD-001"
                                    previewEffect = EntryEffectKind.ASSISTANT
                                }
                            }
                            else -> null
                        },
                    )
                }
            }
        }

        // Live animated entry effect overlay preview
        VoxEntryEffectOverlay(
            kind = previewEffect,
            displayName = previewLabel,
            idCode = previewIdCode,
            vipLevel = profile?.vipLevel ?: 1L,
            onDismiss = { previewEffect = null },
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoleTierSpecCard(
    tier: VoxRoleTier,
    isCurrentUserTier: Boolean,
    sampleId: String,
    onPreviewEntry: (() -> Unit)?,
) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isCurrentUserTier) 1.5.dp else 1.dp,
            color = if (isCurrentUserTier) tier.primaryColor else CardBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("role_tier_card_${tier.rank}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VoxFramedAvatar(
                    displayName = tier.badgeCode.take(1),
                    photoUrl = "",
                    tier = tier,
                    isSvip = false,
                    size = 46.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(color = SurfaceHigh, shape = CircleShape) {
                            Text(
                                text = "TIER ${tier.rank}",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = tier.primaryColor,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Text(tier.group.title, style = MaterialTheme.typography.labelSmall, color = DimText)
                        if (isCurrentUserTier) {
                            Text("• YOU", style = MaterialTheme.typography.labelSmall, color = NeonEmerald, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(tier.displayName, style = MaterialTheme.typography.titleMedium, color = SnowText)
                    Spacer(Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        VoxRoleBadgeVector(
                            tier = tier,
                            multiplierTag = if (tier == VoxRoleTier.HOST) "1.0x–2.2x" else null,
                        )
                        VoxRoleIdPill(idCode = sampleId, tier = tier)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            EntryPolicyPill(policy = tier.entryPolicy)
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(Modifier.height(8.dp))
            SpecLine("Frame", tier.frameSpec)
            SpecLine("Badge", tier.badgeSpec)
            SpecLine("Entry", "${tier.entryPrivileges} • ${tier.entryEffectSummary}")
            if (onPreviewEntry != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onPreviewEntry,
                    border = BorderStroke(1.dp, tier.primaryColor.copy(alpha = 0.65f)),
                    shape = CircleShape,
                    modifier = Modifier.testTag("preview_entry_tier_${tier.rank}"),
                ) {
                    Icon(Icons.Filled.PlayArrow, null, tint = tier.primaryColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Preview Entry Effect", color = tier.primaryColor, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun EntryPolicyPill(policy: EntryEffectPolicy) {
    val (color, icon) = when (policy) {
        EntryEffectPolicy.YES -> NeonEmerald to Icons.Filled.CheckCircle
        EntryEffectPolicy.NO -> DimText to Icons.Filled.Lock
        EntryEffectPolicy.MOD_NOTICE -> MetallicGold to Icons.Filled.CheckCircle
        EntryEffectPolicy.STANDARD -> MistText to Icons.Filled.CheckCircle
    }
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = CircleShape,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(policy.label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun SpecLine(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.labelSmall,
            color = MetallicGold,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MistText,
        )
    }
}
