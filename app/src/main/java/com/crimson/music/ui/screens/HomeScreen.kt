package com.crimson.music.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crimson.music.data.Artist
import com.crimson.music.data.Playlist
import com.crimson.music.data.Track
import com.crimson.music.ui.ALL_CATEGORIES
import com.crimson.music.ui.HomeUiState
import com.crimson.music.ui.MusicCategory
import com.crimson.music.ui.UndergroundUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.ShimmerBox
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: HomeUiState,
    undergroundState: UndergroundUiState,
    currentId: String?,
    timeFilter: String,
    onTrackClick: (List<Track>, Int) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onCategoryClick: (MusicCategory) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onTimeFilterChange: (String) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 160.dp)
    ) {
        // Header with animated Melofy logo
        item {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically
            ) {
                Column {
                    Text("WELCOME BACK", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                    Text(
                        "Melofy", color = TextMain,
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black)
                    )
                }
                MelofyLogoMini()
            }
        }

        // Time filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 4.dp)) {
                items(listOf("week" to "This Week", "month" to "This Month", "year" to "This Year")) { (key, label) ->
                    FilterChip(
                        selected = timeFilter == key,
                        onClick = { onTimeFilterChange(key) },
                        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Crimson,
                            selectedLabelColor = Color.White,
                            containerColor = CardBg,
                            labelColor = TextMuted
                        ),
                        border = null
                    )
                }
            }
        }

        if (state.loading) {
            item { LoadingBlock() }
        } else if (state.error != null) {
            item { Text(state.error, color = TextMuted, modifier = Modifier.padding(top = 40.dp)) }
        } else {
            // Animated featured banner
            state.trending.firstOrNull()?.let { feat ->
                item {
                    val bannerScale = remember { Animatable(0.93f) }
                    val bannerAlpha = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        launch { bannerScale.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 180f)) }
                        launch { bannerAlpha.animateTo(1f, tween(500)) }
                    }
                    Box(
                        Modifier.fillMaxWidth().height(190.dp).padding(top = 4.dp)
                            .graphicsLayer { scaleX = bannerScale.value; scaleY = bannerScale.value; alpha = bannerAlpha.value }
                            .clip(RoundedCornerShape(26.dp))
                            .background(Brush.linearGradient(listOf(Crimson, DeepRed, Bg2)))
                            .clickable { onTrackClick(state.trending, 0) }
                    ) {
                        CoverArt(feat.artworkUrl, size = Dp.Unspecified, corner = 26.dp, modifier = Modifier.fillMaxSize())
                        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC120608)))))
                        Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                            Text("DAILY MIX", color = Rose, style = MaterialTheme.typography.labelSmall)
                            Text(feat.title ?: "", color = TextMain, style = MaterialTheme.typography.headlineMedium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(feat.artistName, color = TextMain.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Trending playlists
            if (state.playlists.isNotEmpty()) {
                item { AnimatedSectionHeader("Trending Playlists") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(state.playlists) { pl ->
                            Column(Modifier.width(150.dp).clickable { onPlaylistClick(pl) }) {
                                CoverArt(pl.artworkUrl, 150.dp, corner = 22.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(pl.name ?: "Playlist", color = TextMain, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                Text("${pl.trackCount ?: 0} tracks", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // New Albums horizontal row
            if (state.albums.isNotEmpty()) {
                item { AnimatedSectionHeader("🎵 New Albums") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        itemsIndexed(state.albums) { i, album ->
                            AlbumCard(album, i) { onPlaylistClick(album) }
                        }
                    }
                }
            }

            // Featured Artists with staggered pop-in
            if (state.featuredArtists.isNotEmpty()) {
                item { AnimatedSectionHeader("🎤 Featured Artists") }
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        itemsIndexed(state.featuredArtists) { index, artist ->
                            ArtistCategoryCard(artist, index) { onArtistClick(artist) }
                        }
                    }
                }
            }

            // Explore Categories with staggered scale animation
            item { AnimatedSectionHeader("Explore Categories") }
            item {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().height(460.dp),
                    userScrollEnabled = false
                ) {
                    itemsIndexed(ALL_CATEGORIES.take(8)) { index, cat ->
                        CategoryCard(cat, state.categoryCovers[cat.name], index) { onCategoryClick(cat) }
                    }
                }
            }

            // More Languages
            item { AnimatedSectionHeader("More Languages") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(ALL_CATEGORIES.drop(8)) { index, cat ->
                        LanguagePill(cat, state.categoryCovers[cat.name], index) { onCategoryClick(cat) }
                    }
                }
            }

            // Hindi Trending
            if (state.hindiTrending.isNotEmpty()) {
                item { AnimatedSectionHeader("🇮🇳 Hindi Trending") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        itemsIndexed(state.hindiTrending.take(12)) { i, track ->
                            val alpha = remember { Animatable(0f) }
                            val tx = remember { Animatable(40f) }
                            LaunchedEffect(Unit) {
                                delay(i * 50L)
                                launch { alpha.animateTo(1f, tween(350)) }
                                launch { tx.animateTo(0f, tween(350, easing = FastOutSlowInEasing)) }
                            }
                            Column(
                                Modifier.width(130.dp)
                                    .graphicsLayer { this.alpha = alpha.value; translationX = tx.value }
                                    .clickable { onTrackClick(state.hindiTrending, i) }
                            ) {
                                CoverArt(track.artworkUrl, 130.dp, corner = 18.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(track.title ?: "", color = TextMain, style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artistName, color = TextMuted, style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Underground
            if (undergroundState.tracks.isNotEmpty()) {
                item { AnimatedSectionHeader("🔥 Underground") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        itemsIndexed(undergroundState.tracks.take(10)) { i, track ->
                            val alpha = remember { Animatable(0f) }
                            LaunchedEffect(Unit) {
                                delay(i * 60L)
                                alpha.animateTo(1f, tween(400))
                            }
                            Column(
                                Modifier.width(130.dp)
                                    .graphicsLayer { this.alpha = alpha.value }
                                    .clickable { onTrackClick(undergroundState.tracks, i) }
                            ) {
                                CoverArt(track.artworkUrl, 130.dp, corner = 18.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(track.title ?: "", color = TextMain, style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artistName, color = TextMuted, style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Genre rows: Pop, Hip-Hop, Electronic
            listOf(
                Triple("🎸 Pop Hits",   state.popTracks,      state.popTracks),
                Triple("🎤 Hip-Hop",    state.hipHopTracks,   state.hipHopTracks),
                Triple("⚡ Electronic", state.electronicTracks, state.electronicTracks)
            ).forEach { (header, tracks, queue) ->
                if (tracks.isNotEmpty()) {
                    item { AnimatedSectionHeader(header) }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            itemsIndexed(tracks) { i, track ->
                                val alpha = remember { Animatable(0f) }
                                val tx = remember { Animatable(30f) }
                                LaunchedEffect(Unit) {
                                    delay(i * 45L)
                                    launch { alpha.animateTo(1f, tween(320)) }
                                    launch { tx.animateTo(0f, tween(320, easing = FastOutSlowInEasing)) }
                                }
                                Column(
                                    Modifier.width(120.dp)
                                        .graphicsLayer { this.alpha = alpha.value; translationX = tx.value }
                                        .clickable { onTrackClick(queue, i) }
                                ) {
                                    CoverArt(track.artworkUrl, 120.dp, corner = 16.dp)
                                    Spacer(Modifier.height(7.dp))
                                    Text(track.title ?: "", color = TextMain,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artistName, color = TextMuted,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // Global Trending
            item { AnimatedSectionHeader("Trending Now") }
            itemsIndexed(state.trending) { i, track ->
                TrackRow(track = track, isCurrent = track.id == currentId, onClick = { onTrackClick(state.trending, i) })
            }
        }
    }
}

// ── Animated Melofy logo (top-right corner) ─────────────────────────────────

@Composable
fun MelofyLogoMini() {
    val infinite = rememberInfiniteTransition(label = "logo")
    val b1 by infinite.animateFloat(0.32f, 0.68f, infiniteRepeatable(tween(520), RepeatMode.Reverse), "b1")
    val b2 by infinite.animateFloat(0.52f, 0.88f, infiniteRepeatable(tween(620, delayMillis = 90), RepeatMode.Reverse), "b2")
    val b3 by infinite.animateFloat(0.72f, 1.00f, infiniteRepeatable(tween(700, delayMillis = 180), RepeatMode.Reverse), "b3")
    val b4 by infinite.animateFloat(0.52f, 0.88f, infiniteRepeatable(tween(620, delayMillis = 270), RepeatMode.Reverse), "b4")
    val b5 by infinite.animateFloat(0.32f, 0.68f, infiniteRepeatable(tween(520, delayMillis = 360), RepeatMode.Reverse), "b5")
    val barHeights = listOf(b1, b2, b3, b4, b5)

    Box(
        Modifier.size(42.dp).clip(RoundedCornerShape(13.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1E0509), Color(0xFF2A0810)))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(26.dp, 22.dp)) {
            val barW = size.width / 9f
            val gap = barW * 0.75f
            val totalW = 5 * barW + 4 * gap
            val startX = (size.width - totalW) / 2f
            val r = CornerRadius(barW / 2f)
            barHeights.forEachIndexed { i, h ->
                val bh = size.height * h
                val bx = startX + i * (barW + gap)
                val by = (size.height - bh) / 2f
                val alpha = 0.55f + (1f - kotlin.math.abs(i - 2) / 2.5f) * 0.45f
                drawRoundRect(
                    Crimson.copy(alpha = alpha),
                    topLeft = Offset(bx, by),
                    size = Size(barW, bh),
                    cornerRadius = r
                )
            }
        }
    }
}

// ── Animated section header (slides in from left) ───────────────────────────

@Composable
private fun AnimatedSectionHeader(text: String) {
    val tx = remember { Animatable(-24f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { tx.animateTo(0f, tween(380, easing = FastOutSlowInEasing)) }
        launch { alpha.animateTo(1f, tween(380)) }
    }
    Text(
        text, color = TextMain, style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(top = 26.dp, bottom = 12.dp)
            .graphicsLayer { translationX = tx.value; this.alpha = alpha.value }
    )
}

// ── Category card with image background + staggered entrance ────────────────

@Composable
private fun CategoryCard(cat: MusicCategory, coverUrl: String?, index: Int, onClick: () -> Unit) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 75L)
        anim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    Box(
        Modifier.fillMaxWidth().height(105.dp)
            .graphicsLayer { scaleX = 0.82f + anim.value * 0.18f; scaleY = scaleX; alpha = anim.value }
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(cat.gradientStart), Color(cat.gradientEnd))))
            .clickable(onClick = onClick)
    ) {
        if (coverUrl != null) {
            CoverArt(coverUrl, size = Dp.Unspecified, corner = 20.dp, modifier = Modifier.fillMaxSize())
        }
        Box(Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0x22000000), Color(0xDD000000)))
        ))
        Box(Modifier.fillMaxSize().padding(14.dp)) {
            Text(cat.emoji, fontSize = 24.sp, modifier = Modifier.align(Alignment.TopEnd))
            Text(
                cat.name, color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

// ── Language pill with image + slide entrance ────────────────────────────────

@Composable
private fun LanguagePill(cat: MusicCategory, coverUrl: String?, index: Int, onClick: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    val tx = remember { Animatable(30f) }
    LaunchedEffect(Unit) {
        delay(index * 60L)
        launch { alpha.animateTo(1f, tween(350)) }
        launch { tx.animateTo(0f, tween(350, easing = FastOutSlowInEasing)) }
    }
    Box(
        Modifier.width(145.dp).height(64.dp)
            .graphicsLayer { this.alpha = alpha.value; translationX = tx.value }
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(Color(cat.gradientStart), Color(cat.gradientEnd))))
            .clickable(onClick = onClick)
    ) {
        if (coverUrl != null) {
            CoverArt(coverUrl, size = Dp.Unspecified, corner = 16.dp, modifier = Modifier.fillMaxSize())
        }
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xBB000000), Color(0x55000000)))))
        Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(cat.emoji, fontSize = 20.sp)
            Spacer(Modifier.width(8.dp))
            Text(cat.name, color = Color.White, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}

// ── Artist card with staggered spring pop-in ────────────────────────────────

@Composable
private fun ArtistCategoryCard(artist: Artist, index: Int, onClick: () -> Unit) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 55L)
        anim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
            .graphicsLayer { scaleX = anim.value; scaleY = anim.value; alpha = anim.value }
            .clickable(onClick = onClick)
    ) {
        Box(
            Modifier.size(70.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(Crimson, DeepRed))),
            contentAlignment = Alignment.Center
        ) {
            if (artist.avatarUrl != null) {
                CoverArt(artist.avatarUrl, size = Dp.Unspecified, corner = 35.dp, modifier = Modifier.fillMaxSize())
            } else {
                Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
        if (artist.isVerified == true) {
            Icon(Icons.Filled.CheckCircle, null, tint = Crimson,
                modifier = Modifier.size(13.dp).offset(y = (-7).dp))
        } else {
            Spacer(Modifier.height(4.dp))
        }
        Text(
            artist.name ?: "", color = TextMain,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

// ── Album card with "ALBUM" badge + staggered entrance ──────────────────────

@Composable
private fun AlbumCard(album: Playlist, index: Int, onClick: () -> Unit) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 60L)
        anim.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
    }
    Column(
        Modifier.width(155.dp)
            .graphicsLayer { scaleX = 0.85f + anim.value * 0.15f; scaleY = scaleX; alpha = anim.value }
            .clickable(onClick = onClick)
    ) {
        Box(Modifier.size(155.dp)) {
            CoverArt(album.artworkUrl, 155.dp, corner = 20.dp)
            Box(
                Modifier.align(Alignment.TopStart).padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Crimson)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text("ALBUM", color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(album.name ?: "Album", color = TextMain,
            style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(album.user?.name ?: "", color = TextMuted,
            style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${album.trackCount ?: 0} tracks", color = TextMuted.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun LoadingBlock() {
    // Shimmer skeleton that mimics the real home layout
    Column(Modifier.fillMaxWidth()) {
        // Banner skeleton
        ShimmerBox(Modifier.fillMaxWidth().height(190.dp).padding(top = 4.dp), corner = 26.dp)
        Spacer(Modifier.height(28.dp))
        // Section title skeleton
        ShimmerBox(Modifier.width(160.dp).height(18.dp), corner = 9.dp)
        Spacer(Modifier.height(14.dp))
        // Horizontal cards row skeleton
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) { ShimmerBox(Modifier.size(130.dp), corner = 18.dp) }
        }
        Spacer(Modifier.height(28.dp))
        ShimmerBox(Modifier.width(130.dp).height(18.dp), corner = 9.dp)
        Spacer(Modifier.height(14.dp))
        // Track rows skeleton
        repeat(6) {
            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                ShimmerBox(Modifier.size(56.dp), corner = 14.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    ShimmerBox(Modifier.fillMaxWidth(0.65f).height(13.dp), corner = 6.dp)
                    Spacer(Modifier.height(6.dp))
                    ShimmerBox(Modifier.fillMaxWidth(0.4f).height(11.dp), corner = 5.dp)
                }
            }
        }
    }
}
