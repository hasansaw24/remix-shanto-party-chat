package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalAppLanguage
import com.example.core.UiState
import com.example.core.tr
import com.example.data.MusicCategory
import com.example.data.MusicTrack
import com.example.data.ShantoDefaults
import com.example.data.UserProfile
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.LiveWaveIndicator
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.GlassSpecular
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceHigh
import com.example.ui.theme.InputFieldBg
import com.example.ui.theme.InputFieldBorder
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import androidx.compose.foundation.background
import androidx.compose.foundation.border

@Composable
fun MusicStudioScreen(
    profile: UserProfile?,
    tracksState: UiState<List<MusicTrack>>,
    onCycleLanguage: () -> Unit,
    onAddTrack: (title: String, artist: String, youtubeUrl: String, category: MusicCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val tracks = (tracksState as? UiState.Success)?.data ?: ShantoDefaults.defaultTracks

    var selectedTrack by remember(tracks) { mutableStateOf(tracks.firstOrNull() ?: ShantoDefaults.defaultTracks.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<MusicCategory?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(tracks, searchQuery, selectedCategory) {
        tracks.filter { track ->
            val catOk = selectedCategory == null || track.category == selectedCategory?.name
            val q = searchQuery.trim().lowercase()
            val qOk = q.isBlank() || track.title.lowercase().contains(q) || track.artist.lowercase().contains(q)
            catOk && qOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ShantoTopHeader(
                title = tr(lang, "Karaoke & Music"),
                coins = profile?.coins ?: 10000L,
                onCycleLanguage = onCycleLanguage,
            )
        }

        // Official YouTube Embedded Player Card
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.2.dp, PlumOutline.copy(alpha = 0.85f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(PlumContainerHigh, PlumContainer)))
                        .padding(12.dp),
                ) {
                    YouTubeEmbedPlayer(
                        rawVideoId = selectedTrack.youtubeVideoId,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(205.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedTrack.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${selectedTrack.artist} • Official YouTube Player",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                maxLines = 1,
                            )
                        }
                        IconButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.testTag("add_music_track_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Add YouTube Track", tint = ChampagneGold)
                        }
                    }
                }
            }
        }

        // Dual Studio Banners (Party Mix / Karaoke) with sleek glassmorphism
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Surface(
                    color = GlassSurface,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 0.dp,
                    border = BorderStroke(
                        1.dp,
                        if (selectedCategory == MusicCategory.PARTY) NeonCyan else GlassSpecular,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .clickable { selectedCategory = if (selectedCategory == MusicCategory.PARTY) null else MusicCategory.PARTY },
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(RoyalViolet.copy(alpha = 0.28f), GlassSurfaceHigh, NeonCyan.copy(alpha = 0.14f))
                                )
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = "Party Mix",
                            tint = NeonCyan.copy(alpha = 0.45f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(34.dp),
                        )
                        Column(
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                        ) {
                            Text(
                                tr(lang, "Party Mix"),
                                color = SnowText,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                tr(lang, "Trending Vibes"),
                                color = NeonCyan,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.5.dp, if (selectedCategory == MusicCategory.KARAOKE) ElectricMagenta else PlumOutline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .clickable { selectedCategory = if (selectedCategory == MusicCategory.KARAOKE) null else MusicCategory.KARAOKE },
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(R.drawable.ic_room_karaoke),
                            contentDescription = "Karaoke Lounge",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.94f)))
                                ),
                        )
                        Column(
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                        ) {
                            Text(
                                tr(lang, "Karaoke"),
                                color = SnowText,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                tr(lang, "Sing Live"),
                                color = ElectricMagenta,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }

        // Music Search Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = MistText)
                        }
                    }
                },
                placeholder = { Text(tr(lang, "Search Karaoke, Acoustic & Party songs..."), color = DimText) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = SnowText,
                    unfocusedTextColor = SnowText,
                    focusedContainerColor = InputFieldBg,
                    unfocusedContainerColor = InputFieldBg,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = InputFieldBorder,
                    cursorColor = NeonCyan,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("music_search_input"),
            )
        }

        // Category Chips
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(tr(lang, "All"), fontWeight = if (selectedCategory == null) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = PlumContainer,
                        labelColor = MistText,
                        selectedContainerColor = ElectricMagenta.copy(alpha = 0.34f),
                        selectedLabelColor = SnowText,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == null,
                        borderColor = PlumOutline.copy(alpha = 0.7f),
                        selectedBorderColor = ElectricMagenta,
                    ),
                )
                listOf(
                    MusicCategory.KARAOKE,
                    MusicCategory.PARTY,
                    MusicCategory.BANGLA,
                ).forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(tr(lang, cat.titleEn, cat.titleBn), fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PlumContainer,
                            labelColor = MistText,
                            selectedContainerColor = RoyalViolet.copy(alpha = 0.38f),
                            selectedLabelColor = SnowText,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == cat,
                            borderColor = PlumOutline.copy(alpha = 0.7f),
                            selectedBorderColor = NeonCyan,
                        ),
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyPartyState(
                    icon = Icons.Filled.MusicNote,
                    title = tr(lang, "No Matching Songs"),
                    subtitle = tr(lang, "Tap + to add an official YouTube video ID"),
                )
            }
        } else {
            items(filtered, key = { it.id }) { track ->
                val isPlaying = selectedTrack.id == track.id
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = if (isPlaying) 6.dp else 3.dp,
                    border = BorderStroke(1.dp, if (isPlaying) ElectricMagenta else PlumOutline.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { selectedTrack = track },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                if (isPlaying) Brush.horizontalGradient(listOf(RoyalViolet.copy(alpha = 0.38f), PlumContainer))
                                else Brush.horizontalGradient(listOf(PlumContainerHigh, PlumContainer))
                            )
                            .padding(12.dp),
                    ) {
                        if (track.category == MusicCategory.KARAOKE.name) {
                            Image(
                                painter = painterResource(R.drawable.ic_room_karaoke),
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(RoyalViolet.copy(alpha = 0.36f), GlassSurfaceHigh)))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.32f), RoundedCornerShape(12.dp)),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MusicNote,
                                    contentDescription = track.title,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = SnowText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${track.artist} • ${if (track.category == MusicCategory.DJ.name) "PARTY" else track.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isPlaying) NeonCyan else MistText,
                                maxLines = 1,
                            )
                        }
                        if (isPlaying) {
                            LiveWaveIndicator(color = ChampagneGold, modifier = Modifier.padding(end = 6.dp))
                        } else {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Play Track",
                                tint = NeonCyan,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(MusicCategory.KARAOKE) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(tr(lang, "Add YouTube Track")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("YouTube URL / Video ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf(
                            MusicCategory.KARAOKE,
                            MusicCategory.PARTY,
                            MusicCategory.BANGLA,
                        ).forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c.titleEn) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddTrack(title, artist, url, cat)
                        showAddDialog = false
                    },
                    enabled = title.isNotBlank() && ShantoDefaults.extractSafeYoutubeId(url).isNotBlank(),
                ) { Text(tr(lang, "Add")) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(tr(lang, "Cancel")) }
            },
        )
    }
}
