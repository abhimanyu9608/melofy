package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import com.crimson.music.data.Track
import com.crimson.music.ui.CategoryUiState
import com.crimson.music.ui.components.TrackRow
import com.crimson.music.ui.theme.*

@Composable
fun CategoryScreen(
    state: CategoryUiState,
    currentId: String?,
    onBack: () -> Unit,
    onTrackClick: (List<Track>, Int) -> Unit
) {
    val cat = state.category
    val c1 = Color(cat?.gradientStart ?: 0xFFFF2D4A)
    val c2 = Color(cat?.gradientEnd ?: 0xFFB81D3A)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 160.dp)
    ) {
        item {
            Box(
                Modifier.fillMaxWidth().height(200.dp)
                    .background(Brush.verticalGradient(listOf(c1, c2, Bg)))
            ) {
                Box(
                    Modifier.fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Bg)))
                )
                Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                    Text(
                        cat?.emoji ?: "", style = MaterialTheme.typography.headlineLarge,
                        color = TextMain
                    )
                    Text(
                        cat?.name ?: "Category", color = TextMain,
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        "${state.tracks.size} tracks", color = TextMain.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    Icons.Filled.ArrowBack, "Back", tint = TextMain,
                    modifier = Modifier.padding(16.dp).size(28.dp)
                        .align(Alignment.TopStart).clickable(onClick = onBack)
                )
            }
        }

        if (state.loading) {
            item { LoadingBlock() }
        } else {
            itemsIndexed(state.tracks) { i, track ->
                Box(Modifier.padding(horizontal = 20.dp)) {
                    TrackRow(track, track.id == currentId) { onTrackClick(state.tracks, i) }
                }
            }
        }
    }
}
