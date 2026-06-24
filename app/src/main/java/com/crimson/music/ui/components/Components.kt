package com.crimson.music.ui.components

import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.crimson.music.data.Track
import com.crimson.music.ui.theme.*

/** Animated shimmer placeholder — use wherever content is still loading. */
@Composable
fun ShimmerBox(modifier: Modifier = Modifier, corner: Dp = 12.dp) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerT"
    )
    Box(
        modifier.clip(RoundedCornerShape(corner)).drawBehind {
            val brush = Brush.linearGradient(
                colors = listOf(CardBg, CardBg2, CardBg),
                start = Offset(translate * size.width - 200f, 0f),
                end   = Offset(translate * size.width + 200f, size.height)
            )
            drawRect(brush)
        }
    )
}

/** Album artwork with shimmer-while-loading and graceful crimson placeholder. */
@Composable
fun CoverArt(url: String?, size: Dp, corner: Dp = 16.dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(corner)
    Box(
        modifier
            .then(if (size == Dp.Unspecified) Modifier.fillMaxSize() else Modifier.size(size))
            .clip(shape)
            .background(Brush.linearGradient(listOf(Crimson, DeepRed, Bg2))),
        contentAlignment = Alignment.Center
    ) {
        if (url.isNullOrBlank()) {
            Icon(Icons.Filled.MusicNote, null, tint = Color(0x55FFFFFF), modifier = Modifier.size(40.dp))
        } else {
            // Shimmer shows while image is downloading; crossfade when it arrives
            ShimmerBox(Modifier.fillMaxSize(), corner = corner)
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(400)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** Animated 3-bar equalizer shown on the currently playing track. */
@Composable
fun Equalizer(color: Color = Rose, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "eq")
    val heights = (0..2).map { i ->
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, delayMillis = i * 150, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        )
    }
    Row(
        modifier.height(16.dp).width(18.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        heights.forEach { h ->
            Box(
                Modifier.weight(1f).fillMaxHeight(h.value)
                    .clip(RoundedCornerShape(1.dp)).background(color)
            )
        }
    }
}

/** A single track row used across Home, Playlist, Artist, Search. */
@Composable
fun TrackRow(track: Track, isCurrent: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverArt(track.artworkUrl, 56.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                track.title ?: "Untitled",
                color = if (isCurrent) Crimson else TextMain,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                track.artistName,
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(10.dp))
        if (isCurrent) Equalizer()
        else Text(track.durationText, color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}
