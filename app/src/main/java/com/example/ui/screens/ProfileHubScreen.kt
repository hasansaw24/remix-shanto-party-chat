package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.UiState
import com.example.data.CoinTransaction
import com.example.data.DEFAULT_BIO_SIGNATURE
import com.example.data.MeHubSnapshot
import com.example.data.ProfileGender
import com.example.data.SvipSpec
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VoxRoleTier
import com.example.data.WallOfFameItem
import com.example.data.resolveDisplayNumericId
import com.example.ui.components.AnchorPolicyFloatingBadge
import com.example.ui.components.BespokeSettingIcon
import com.example.ui.components.CircularEmblemLevelBadge
import com.example.ui.components.CosmicSeasonalBanner
import com.example.ui.components.CurvedSegmentedShowcaseBar
import com.example.ui.components.GenderRegionBadge
import com.example.ui.components.MetallicCubeLevelBadge
import com.example.ui.components.VoxFramedAvatar
import com.example.ui.components.VoxVipPromoBanner
import com.example.ui.components.formatCoins
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderBright
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular

private data class FeatureTile(
    val feature: MeHubFeature,
    val label: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val badgeText: String? = null,
)

@Composable
fun ProfileHubScreen(
    profile: UserProfile?,
    isOwner: Boolean,
    friendsCount: Int,
    coinHistoryState: UiState<List<CoinTransaction>>,
    snapshot: MeHubSnapshot,
    onOpenProfileDetail: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDashboard: (UserRole) -> Unit,
    onOpenRoleHierarchy: () -> Unit,
    onCycleSeason: () -> Unit,
    onUpdateIdentity: (name: String, bio: String, frame: String, gender: ProfileGender, region: String) -> Unit,
    onUpdateChatPrice: (Long) -> Unit,
    onAddWallOfFameSlot: (WallOfFameItem) -> Unit,
    onRemoveWallOfFameSlot: (String) -> Unit,
    onAddAlbumUri: (String) -> Unit,
    onRemoveAlbumUri: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showcaseTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddSlotDialog by remember { mutableStateOf(false) }
    var activeFeature by remember { mutableStateOf<MeHubFeature?>(null) }

    val effectiveRole = if (isOwner) UserRole.SUPER_ADMIN else (profile?.parsedRole ?: UserRole.USER)
    val voxTier = remember(effectiveRole) { VoxRoleTier.fromUserRole(effectiveRole) }
    val isSvip = remember(profile) { SvipSpec.isSvipUnlocked(profile) }
    val displayId = remember(profile) { resolveDisplayNumericId(profile) }
    val transactions = (coinHistoryState as? UiState.Success)?.data.orEmpty()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            onAddAlbumUri(uri.toString())
            onNotify("Photo added to Album")
        }
    }

    val primaryTiles = remember {
        listOf(
            FeatureTile(MeHubFeature.BADGE, "Badge", Icons.Filled.MilitaryTech, MetallicGold, "tile_badge"),
            FeatureTile(MeHubFeature.MALL, "Mall", Icons.Filled.Storefront, ElectricCyan, "tile_mall"),
            FeatureTile(MeHubFeature.MY_INVITATION, "My invitation", Icons.Filled.CardGiftcard, NeonEmerald, "tile_my_invitation", badgeText = "New"),
            FeatureTile(MeHubFeature.CHAT_PRICE, "Chat price", Icons.Filled.Paid, MetallicGold, "tile_chat_price"),
            FeatureTile(MeHubFeature.MY_LEVEL, "My level", Icons.Filled.Star, RoyalViolet, "tile_my_level"),
            FeatureTile(MeHubFeature.AGENCY, "Agency", Icons.Filled.Business, ElectricCyan, "tile_agency"),
            FeatureTile(MeHubFeature.POINTS_CENTER, "Points Center", Icons.Filled.Diamond, NeonEmerald, "tile_points_center"),
            FeatureTile(MeHubFeature.PRETTY_ID, "Pretty ID", Icons.Filled.AutoAwesome, MetallicGold, "tile_pretty_id"),
            FeatureTile(MeHubFeature.CP_LIST, "CP List", Icons.Filled.Favorite, ElectricMagenta, "tile_cp_list"),
            FeatureTile(MeHubFeature.DAILY_TASKS, "Daily tasks", Icons.Filled.TaskAlt, NeonEmerald, "tile_daily_tasks"),
            FeatureTile(MeHubFeature.MATERIAL_RECORDS, "Material Records", Icons.Filled.ReceiptLong, MistText, "tile_material_records"),
        )
    }

    val copyToClipboard: (String, String) -> Unit = { label, value ->
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, value))
        onNotify("Copied $label: $value")
    }

    Box(modifier = modifier.fillMaxSize().background(VoidObsidian)) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize().testTag("me_hub_screen"),
        ) {
            // Cosmic Seasonal Header & Identity Block
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    CosmicSeasonalBanner(
                        themeIndex = snapshot.seasonalThemeIndex,
                        modifier = Modifier
                            .height(148.dp)
                            .clickable(onClick = onCycleSeason),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, start = 16.dp, end = 16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .clickable(onClick = onOpenProfileDetail)
                                    .testTag("me_hub_avatar_button"),
                            ) {
                                VoxFramedAvatar(
                                    displayName = profile?.displayName.orEmpty().ifBlank { "V" },
                                    photoUrl = profile?.photoUrl.orEmpty(),
                                    tier = voxTier,
                                    isSvip = isSvip,
                                    size = 70.dp,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(onClick = onOpenProfileDetail),
                            ) {
                                Text(
                                    text = profile?.displayName.orEmpty().ifBlank { "VoxParty Member" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SnowText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    GenderRegionBadge(gender = snapshot.gender, regionCode = snapshot.regionCode)
                                    Surface(
                                        color = SurfaceHigh.copy(alpha = 0.9f),
                                        shape = CircleShape,
                                        border = BorderStroke(1.dp, CardBorderBright),
                                        onClick = { copyToClipboard("ID", displayId) },
                                        modifier = Modifier.testTag("me_hub_copy_id_button"),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = "ID:$displayId",
                                                color = MetallicGold,
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", tint = ElectricCyan, modifier = Modifier.size(11.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = profile?.bio.orEmpty().ifBlank { DEFAULT_BIO_SIGNATURE },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MistText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(
                                onClick = { showEditDialog = true },
                                modifier = Modifier.testTag("edit_profile_button"),
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = MetallicGold)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        // Multi-Category Levels (Side-by-Side Metallic Cube & Circular Emblem)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MetallicCubeLevelBadge(level = snapshot.cubeLevel, modifier = Modifier.testTag("cube_level_badge"))
                            CircularEmblemLevelBadge(level = snapshot.emblemLevel, modifier = Modifier.testTag("emblem_level_badge"))
                            Spacer(Modifier.weight(1f))
                            Surface(
                                color = ElevatedSurface.copy(alpha = 0.88f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, CardBorderBright),
                                onClick = onOpenProfileDetail,
                                modifier = Modifier.testTag("open_profile_detail_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Text("Profile", color = SnowText, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Social Counters Row
            item {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                    ) {
                        ProfileCounterColumn("Friends", friendsCount.toLong(), SnowText)
                        ProfileCounterColumn("Fans", profile?.followersCount ?: 0L, MetallicGold)
                        ProfileCounterColumn("Following", profile?.followingCount ?: 0L, NeonEmerald)
                    }
                }
            }

            // Wallet & Benefits Row
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    QuickActionCard(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = "Wallet",
                        subtitle = "${formatCoins(profile?.coins ?: 10_000L)} Coins",
                        accent = MetallicGold,
                        tag = "me_hub_wallet_card",
                        onClick = onOpenWallet,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionCard(
                        icon = Icons.Filled.WorkspacePremium,
                        title = "Benefits",
                        subtitle = "VIP & Host Perks",
                        accent = NeonEmerald,
                        tag = "me_hub_benefits_card",
                        onClick = { activeFeature = MeHubFeature.BENEFITS },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // VoxParty VIP Promotional Membership Banner (No third-party branding)
            item {
                VoxVipPromoBanner(
                    vipLevel = profile?.vipLevel ?: 1L,
                    onClick = onOpenRoleHierarchy,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // Curved Segmented Showcase Bar (Wall of Fame / Album)
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    CurvedSegmentedShowcaseBar(
                        selectedTab = showcaseTab,
                        onSelectTab = { showcaseTab = it },
                    )
                    if (showcaseTab == 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MetallicGold.copy(alpha = 0.16f),
                                    selectedLabelColor = MetallicGold,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = true,
                                    selectedBorderColor = MetallicGold.copy(alpha = 0.55f),
                                ),
                            )
                            Text("2-Column Showcase", color = DimText, style = MaterialTheme.typography.labelSmall)
                        }
                        WallOfFameTwoColumnGrid(
                            items = snapshot.wallOfFameItems,
                            onAddClick = { showAddSlotDialog = true },
                            onRemoveClick = onRemoveWallOfFameSlot,
                        )
                    } else {
                        AlbumGalleryGrid(
                            uris = snapshot.albumUris,
                            onAddPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onRemoveUri = onRemoveAlbumUri,
                        )
                    }
                }
            }

            // Primary Feature Grid (All 11 Mandatory Options)
            item {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Creator & Social Hub",
                            style = MaterialTheme.typography.titleSmall,
                            color = MetallicGold,
                            fontWeight = FontWeight.Bold,
                        )
                        for (rowStart in primaryTiles.indices step 4) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                for (col in 0 until 4) {
                                    val tile = primaryTiles.getOrNull(rowStart + col)
                                    if (tile != null) {
                                        FeatureGridCell(
                                            tile = tile,
                                            onClick = { activeFeature = tile.feature },
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Secondary Utility Grid (2 Options: Feedback, Setting)
            item {
                Surface(
                    color = ElevatedSurface,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                    ) {
                        UtilityGridButton(
                            icon = Icons.Filled.Feedback,
                            label = "Feedback",
                            accent = ElectricCyan,
                            tag = "tile_feedback",
                            onClick = { activeFeature = MeHubFeature.FEEDBACK },
                            modifier = Modifier.weight(1f),
                        )
                        UtilityGridButton(
                            icon = Icons.Filled.Settings,
                            label = "Setting",
                            accent = MetallicGold,
                            tag = "tile_setting",
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Anchor Policy Floating Badge
        AnchorPolicyFloatingBadge(
            onClick = { activeFeature = MeHubFeature.ANCHOR_POLICY },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 14.dp),
        )
    }

    if (showEditDialog) {
        EditIdentityDialog(
            profile = profile,
            snapshot = snapshot,
            onDismiss = { showEditDialog = false },
            onSave = { name, bio, frame, gender, region ->
                onUpdateIdentity(name, bio, frame, gender, region)
                showEditDialog = false
            },
        )
    }

    if (showAddSlotDialog) {
        AddWallOfFameSlotDialog(
            onDismiss = { showAddSlotDialog = false },
            onAdd = {
                onAddWallOfFameSlot(it)
                showAddSlotDialog = false
                onNotify("Added ${it.title} to Wall of Fame")
            },
        )
    }

    val currentFeature = activeFeature
    if (currentFeature != null) {
        MeHubFeatureDialog(
            feature = currentFeature,
            profile = profile,
            snapshot = snapshot,
            transactions = transactions,
            onDismiss = { activeFeature = null },
            onUpdateChatPrice = onUpdateChatPrice,
            onCopyText = copyToClipboard,
            onOpenWallet = onOpenWallet,
            onOpenRoleHierarchy = onOpenRoleHierarchy,
            onOpenAgencyDashboard = { onOpenDashboard(UserRole.AGENCY_MANAGER) },
            onSubmitFeedback = { onNotify("Feedback sent — thank you!") },
        )
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        onClick = onClick,
        modifier = modifier.height(74.dp).testTag(tag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            BespokeSettingIcon(icon = icon, accent = accent, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = SnowText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MistText, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun FeatureGridCell(
    tile: FeatureTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag(tile.tag),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                BespokeSettingIcon(icon = tile.icon, accent = tile.accent, size = 42.dp)
                if (tile.badgeText != null) {
                    Surface(
                        color = NeonEmerald,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = tile.badgeText,
                            color = VoidObsidian,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = tile.label,
                color = SnowText,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun UtilityGridButton(
    icon: ImageVector,
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CardBorderBright),
        onClick = onClick,
        modifier = modifier.height(54.dp).testTag(tag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize(),
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = SnowText, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}
