package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.MusicCategory
import com.example.data.MusicTrack
import com.example.data.UserProfile
import com.example.data.VirtualGift
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.VoidObsidian

/**
 * Explore tab combining Karaoke & Music Studio and Mini Games & Gift Gallery
 * under a sleek Obsidian & Gold segmented control so all existing features remain intact.
 */
@Composable
fun ExploreScreen(
    profile: UserProfile?,
    tracksState: UiState<List<MusicTrack>>,
    gifts: List<VirtualGift>,
    onCycleLanguage: () -> Unit,
    onAddTrack: (title: String, artist: String, youtubeUrl: String, category: MusicCategory) -> Unit,
    onPlayGame: (gameName: String, entryCoins: Long, winCoins: Long, onResult: (Long) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    var segment by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = ElevatedSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(4.dp),
            ) {
                ExploreSegmentPill(
                    label = "Music & Karaoke",
                    icon = Icons.Filled.LibraryMusic,
                    selected = segment == 0,
                    tag = "explore_tab_music",
                    onClick = { segment = 0 },
                    modifier = Modifier.weight(1f),
                )
                ExploreSegmentPill(
                    label = "Games & Gifts",
                    icon = Icons.Filled.SportsEsports,
                    selected = segment == 1,
                    tag = "explore_tab_games",
                    onClick = { segment = 1 },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (segment == 0) {
                MusicStudioScreen(
                    profile = profile,
                    tracksState = tracksState,
                    onCycleLanguage = onCycleLanguage,
                    onAddTrack = onAddTrack,
                )
            } else {
                GamesGiftsScreen(
                    profile = profile,
                    gifts = gifts,
                    onCycleLanguage = onCycleLanguage,
                    onPlayGame = onPlayGame,
                )
            }
        }
    }
}

@Composable
private fun ExploreSegmentPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MetallicGold else ElevatedSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp)
            .testTag(tag),
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) VoidObsidian else MistText,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) VoidObsidian else MistText,
            maxLines = 1,
        )
    }
}
