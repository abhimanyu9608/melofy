package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crimson.music.data.Artist
import com.crimson.music.data.Track
import com.crimson.music.ui.SearchMode
import com.crimson.music.ui.SearchUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*

private data class GenreChip(val emoji: String, val name: String, val query: String, val c1: Long, val c2: Long)
private val GENRE_CHIPS = listOf(
    GenreChip("🎬", "Bollywood", "bollywood", 0xFFFF6B35, 0xFFFF2D4A),
    GenreChip("🎥", "Hollywood", "hollywood", 0xFF667EEA, 0xFF764BA2),
    GenreChip("✨", "Pop", "pop hits", 0xFFFF2D4A, 0xFFFF5E62),
    GenreChip("🎤", "Hip-Hop", "hip hop", 0xFF0F2027, 0xFF2C5364),
    GenreChip("⚡", "EDM", "edm electronic", 0xFF11998E, 0xFF38EF7D),
    GenreChip("🎵", "R&B", "rnb soul", 0xFF8E2DE2, 0xFF4A00E0),
    GenreChip("🤘", "Rock", "rock", 0xFF434343, 0xFF000000),
    GenreChip("🇮🇳", "Hindi", "hindi songs", 0xFFFF9933, 0xFF138808),
    GenreChip("🎺", "Bhojpuri", "bhojpuri", 0xFFFFD700, 0xFFFF8C00),
    GenreChip("🪔", "Gujarati", "gujarati music", 0xFFFF6B6B, 0xFFFFE66D),
    GenreChip("🥁", "Marathi", "marathi songs", 0xFF4ECDC4, 0xFF44A08D),
    GenreChip("🎻", "Punjabi", "punjabi", 0xFFf7971e, 0xFFffd200),
)

@Composable
fun SearchScreen(
    state: SearchUiState,
    currentId: String?,
    onQuery: (String) -> Unit,
    onModeChange: (SearchMode) -> Unit,
    onTrackClick: (List<Track>, Int) -> Unit,
    onArtistClick: (Artist) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(16.dp))
            Text("Search", color = TextMain, style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(vertical = 12.dp))

            OutlinedTextField(
                value = state.query, onValueChange = onQuery,
                placeholder = { Text(if (state.searchMode == SearchMode.Tracks) "Songs, playlists…" else "Artist name…", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextMuted) },
                singleLine = true, shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBg, unfocusedContainerColor = CardBg,
                    focusedBorderColor = Crimson, unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextMain, unfocusedTextColor = TextMain, cursorColor = Crimson),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))

            // Mode tabs
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(CardBg).padding(4.dp)) {
                SearchMode.entries.forEach { mode ->
                    val selected = state.searchMode == mode
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Crimson else Color.Transparent)
                            .clickable { onModeChange(mode) }.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(mode.name, color = if (selected) Color.White else TextMuted,
                            style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        when {
            state.loading -> LoadingBlock()
            state.query.isBlank() && state.searchMode == SearchMode.Tracks -> {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Browse by Genre", color = TextMain, style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 14.dp))
                }
                LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(GENRE_CHIPS) { chip ->
                        Box(Modifier.width(120.dp).height(80.dp).clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(Color(chip.c1), Color(chip.c2))))
                            .clickable { onQuery(chip.query) }.padding(12.dp)) {
                            Text(chip.emoji, fontSize = 22.sp, modifier = Modifier.align(Alignment.TopStart))
                            Text(chip.name, color = Color.White,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier.align(Alignment.BottomStart))
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Popular Searches", color = TextMuted, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 10.dp))
                    listOf("trending music", "lofi chill", "workout beats", "party songs", "acoustic covers").forEach { tag ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(12.dp))
                            .background(CardBg).clickable { onQuery(tag) }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Search, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(tag, color = TextMain, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            state.query.isBlank() && state.searchMode == SearchMode.Artists -> {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text("Search for artists by name", color = TextMuted, modifier = Modifier.padding(top = 20.dp))
                }
            }
            state.searchMode == SearchMode.Tracks -> {
                if (state.results.isEmpty()) {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Text("No results for \"${state.query}\".", color = TextMuted, modifier = Modifier.padding(top = 20.dp))
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 160.dp)) {
                        itemsIndexed(state.results) { i, track ->
                            TrackRow(track, track.id == currentId) { onTrackClick(state.results, i) }
                        }
                    }
                }
            }
            else -> {
                if (state.artistResults.isEmpty()) {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Text("No artists found for \"${state.query}\".", color = TextMuted, modifier = Modifier.padding(top = 20.dp))
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 160.dp)) {
                        items(state.artistResults) { artist ->
                            ArtistRow(artist) { onArtistClick(artist) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArtistRow(artist: Artist, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Crimson, DeepRed)))) {
            if (artist.avatarUrl != null) {
                CoverArt(artist.avatarUrl, size = androidx.compose.ui.unit.Dp.Unspecified, corner = 26.dp,
                    modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Filled.Person, null, tint = Color.White,
                    modifier = Modifier.size(30.dp).align(Alignment.Center))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(artist.name ?: "Unknown", color = TextMain, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (artist.isVerified == true) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.CheckCircle, "Verified", tint = Crimson, modifier = Modifier.size(14.dp))
                }
            }
            Text("@${artist.handle ?: ""}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
        val followers = artist.followerCount
        if (followers != null && followers > 0) {
            Text(fmtNum(followers), color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun fmtNum(n: Int): String = when {
    n >= 1_000_000 -> "%.1fM".format(n / 1_000_000f)
    n >= 1_000 -> "%.1fK".format(n / 1_000f)
    else -> n.toString()
}
