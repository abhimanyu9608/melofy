package com.crimson.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.crimson.music.ui.CommentsUiState
import com.crimson.music.ui.components.CoverArt
import com.crimson.music.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsSheet(state: CommentsUiState, onDismiss: () -> Unit) {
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
        Text(
            "Comments", color = TextMain, style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp)
        )

        when {
            state.loading -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Crimson, modifier = Modifier.size(28.dp))
            }
            state.comments.isEmpty() -> Box(
                Modifier.fillMaxWidth().height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ChatBubbleOutline, null, tint = TextMuted, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No comments yet", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            else -> LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 40.dp)) {
                items(state.comments) { comment ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier.size(36.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Crimson, DeepRed))),
                            contentAlignment = Alignment.Center
                        ) {
                            CoverArt(comment.user?.avatarUrl, size = androidx.compose.ui.unit.Dp.Unspecified,
                                corner = 18.dp, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                comment.user?.name ?: "Listener",
                                color = Crimson, style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                comment.message ?: "",
                                color = TextMain, style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    HorizontalDivider(color = Line, thickness = 0.5.dp)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}
