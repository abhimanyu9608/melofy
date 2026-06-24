package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crimson.music.player.PlaybackState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.theme.*

@Composable
fun CarModeScreen(
    state: PlaybackState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onExit: () -> Unit
) {
    val track = state.current
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // Soft background glow
        Box(
            Modifier.fillMaxWidth().height(300.dp).align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Crimson.copy(alpha = 0.15f), Color.Transparent)))
        )

        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Exit button
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(CardBg2)
                        .clickable(onClick = onExit).padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.DirectionsCar, null, tint = Crimson, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Exit Car Mode", color = TextMain, style = MaterialTheme.typography.bodySmall)
                }
                if (state.isShuffled) Icon(Icons.Filled.Shuffle, null, tint = Crimson, modifier = Modifier.size(24.dp))
                if (state.isLooping) Icon(Icons.Filled.RepeatOne, null, tint = Crimson, modifier = Modifier.size(24.dp))
            }

            // Artwork
            Box(Modifier.size(180.dp).clip(RoundedCornerShape(24.dp))) {
                CoverArt(track?.artworkUrl, size = androidx.compose.ui.unit.Dp.Unspecified, corner = 24.dp,
                    modifier = Modifier.fillMaxSize())
            }

            // Track info
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    track?.title ?: "Nothing playing",
                    color = TextMain,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    track?.artistName ?: "—",
                    color = Rose,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }

            // Controls
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CarButton(Icons.Filled.SkipPrevious, "Prev", 72.dp, onPrev)
                Box(
                    Modifier.size(96.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Crimson, Rose)))
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        "Play", tint = Color(0xFF2A0508), modifier = Modifier.size(52.dp)
                    )
                }
                CarButton(Icons.Filled.SkipNext, "Next", 72.dp, onNext)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CarButton(icon: ImageVector, label: String, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).background(CardBg2).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = TextMain, modifier = Modifier.size(size * 0.55f))
    }
}
