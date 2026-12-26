package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.PartyAsyncImage
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.YouTubeEmbedPlayer
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.RoyalViolet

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
                title = tr(lang, "DJ & Karaoke", "ডিজে ও কারাওকে"),
                coins = profile?.coins ?: 10000L,
                onCycleLanguage = onCycleLanguage,
            )
        }

        // Official YouTube Embedded Player Card
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, RoyalViolet.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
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

        // Dual Studio Banners (DJ / Karaoke)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (selectedCategory == MusicCategory.DJ) NeonCyan else Color.Transparent),
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                        .clickable { selectedCategory = if (selectedCategory == MusicCategory.DJ) null else MusicCategory.DJ },
                ) {
                    PartyAsyncImage(R.drawable.img_dj_stage, "DJ Studio", Modifier.fillMaxSize())
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        Text(tr(lang, "DJ Deck", "ডিজে রুম"), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (selectedCategory == MusicCategory.KARAOKE) ElectricMagenta else Color.Transparent),
                    modifier = Modifier
                        .weight(1f)
                        .height(92.dp)
                        .clickable { selectedCategory = if (selectedCategory == MusicCategory.KARAOKE) null else MusicCategory.KARAOKE },
                ) {
                    PartyAsyncImage(R.drawable.img_karaoke_stage, "Karaoke Lounge", Modifier.fillMaxSize())
                    Column(
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        Text(tr(lang, "Karaoke", "কারাওকে"), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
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
                placeholder = { Text(tr(lang, "Search DJ, Bangla, Karaoke songs...", "গান বা শিল্পী খুঁজুন...")) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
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
                    label = { Text(tr(lang, "All", "সব")) },
                )
                MusicCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(tr(lang, cat.titleEn, cat.titleBn)) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyPartyState(
                    icon = Icons.Filled.MusicNote,
                    title = tr(lang, "No Matching Songs", "কোনো গান পাওয়া যায়নি"),
                    subtitle = tr(lang, "Tap + to add an official YouTube video ID", "+ বাটনে চাপ দিয়ে ইউটিউব গান যোগ করুন"),
                )
            }
        } else {
            items(filtered, key = { it.id }) { track ->
                val isPlaying = selectedTrack.id == track.id
                Surface(
                    color = if (isPlaying) RoyalViolet.copy(alpha = 0.24f) else PlumContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isPlaying) ElectricMagenta else Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { selectedTrack = track },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        PartyAsyncImage(
                            resId = if (track.category == MusicCategory.KARAOKE.name) R.drawable.img_karaoke_stage else R.drawable.img_dj_stage,
                            contentDescription = track.title,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${track.artist} • ${track.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            Icons.Filled.PlayArrow,
                            contentDescription = "Play Track",
                            tint = if (isPlaying) ChampagneGold else NeonCyan,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var artist by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(MusicCategory.DJ) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(tr(lang, "Add YouTube Track", "ইউটিউব গান যোগ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Song Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("YouTube URL / Video ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        MusicCategory.entries.forEach { c ->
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
                ) { Text(tr(lang, "Add", "যোগ করুন")) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(tr(lang, "Cancel", "বাতিল")) }
            },
        )
    }
}
