package com.crimson.music.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crimson.music.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(onComplete: () -> Unit) {
    val logoScale = remember { Animatable(0f) }
    val logoAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val tagAlpha = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    val infinite = rememberInfiniteTransition(label = "splash")
    val pulse by infinite.animateFloat(
        initialValue = 0.65f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val ringScale by infinite.animateFloat(
        initialValue = 1f, targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ring"
    )
    // Animated bar heights for the waveform in the logo
    val barAnim by infinite.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bars"
    )

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        launch { logoAlpha.animateTo(1f, tween(350)) }
        delay(450)
        titleAlpha.animateTo(1f, tween(500))
        delay(180)
        tagAlpha.animateTo(1f, tween(450))
        delay(1400)
        screenAlpha.animateTo(0f, tween(600))
        onComplete()
    }

    Box(
        Modifier.fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(Bg),
        contentAlignment = Alignment.Center
    ) {
        // Ambient glow
        Box(
            Modifier.size(360.dp).blur(90.dp)
                .background(
                    Brush.radialGradient(listOf(Crimson.copy(alpha = 0.35f * pulse), Color.Transparent)),
                    CircleShape
                )
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Logo circle with animated waveform
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(108.dp).scale(ringScale).blur(12.dp)
                        .background(
                            Brush.radialGradient(listOf(Rose.copy(alpha = 0.5f), Color.Transparent)),
                            CircleShape
                        )
                )
                Box(
                    Modifier
                        .size(96.dp)
                        .scale(logoScale.value)
                        .graphicsLayer { alpha = logoAlpha.value }
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Crimson, DeepRed))),
                    contentAlignment = Alignment.Center
                ) {
                    // Animated waveform bars
                    val barHeights = listOf(0.35f + barAnim * 0.2f, 0.6f + barAnim * 0.15f, 1f - barAnim * 0.1f, 0.6f - barAnim * 0.15f, 0.35f + barAnim * 0.2f)
                    Canvas(Modifier.size(52.dp, 40.dp)) {
                        val barW = size.width / 8.5f
                        val gap = barW * 0.65f
                        val totalW = 5 * barW + 4 * gap
                        val startX = (size.width - totalW) / 2f
                        val r = CornerRadius(barW / 2f)
                        barHeights.forEachIndexed { i, h ->
                            val bh = size.height * h
                            val bx = startX + i * (barW + gap)
                            val by = (size.height - bh) / 2f
                            drawRoundRect(Color.White, topLeft = Offset(bx, by), size = Size(barW, bh), cornerRadius = r)
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // App name
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "MELO",
                    color = TextMain,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        fontSize = 36.sp
                    ),
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
                )
                Text(
                    "FY",
                    color = Crimson,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        fontSize = 36.sp
                    ),
                    modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
                )
            }
            Text(
                "Stream · Discover · Vibe",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 2.sp),
                modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }.padding(top = 4.dp)
            )

            Spacer(Modifier.height(52.dp))

            Text(
                "Powered by Cipherabhi",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.graphicsLayer { alpha = tagAlpha.value }
            )
        }
    }
}
