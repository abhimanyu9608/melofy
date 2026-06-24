package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.crimson.music.player.PlaybackState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.components.Equalizer
import com.crimson.music.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(state: PlaybackState, onDismiss: () -> Unit, onTrackClick: (Int) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardBg,
        dragHandle = {
            Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(40.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(TextMuted.copy(alpha = 0.4f)))
            }
        }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Queue", color = TextMain, style = MaterialTheme.typography.titleLarge)
                Text("${state.queue.size} songs", color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(CardBg2).clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, "Close", tint = TextMuted, modifier = Modifier.size(18.dp))
            }
        }

        LazyColumn(contentPadding = PaddingValues(bottom = 40.dp)) {
            itemsIndexed(state.queue) { i, track ->
                val isCurrent = track.id == state.current?.id
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (isCurrent) Crimson.copy(alpha = 0.08f) else Color.Transparent)
                        .clickable { onTrackClick(i) }
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverArt(track.artworkUrl, 48.dp, corner = 10.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            track.title ?: "Untitled",
                            color = if (isCurrent) Crimson else TextMain,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(track.artistName, color = TextMuted, style = MaterialTheme.typography.bodySmall,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (isCurrent) {
                        Equalizer(color = Crimson)
                    } else {
                        Text(track.durationText, color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.DragHandle, null, tint = TextMuted.copy(alpha = 0.4f), modifier = Modifier.size(20.dp))
                }
                HorizontalDivider(color = Line, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 20.dp))
            }
        }
    }
}
