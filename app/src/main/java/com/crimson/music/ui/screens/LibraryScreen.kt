package com.crimson.music.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crimson.music.data.Playlist
import com.crimson.music.ui.HomeUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.ShimmerBox
import com.crimson.music.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun LibraryScreen(state: HomeUiState, onPlaylistClick: (Playlist) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        // Header with animated Melofy logo
        Row(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("YOUR", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                Text("Library", color = TextMain, style = MaterialTheme.typography.headlineLarge)
            }
            MelofyLogoMini()
        }

        if (state.loading) {
            // Albums shimmer row
            Spacer(Modifier.height(8.dp))
            ShimmerBox(Modifier.width(120.dp).height(16.dp), corner = 8.dp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(3) { ShimmerBox(Modifier.size(140.dp), corner = 20.dp) }
            }
            Spacer(Modifier.height(24.dp))
            // Playlists shimmer
            ShimmerBox(Modifier.width(130.dp).height(16.dp), corner = 8.dp)
            Spacer(Modifier.height(14.dp))
            repeat(6) {
                Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ShimmerBox(Modifier.size(56.dp), corner = 14.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        ShimmerBox(Modifier.fillMaxWidth(0.55f).height(13.dp), corner = 6.dp)
                        Spacer(Modifier.height(6.dp))
                        ShimmerBox(Modifier.fillMaxWidth(0.3f).height(11.dp), corner = 5.dp)
                    }
                }
            }
        } else {
            // Albums section
            if (state.albums.isNotEmpty()) {
                Text(
                    "🎵 Albums", color = TextMain,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    itemsIndexed(state.albums) { i, album ->
                        val anim = remember { Animatable(0f) }
                        LaunchedEffect(Unit) {
                            delay(i * 55L)
                            anim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                        }
                        Column(
                            Modifier.width(140.dp)
                                .graphicsLayer { scaleX = 0.85f + anim.value * 0.15f; scaleY = scaleX; alpha = anim.value }
                                .clickable { onPlaylistClick(album) }
                        ) {
                            Box(Modifier.size(140.dp)) {
                                CoverArt(album.artworkUrl, 140.dp, corner = 18.dp)
                                Box(
                                    Modifier.align(Alignment.TopStart).padding(7.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Crimson)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ALBUM", color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                            Spacer(Modifier.height(7.dp))
                            Text(album.name ?: "Album", color = TextMain,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(album.user?.name ?: "", color = TextMuted,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Playlists section
            Text(
                "Saved Playlists", color = TextMain,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            LazyColumn(contentPadding = PaddingValues(bottom = 160.dp)) {
                itemsIndexed(state.playlists) { _, pl ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onPlaylistClick(pl) }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoverArt(pl.artworkUrl, 56.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                pl.name ?: "Playlist", color = TextMain,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text("${pl.trackCount ?: 0} tracks", color = TextMuted,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text("›", color = TextMuted)
                    }
                }
            }
        }
    }
}
