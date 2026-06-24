package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.crimson.music.data.Artist
import com.crimson.music.data.Track
import com.crimson.music.ui.ArtistUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*

@Composable
fun ArtistScreen(
    state: ArtistUiState,
    currentId: String?,
    onBack: () -> Unit,
    onTrackClick: (List<Track>, Int) -> Unit
) {
    val artist = state.artist
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 160.dp)) {
        item {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                // Cover photo / gradient background
                if (artist?.coverUrl != null) {
                    CoverArt(
                        artist.coverUrl, size = androidx.compose.ui.unit.Dp.Unspecified,
                        corner = 0.dp, modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Crimson, DeepRed, Bg2))))
                }
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Bg))))
                Icon(
                    Icons.Filled.ArrowBack, "Back", tint = TextMain,
                    modifier = Modifier.padding(16.dp).size(28.dp)
                        .align(Alignment.TopStart).clickable(onClick = onBack)
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-36).dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    Modifier.size(80.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Crimson, DeepRed)))
                ) {
                    CoverArt(artist?.avatarUrl, size = androidx.compose.ui.unit.Dp.Unspecified, corner = 40.dp,
                        modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            artist?.name ?: "Artist", color = TextMain,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black)
                        )
                        if (artist?.isVerified == true) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Filled.CheckCircle, "Verified", tint = Crimson, modifier = Modifier.size(20.dp))
                        }
                    }
                    Text("@${artist?.handle ?: ""}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                ArtistStat(fmt(artist?.followerCount), "Followers")
                ArtistStat(fmt(artist?.trackCount), "Tracks")
            }
        }

        if (artist?.bio?.isNotBlank() == true) {
            item {
                Text(
                    artist.bio, color = TextMuted, style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp)
                )
            }
        }

        item {
            Text(
                "Songs", color = TextMain, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        if (state.loading) {
            item { LoadingBlock() }
        } else if (state.tracks.isEmpty()) {
            item {
                Text("No tracks found", color = TextMuted, modifier = Modifier.padding(20.dp))
            }
        } else {
            itemsIndexed(state.tracks) { i, track ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TrackRow(track, track.id == currentId) { onTrackClick(state.tracks, i) }
                }
            }
        }
    }
}

@Composable
private fun ArtistStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = TextMain, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

private fun fmt(n: Int?): String {
    if (n == null) return "—"
    return when {
        n >= 1_000_000 -> "%.1fM".format(n / 1_000_000f)
        n >= 1_000 -> "%.1fK".format(n / 1_000f)
        else -> n.toString()
    }
}
