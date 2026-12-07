package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun SplashScreen(
    durationSeconds: Float,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val logoScale = remember { Animatable(0.28f) }
    val logoAlpha = remember { Animatable(0f) }
    val latestOnFinished by rememberUpdatedState(onFinished)
    val initialDuration = remember { durationSeconds.coerceIn(3.0f, 6.0f) }
    var finishDispatched by remember { mutableStateOf(false) }

    LaunchedEffect(initialDuration) {
        val totalMs = (initialDuration * 1000f).roundToLong().coerceIn(3000L, 6000L)
        val fadeInMs = (totalMs * 0.16f).roundToInt().coerceIn(400, 960)
        val overshootMs = (totalMs * 0.22f).roundToInt().coerceIn(550, 1320)
        val settleStiffness = when {
            initialDuration <= 3.5f -> Spring.StiffnessLow
            initialDuration <= 4.5f -> 145f
            initialDuration <= 5.5f -> 110f
            else -> 82f
        }

        val startFrameNs = withFrameNanos { it }

        // Appear & bounce with gentle overshoot scaled by selected logo animation duration
        val fadeInJob = launch {
            logoAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = fadeInMs, easing = FastOutSlowInEasing),
            )
        }
        val overshootJob = launch {
            logoScale.animateTo(
                targetValue = 1.13f,
                animationSpec = tween(durationMillis = overshootMs, easing = FastOutSlowInEasing),
            )
            logoScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = settleStiffness,
                ),
            )
        }
        fadeInJob.join()
        overshootJob.join()

        val afterBounceNs = withFrameNanos { it }
        val bounceElapsedMs = ((afterBounceNs - startFrameNs) / 1_000_000L).coerceAtLeast(0L)
        val remainingHoldMs = (totalMs - bounceElapsedMs).coerceAtLeast(250L)
        delay(remainingHoldMs)

        // Trigger the parent crossfade while the logo is still visible so fade-out and destination fade-in overlap smoothly
        if (isActive && !finishDispatched) {
            finishDispatched = true
            latestOnFinished()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.kosku_logo_original),
            contentDescription = "KosKu Finance Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(180.dp)
                .graphicsLayer {
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                    alpha = logoAlpha.value
                }
                .testTag("splash_logo"),
        )
    }
}
