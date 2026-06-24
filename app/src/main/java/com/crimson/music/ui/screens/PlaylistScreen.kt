package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.crimson.music.data.Track
import com.crimson.music.ui.PlaylistUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*

@Composable
fun PlaylistScreen(
    state: PlaylistUiState,
    currentId: String?,
    onTrackClick: (List<Track>, Int) -> Unit
) {
    val pl = state.playlist
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 160.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(260.dp)
                    .background(Brush.verticalGradient(listOf(DeepRed, Bg)))
            ) {
                CoverArt(pl?.artworkUrl, 260.dp, corner = 0.dp, modifier = Modifier.fillMaxWidth())
                Box(
                    Modifier.fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Bg)))
                )
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Text("PLAYLIST", color = Crimson, style = MaterialTheme.typography.labelSmall)
                    Text(pl?.name ?: "Playlist", color = TextMain,
                        style = MaterialTheme.typography.headlineLarge)
                    Text("${state.tracks.size} tracks", color = TextMuted,
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    Modifier.size(54.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Crimson, Rose)))
                        .clickable { if (state.tracks.isNotEmpty()) onTrackClick(state.tracks, 0) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, "Play", tint = Color(0xFF2A0508),
                        modifier = Modifier.size(28.dp))
                }
                Icon(Icons.Filled.Favorite, null, tint = TextMuted, modifier = Modifier.size(26.dp))
                Icon(Icons.Filled.Download, null, tint = TextMuted, modifier = Modifier.size(26.dp))
            }
        }

        if (state.loading) {
            item { LoadingBlock() }
        } else {
            itemsIndexed(state.tracks) { i, track ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TrackRow(track, track.id == currentId) { onTrackClick(state.tracks, i) }
                }
            }
        }
    }
}
