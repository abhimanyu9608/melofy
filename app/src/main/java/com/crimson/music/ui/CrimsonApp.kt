package com.crimson.music.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crimson.music.data.Artist
import com.crimson.music.player.PlaybackState
import com.crimson.music.player.PlayerViewModel
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.screens.*
import com.crimson.music.ui.theme.*

enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Filled.Home),
    Search("Search", Icons.Filled.Search),
    Library("Library", Icons.Filled.LibraryMusic),
    Profile("Profile", Icons.Filled.Person)
}

// Sealed nav state so AnimatedContent can drive direction-aware transitions
private sealed class NavScreen(val level: Int) {
    object Home     : NavScreen(1)
    object Search   : NavScreen(1)
    object Library  : NavScreen(1)
    object Profile  : NavScreen(1)
    object Playlist : NavScreen(2)
    object Category : NavScreen(2)
    object Artist   : NavScreen(2)
}

@Composable
fun CrimsonApp(content: ContentViewModel, player: PlayerViewModel) {
    val homeState       by content.home.collectAsState()
    val undergroundState by content.underground.collectAsState()
    val searchState     by content.search.collectAsState()
    val playlistState   by content.playlist.collectAsState()
    val categoryState   by content.category.collectAsState()
    val artistState     by content.artist.collectAsState()
    val commentsState   by content.comments.collectAsState()
    val timeFilter      by content.homeTimeFilter.collectAsState()
    val playback        by player.state.collectAsState()
    val favouriteTracks by player.favouriteTracks.collectAsState()
    val recentTracks    by player.recentTracks.collectAsState()

    var tab          by remember { mutableStateOf(Tab.Home) }
    var showPlaylist by remember { mutableStateOf(false) }
    var showCategory by remember { mutableStateOf(false) }
    var showArtist   by remember { mutableStateOf<Artist?>(null) }
    var showPlayer   by remember { mutableStateOf(false) }
    var showQueue    by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var showCarMode  by remember { mutableStateOf(false) }

    val openTrack: (List<com.crimson.music.data.Track>, Int) -> Unit = { list, i ->
        player.playQueue(list, i)
        showPlayer = true
    }

    // Derive a single nav state for transition logic
    val navScreen: NavScreen = when {
        showArtist != null -> NavScreen.Artist
        showPlaylist       -> NavScreen.Playlist
        showCategory       -> NavScreen.Category
        tab == Tab.Home    -> NavScreen.Home
        tab == Tab.Search  -> NavScreen.Search
        tab == Tab.Library -> NavScreen.Library
        else               -> NavScreen.Profile
    }

    Box(Modifier.fillMaxSize().background(Bg)) {

        // ── Main content with direction-aware transitions ────────────────────
        AnimatedContent(
            targetState = navScreen,
            transitionSpec = {
                val entering = targetState.level
                val leaving  = initialState.level
                when {
                    // Push deeper (tab → Artist/Playlist/Category)
                    entering > leaving ->
                        (slideInHorizontally(tween(300)) { it } + fadeIn(tween(250)))
                            .togetherWith(slideOutHorizontally(tween(300)) { -it / 3 } + fadeOut(tween(200)))
                    // Pop back (Artist/Playlist/Category → tab)
                    entering < leaving ->
                        (slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(250)))
                            .togetherWith(slideOutHorizontally(tween(300)) { it } + fadeOut(tween(200)))
                    // Same level — tab switch (gentle fade + vertical drift)
                    else ->
                        (fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 16 })
                            .togetherWith(fadeOut(tween(200)))
                }
            },
            modifier = Modifier.fillMaxSize(),
            label = "mainNav"
        ) { screen ->
            when (screen) {
                NavScreen.Artist   -> ArtistScreen(
                    state = artistState, currentId = playback.current?.id,
                    onBack = { showArtist = null }, onTrackClick = openTrack
                )
                NavScreen.Playlist -> PlaylistScreen(playlistState, playback.current?.id, openTrack)
                NavScreen.Category -> CategoryScreen(
                    state = categoryState, currentId = playback.current?.id,
                    onBack = { showCategory = false }, onTrackClick = openTrack
                )
                NavScreen.Home -> HomeScreen(
                    state = homeState, undergroundState = undergroundState,
                    currentId = playback.current?.id, timeFilter = timeFilter,
                    onTrackClick = openTrack,
                    onPlaylistClick = { content.openPlaylist(it); showPlaylist = true },
                    onCategoryClick = { content.openCategory(it); showCategory = true },
                    onArtistClick   = { artist -> content.openArtist(artist); showArtist = artist },
                    onTimeFilterChange = { content.setTimeFilter(it) }
                )
                NavScreen.Search -> SearchScreen(
                    state = searchState, currentId = playback.current?.id,
                    onQuery = content::onSearchQuery,
                    onModeChange = content::setSearchMode,
                    onTrackClick = openTrack,
                    onArtistClick = { artist -> content.openArtist(artist); showArtist = artist }
                )
                NavScreen.Library -> LibraryScreen(homeState) { content.openPlaylist(it); showPlaylist = true }
                NavScreen.Profile -> ProfileScreen(
                    favTracks = favouriteTracks, recentTracks = recentTracks,
                    currentId = playback.current?.id, onTrackClick = openTrack
                )
            }
        }

        // ── Mini player + bottom nav ─────────────────────────────────────────
        Column(Modifier.align(Alignment.BottomCenter)) {
            AnimatedVisibility(
                visible = playback.current != null,
                enter = slideInVertically(tween(300)) { it } + fadeIn(tween(250)),
                exit  = slideOutVertically(tween(250)) { it } + fadeOut(tween(200))
            ) {
                MiniPlayer(playback, onTap = { showPlayer = true }, onToggle = player::togglePlayPause)
            }
            BottomNav(tab) { selected ->
                tab = selected; showPlaylist = false; showCategory = false; showArtist = null
            }
        }

        // ── Now Playing — slides up from bottom ──────────────────────────────
        AnimatedVisibility(
            visible = showPlayer && !showCarMode,
            enter = slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(300)),
            exit  = slideOutVertically(tween(320, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(250))
        ) {
            NowPlayingScreen(
                state = playback,
                onClose = { showPlayer = false },
                onPlayPause = player::togglePlayPause,
                onNext = player::next,
                onPrev = player::previous,
                onSeek = player::seekTo,
                onToggleLoop = player::toggleLoop,
                onToggleShuffle = player::toggleShuffle,
                onToggleFavourite = player::toggleFavourite,
                onSpeedChange = player::setSpeed,
                onSleepTimer = player::setSleepTimer,
                onCancelSleepTimer = player::cancelSleepTimer,
                onQueueClick = { showQueue = true },
                onCommentsClick = {
                    playback.current?.id?.let { content.loadComments(it) }
                    showComments = true
                },
                onArtistClick = { artist -> content.openArtist(artist); showArtist = artist; showPlayer = false },
                onCarModeClick = { showCarMode = true; showPlayer = false }
            )
        }

        // ── Car mode — slides up over everything ─────────────────────────────
        AnimatedVisibility(
            visible = showCarMode,
            enter = slideInVertically(tween(350, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(300)),
            exit  = slideOutVertically(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(250))
        ) {
            CarModeScreen(
                state = playback, onPlayPause = player::togglePlayPause,
                onNext = player::next, onPrev = player::previous,
                onExit = { showCarMode = false }
            )
        }

        // ── Queue & Comments sheets ──────────────────────────────────────────
        if (showQueue) {
            QueueSheet(state = playback, onDismiss = { showQueue = false },
                onTrackClick = { i -> player.jumpToQueueIndex(i); showQueue = false })
        }
        if (showComments) {
            CommentsSheet(state = commentsState, onDismiss = { showComments = false })
        }
    }
}

@Composable
private fun MiniPlayer(state: PlaybackState, onTap: () -> Unit, onToggle: () -> Unit) {
    val t = state.current ?: return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(CardBg2, Color(0xFF2E0E14))))
            .clickable(onClick = onTap).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverArt(t.artworkUrl, 44.dp, corner = 12.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(t.title ?: "", color = TextMain, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(t.artistName, color = TextMuted, style = MaterialTheme.typography.bodySmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            "Play", tint = Crimson, modifier = Modifier.size(30.dp).clickable(onClick = onToggle)
        )
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Filled.SkipNext, "Next", tint = TextMuted,
            modifier = Modifier.size(24.dp).clickable { })
    }
}

@Composable
private fun BottomNav(current: Tab, onSelect: (Tab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Bg.copy(alpha = 0.97f)).padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Tab.entries.forEach { t ->
            val selected = t == current
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(t) }.padding(horizontal = 12.dp)
            ) {
                Icon(t.icon, t.label, tint = if (selected) Crimson else TextMuted,
                    modifier = Modifier.size(24.dp))
                Spacer(Modifier.height(4.dp))
                Text(t.label, color = if (selected) Crimson else TextMuted,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
