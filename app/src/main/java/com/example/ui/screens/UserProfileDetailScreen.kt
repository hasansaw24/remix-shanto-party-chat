package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.DEFAULT_BIO_SIGNATURE
import com.example.data.MeHubSnapshot
import com.example.data.ProfileGender
import com.example.data.SvipSpec
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.data.VoxRoleTier
import com.example.data.WallOfFameItem
import com.example.data.resolveDisplayNumericId
import com.example.ui.components.CircularEmblemLevelBadge
import com.example.ui.components.CosmicSeasonalBanner
import com.example.ui.components.CurvedSegmentedShowcaseBar
import com.example.ui.components.GenderRegionBadge
import com.example.ui.components.MetallicCubeLevelBadge
import com.example.ui.components.VoxFramedAvatar
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderBright
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular

@Composable
fun UserProfileDetailScreen(
    profile: UserProfile?,
    isOwner: Boolean,
    friendsCount: Int,
    snapshot: MeHubSnapshot,
    onBack: () -> Unit,
    onCycleSeason: () -> Unit,
    onUpdateIdentity: (name: String, bio: String, frame: String, gender: ProfileGender, region: String) -> Unit,
    onAddWallOfFameSlot: (WallOfFameItem) -> Unit,
    onRemoveWallOfFameSlot: (String) -> Unit,
    onAddAlbumUri: (String) -> Unit,
    onRemoveAlbumUri: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var showcaseTab by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddSlotDialog by remember { mutableStateOf(false) }

    val effectiveRole = if (isOwner) UserRole.SUPER_ADMIN else (profile?.parsedRole ?: UserRole.USER)
    val voxTier = remember(effectiveRole) { VoxRoleTier.fromUserRole(effectiveRole) }
    val isSvip = remember(profile) { SvipSpec.isSvipUnlocked(profile) }
    val displayId = remember(profile) { resolveDisplayNumericId(profile) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            onAddAlbumUri(uri.toString())
            onNotify("Photo added to Album")
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 32.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .testTag("user_profile_detail_screen"),
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                CosmicSeasonalBanner(
                    themeIndex = snapshot.seasonalThemeIndex,
                    modifier = Modifier
                        .height(190.dp)
                        .clickable { onCycleSeason() },
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.55f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, CardBorderBright),
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_detail_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SnowText)
                        }
                    }
                    Surface(
                        color = VoidObsidian.copy(alpha = 0.55f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
                    ) {
                        IconButton(onClick = { showEditDialog = true }, modifier = Modifier.testTag("profile_detail_edit_button")) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = MetallicGold)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 122.dp, start = 16.dp, end = 16.dp),
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        VoxFramedAvatar(
                            displayName = profile?.displayName.orEmpty().ifBlank { "V" },
                            photoUrl = profile?.photoUrl.orEmpty(),
                            tier = voxTier,
                            isSvip = isSvip,
                            size = 86.dp,
                        )
                        Spacer(Modifier.width(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 8.dp),
                        ) {
                            MetallicCubeLevelBadge(level = snapshot.cubeLevel)
                            CircularEmblemLevelBadge(level = snapshot.emblemLevel)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = profile?.displayName.orEmpty().ifBlank { "VoxParty Member" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = SnowText,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GenderRegionBadge(gender = snapshot.gender, regionCode = snapshot.regionCode)
                        Surface(
                            color = SurfaceHigh,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CardBorderBright),
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("VoxParty ID", displayId))
                                onNotify("Copied ID:$displayId")
                            },
                            modifier = Modifier.testTag("detail_copy_id_pill"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "ID:$displayId",
                                    color = MetallicGold,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.width(5.dp))
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", tint = ElectricCyan, modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = profile?.bio.orEmpty().ifBlank { DEFAULT_BIO_SIGNATURE },
                        style = MaterialTheme.typography.bodySmall,
                        color = MistText,
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = ElevatedSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth(),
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
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            CurvedSegmentedShowcaseBar(
                selectedTab = showcaseTab,
                onSelectTab = { showcaseTab = it },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        if (showcaseTab == 0) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    FilterChip(
                        selected = true,
                        onClick = {},
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MetallicGold.copy(alpha = 0.18f),
                            selectedLabelColor = MetallicGold,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = true,
                            selectedBorderColor = MetallicGold.copy(alpha = 0.6f),
                        ),
                        modifier = Modifier.testTag("wall_of_fame_all_chip"),
                    )
                    Text(
                        text = "${snapshot.wallOfFameItems.size}/8 slots",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = DimText,
                    )
                }
                WallOfFameTwoColumnGrid(
                    items = snapshot.wallOfFameItems,
                    onAddClick = { showAddSlotDialog = true },
                    onRemoveClick = onRemoveWallOfFameSlot,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            item {
                Spacer(Modifier.height(12.dp))
                AlbumGalleryGrid(
                    uris = snapshot.albumUris,
                    onAddPhoto = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRemoveUri = onRemoveAlbumUri,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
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
}

@Composable
internal fun ProfileCounterColumn(label: String, value: Long, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium.tabular(),
            color = color,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DimText,
        )
    }
}

@Composable
internal fun WallOfFameTwoColumnGrid(
    items: List<WallOfFameItem>,
    onAddClick: () -> Unit,
    onRemoveClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCells = maxOf(2, ((items.size + 2) / 2) * 2).coerceAtMost(8)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = modifier.fillMaxWidth()) {
        for (rowIdx in 0 until totalCells step 2) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                for (col in 0..1) {
                    val idx = rowIdx + col
                    val item = items.getOrNull(idx)
                    if (item != null) {
                        val accent = Color(item.accentHex)
                        Surface(
                            color = ElevatedSurface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp),
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                IconButton(
                                    onClick = { onRemoveClick(item.id) },
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove slot", tint = DimText, modifier = Modifier.size(16.dp))
                                }
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.align(Alignment.CenterStart),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.18f)),
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(item.title, color = SnowText, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.category, color = accent, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = SurfaceHigh.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, CardBorderBright),
                            onClick = onAddClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(112.dp)
                                .testTag("wall_of_fame_add_slot"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MetallicGold.copy(alpha = 0.15f)),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Add showcase slot", tint = MetallicGold)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Add Slot", color = MistText, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AlbumGalleryGrid(
    uris: List<String>,
    onAddPhoto: () -> Unit,
    onRemoveUri: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cells = uris.size + 1
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = modifier.fillMaxWidth()) {
        for (rowIdx in 0 until cells step 3) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                for (col in 0..2) {
                    val idx = rowIdx + col
                    when {
                        idx == 0 -> {
                            Surface(
                                color = SurfaceHigh,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.5f)),
                                onClick = onAddPhoto,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("album_add_photo_button"),
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Add photo", tint = MetallicGold, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text("Upload", color = MetallicGold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        idx - 1 < uris.size -> {
                            val uriStr = uris[idx - 1]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ElevatedSurface),
                            ) {
                                AsyncImage(
                                    model = uriStr,
                                    contentDescription = "Album photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Surface(
                                    color = VoidObsidian.copy(alpha = 0.65f),
                                    shape = CircleShape,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(2.dp),
                                ) {
                                    IconButton(onClick = { onRemoveUri(uriStr) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove photo", tint = SnowText, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        else -> Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
