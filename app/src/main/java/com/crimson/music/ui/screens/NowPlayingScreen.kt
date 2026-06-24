package com.crimson.music.ui.screens

import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crimson.music.data.Artist
import com.crimson.music.player.PlaybackState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.theme.*
import kotlin.math.abs
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    state: PlaybackState,
    onClose: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleLoop: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleFavourite: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSleepTimer: (Int) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onQueueClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onArtistClick: (Artist) -> Unit,
    onCarModeClick: () -> Unit
) {
    val track = state.current
    val context = LocalContext.current

    val rotation = remember { Animatable(0f) }
    LaunchedEffect(state.isPlaying) {
        if (state.isPlaying) {
            rotation.animateTo(rotation.value + 36000f,
                infiniteRepeatable(tween(100000, easing = LinearEasing)))
        } else rotation.stop()
    }

    val infinite = rememberInfiniteTransition(label = "np")
    val glow by infinite.animateFloat(0.4f, 0.85f,
        infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
    val scale by infinite.animateFloat(0.97f, 1.03f,
        infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "sc")

    var showMenu by remember { mutableStateOf(false) }
    var showSpeedPicker by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Box(Modifier.size(400.dp).align(Alignment.TopCenter).offset(y = 80.dp).blur(90.dp)
            .background(Brush.radialGradient(listOf(Crimson.copy(alpha = glow), Color.Transparent)), CircleShape))

        Column(Modifier.fillMaxSize().padding(horizontal = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))

            // Top bar
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x1AFFFFFF)).clickable(onClick = onClose),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.KeyboardArrowDown, "Close", tint = TextMain, modifier = Modifier.size(22.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NOW PLAYING", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                }
                Box {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0x1AFFFFFF)).clickable { showMenu = true },
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MoreVert, null, tint = TextMain, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(CardBg2)) {
                        DropdownMenuItem(text = { Text("Share Song", color = TextMain) },
                            leadingIcon = { Icon(Icons.Filled.Share, null, tint = Rose) },
                            onClick = {
                                showMenu = false
                                track?.let {
                                    val i = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "🎵 ${it.title} by ${it.artistName} on CrimsonMusic (Audius)")
                                    }
                                    context.startActivity(Intent.createChooser(i, "Share via"))
                                }
                            })
                        DropdownMenuItem(text = { Text("Add to Playlist", color = TextMain) },
                            leadingIcon = { Icon(Icons.Filled.PlaylistAdd, null, tint = Rose) },
                            onClick = { showMenu = false })
                        DropdownMenuItem(
                            text = { Text(if (state.isFavourite) "Remove Favourite" else "Add to Favourites", color = TextMain) },
                            leadingIcon = { Icon(Icons.Filled.Favorite, null, tint = if (state.isFavourite) Crimson else TextMuted) },
                            onClick = { showMenu = false; onToggleFavourite() })
                        DropdownMenuItem(text = { Text("Car Mode", color = TextMain) },
                            leadingIcon = { Icon(Icons.Filled.DirectionsCar, null, tint = Rose) },
                            onClick = { showMenu = false; onCarModeClick() })
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // Spinning vinyl
            Box(contentAlignment = Alignment.Center) {
                Box(Modifier.size(280.dp).scale(if (state.isPlaying) scale else 1f).blur(20.dp)
                    .background(Brush.radialGradient(listOf(Crimson.copy(alpha = 0.5f), Color.Transparent)), CircleShape))
                VinylGrooves(Modifier.size(268.dp).rotate(rotation.value % 360f))
                Box(Modifier.size(220.dp).rotate(rotation.value % 360f).clip(CircleShape)) {
                    CoverArt(track?.artworkUrl, size = androidx.compose.ui.unit.Dp.Unspecified,
                        corner = 110.dp, modifier = Modifier.fillMaxSize())
                }
                Box(Modifier.size(18.dp).clip(CircleShape).background(Bg))
            }

            Spacer(Modifier.height(24.dp))

            // Title + fav
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(track?.title ?: "Nothing playing", color = TextMain,
                        style = MaterialTheme.typography.headlineMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track?.artistName ?: "—", color = Rose,
                        style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { track?.user?.let { onArtistClick(it) } })
                }
                IconButton(onClick = onToggleFavourite) {
                    Icon(if (state.isFavourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Fav", tint = if (state.isFavourite) Crimson else TextMuted, modifier = Modifier.size(28.dp))
                }
            }

            Spacer(Modifier.height(18.dp))

            // Waveform
            val progress = if (state.durationMs > 0) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
            InteractiveWaveform(progress, Modifier.fillMaxWidth().height(48.dp)) { frac ->
                onSeek((frac * state.durationMs).toLong())
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), Arrangement.SpaceBetween) {
                Text(fmtMs(state.positionMs), color = TextMuted, style = MaterialTheme.typography.bodySmall)
                Text(fmtMs(state.durationMs), color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(16.dp))

            // Main controls
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(Icons.Filled.Shuffle, "Shuffle",
                        tint = if (state.isShuffled) Crimson else TextMuted, modifier = Modifier.size(26.dp))
                }
                IconButton(onClick = onPrev) {
                    Icon(Icons.Filled.SkipPrevious, "Prev", tint = TextMain, modifier = Modifier.size(42.dp))
                }
                Box(Modifier.size(70.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Crimson, Rose))).clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center) {
                    Icon(if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        "Play", tint = Color(0xFF2A0508), modifier = Modifier.size(34.dp))
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Filled.SkipNext, "Next", tint = TextMain, modifier = Modifier.size(42.dp))
                }
                IconButton(onClick = onToggleLoop) {
                    Icon(if (state.isLooping) Icons.Filled.RepeatOne else Icons.Filled.Repeat, "Loop",
                        tint = if (state.isLooping) Crimson else TextMuted, modifier = Modifier.size(26.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // Extra controls row
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x0DFFFFFF)).padding(horizontal = 8.dp, vertical = 6.dp),
                Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                ExtraButton(Icons.Filled.QueueMusic, "Queue", onClick = onQueueClick)
                ExtraButton(Icons.Filled.ChatBubbleOutline, "Comments", onClick = onCommentsClick)
                Box {
                    ExtraButton(Icons.Filled.Speed, "${state.speed}x") { showSpeedPicker = true }
                    DropdownMenu(expanded = showSpeedPicker, onDismissRequest = { showSpeedPicker = false },
                        modifier = Modifier.background(CardBg2)) {
                        listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f).forEach { sp ->
                            DropdownMenuItem(
                                text = { Text("${sp}x", color = if (state.speed == sp) Crimson else TextMain) },
                                onClick = { onSpeedChange(sp); showSpeedPicker = false }
                            )
                        }
                    }
                }
                Box {
                    val sleepActive = state.sleepTimerRemainMs > 0
                    ExtraButton(
                        Icons.Filled.Bedtime,
                        if (sleepActive) fmtMs(state.sleepTimerRemainMs) else "Sleep",
                        tint = if (sleepActive) Crimson else TextMuted
                    ) { showSleepDialog = true }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Footer
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x0AFFFFFF)).padding(14.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.GraphicEq, null, tint = Rose, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.loadingStream) "Buffering…" else "Streaming via Audius",
                        color = Rose, style = MaterialTheme.typography.bodySmall)
                }
                Text("${state.index + 1} / ${state.queue.size}",
                    color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Sleep timer dialog
        if (showSleepDialog) {
            AlertDialog(
                onDismissRequest = { showSleepDialog = false },
                containerColor = CardBg2,
                title = { Text("Sleep Timer", color = TextMain) },
                text = {
                    Column {
                        if (state.sleepTimerRemainMs > 0) {
                            Text("Active: ${fmtMs(state.sleepTimerRemainMs)} remaining", color = Crimson,
                                style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 12.dp))
                        }
                        listOf(15, 30, 45, 60).forEach { min ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .clickable { onSleepTimer(min); showSleepDialog = false }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Bedtime, null, tint = Rose, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("$min minutes", color = TextMain)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    if (state.sleepTimerRemainMs > 0) {
                        TextButton(onClick = { onCancelSleepTimer(); showSleepDialog = false }) {
                            Text("Cancel Timer", color = Crimson)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun ExtraButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String,
    tint: androidx.compose.ui.graphics.Color = TextMuted, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 4.dp)) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, color = tint, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
    }
}

@Composable
private fun VinylGrooves(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val maxR = size.minDimension / 2
        drawCircle(brush = Brush.linearGradient(listOf(Color(0xFF3D1A1E), Color(0xFF1A0A0D))), radius = maxR, center = c)
        for (i in 1..8) drawCircle(color = Color(0xFF30171B), radius = maxR * (0.45f + i * 0.06f), center = c, style = Stroke(1.5f))
    }
}

@Composable
private fun InteractiveWaveform(progress: Float, modifier: Modifier, onSeek: (Float) -> Unit) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val display = drag ?: progress
    val bars = 46
    Canvas(modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown(requireUnconsumed = false)
                drag = (down.position.x / size.width).coerceIn(0f, 1f)
                do {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull() ?: break
                    if (ch.pressed) { ch.consume(); drag = (ch.position.x / size.width).coerceIn(0f, 1f) }
                } while (ev.changes.any { it.pressed })
                drag?.let { onSeek(it) }
                drag = null
            }
        }
    }) {
        val gap = 3f
        val bw = (size.width - gap * (bars - 1)) / bars
        val played = (display * bars).toInt()
        for (k in 0 until bars) {
            val norm = 0.22f + abs(sin(k * 0.75 + 0.5)).toFloat() * 0.78f
            val h = size.height * norm
            val x = k * (bw + gap)
            val col = if (k < played) Crimson else if (k == played) Rose else Color(0xFF30171B)
            drawRoundRect(col, Offset(x, (size.height - h) / 2), Size(bw, h), CornerRadius(bw / 2))
        }
        drawCircle(Rose, 6f, Offset(display * size.width, size.height / 2))
    }
}

private fun fmtMs(ms: Long): String {
    if (ms <= 0) return "0:00"
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}
