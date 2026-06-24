package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.crimson.music.data.Track
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*

@Composable
fun ProfileScreen(
    favTracks: List<Track>,
    recentTracks: List<Track>,
    currentId: String?,
    onTrackClick: (List<Track>, Int) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 160.dp)
    ) {
        // Profile header
        item {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(90.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Crimson, Rose))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, null, tint = TextMain, modifier = Modifier.size(48.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Guest Listener", color = TextMain, style = MaterialTheme.typography.headlineMedium)
                Text("Powered by Cipherabhi", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    StatChip(favTracks.size.toString(), "Favourites")
                    StatChip(recentTracks.size.toString(), "Played")
                }
            }
        }

        // Favourites section
        item {
            Row(Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Favorite, null, tint = Crimson, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Favourite Songs", color = TextMain, style = MaterialTheme.typography.titleLarge)
            }
        }

        if (favTracks.isEmpty()) {
            item {
                EmptyHint(Icons.Filled.Favorite, "No favourites yet", "Tap ♥ on a song to save it here")
            }
        } else {
            itemsIndexed(favTracks) { i, track ->
                TrackRow(track, track.id == currentId) { onTrackClick(favTracks, i) }
            }
        }

        // Recently played section
        item {
            Row(
                Modifier.padding(top = 28.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.History, null, tint = Rose, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Recently Played", color = TextMain, style = MaterialTheme.typography.titleLarge)
            }
        }

        if (recentTracks.isEmpty()) {
            item {
                EmptyHint(Icons.Filled.MusicNote, "Nothing played yet", "Start listening to see your history")
            }
        } else {
            itemsIndexed(recentTracks) { i, track ->
                TrackRow(track, track.id == currentId) { onTrackClick(recentTracks, i) }
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Crimson, style = MaterialTheme.typography.headlineMedium)
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun EmptyHint(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String) {
    Box(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = TextMuted, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            Text(sub, color = TextMuted.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
        }
    }
}
