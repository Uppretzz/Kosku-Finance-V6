package com.example.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.repository.CelebrationEvent
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startXFrac: Float,
    val startYFrac: Float,
    val vxFrac: Float,
    val vyFrac: Float,
    val gravityFrac: Float,
    val sizeDp: Float,
    val aspect: Float,
    val kind: Int, // 0 = ribbon, 1 = square, 2 = coin dot
    val flutterAmp: Float,
    val flutterFreq: Float,
    val phase: Float,
    val rotationSpeedDeg: Float,
    val initialAngleDeg: Float,
    val color: Color,
)

private val CONFETTI_PALETTE = listOf(
    Color(0xFFFFC107),
    Color(0xFF2ED573),
    Color(0xFF1E90FF),
    Color(0xFFFF6B81),
    Color(0xFFA29BFE),
    Color(0xFFFF9F43),
    Color(0xFF00D2D3),
)

@Composable
fun CelebrationOverlay(
    event: CelebrationEvent,
    confettiEnabled: Boolean,
    confettiIntensity: Float,
    animationsEnabled: Boolean,
    onDismiss: () -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current

    var mounted by remember(event) { mutableStateOf(visible) }
    if (visible) mounted = true
    var localCloseRequested by remember(event) { mutableStateOf(false) }
    var isExiting by remember(event) { mutableStateOf(false) }

    val popScale = remember(event) { Animatable(if (visible && animationsEnabled) 0.90f else 1f) }
    val cardAlpha = remember(event) { Animatable(if (visible && !animationsEnabled) 1f else 0f) }
    val scrimAnim = remember(event) { Animatable(if (visible && !animationsEnabled) 1f else 0f) }
    val confettiProgress = remember(event) { Animatable(0f) }

    fun requestDismiss() {
        if (isExiting || localCloseRequested) return
        localCloseRequested = true
    }

    LaunchedEffect(event, visible, localCloseRequested, animationsEnabled) {
        val shouldShow = visible && !localCloseRequested
        if (shouldShow) {
            isExiting = false
            if (animationsEnabled) {
                popScale.snapTo(0.90f)
                cardAlpha.snapTo(0f)
                scrimAnim.snapTo(0f)
                coroutineScope {
                    launch { scrimAnim.animateTo(1f, tween(durationMillis = 220)) }
                    launch { cardAlpha.animateTo(1f, tween(durationMillis = 190)) }
                    launch {
                        popScale.animateTo(
                            targetValue = 1.00f,
                            initialVelocity = 3.2f,
                            animationSpec = spring(dampingRatio = 0.58f, stiffness = 420f),
                        )
                    }
                }
            } else {
                scrimAnim.snapTo(1f)
                cardAlpha.snapTo(1f)
                popScale.snapTo(1f)
            }
        } else if (mounted) {
            isExiting = true
            if (animationsEnabled) {
                coroutineScope {
                    launch {
                        popScale.animateTo(
                            targetValue = 1.036f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 1150f),
                        )
                        popScale.animateTo(
                            targetValue = 0.85f,
                            animationSpec = tween(durationMillis = 185, easing = FastOutLinearInEasing),
                        )
                    }
                    launch {
                        delay(45L)
                        cardAlpha.animateTo(0f, tween(durationMillis = 180, easing = FastOutLinearInEasing))
                    }
                    launch {
                        delay(30L)
                        scrimAnim.animateTo(0f, tween(durationMillis = 195))
                    }
                }
            } else {
                scrimAnim.snapTo(0f)
                cardAlpha.snapTo(0f)
            }
            val initiatedInternally = localCloseRequested
            mounted = false
            isExiting = false
            localCloseRequested = false
            if (initiatedInternally) {
                onDismiss()
            }
            onExitFinished()
        }
    }

    LaunchedEffect(event, confettiEnabled, animationsEnabled) {
        if (confettiEnabled && animationsEnabled) {
            confettiProgress.snapTo(0f)
            confettiProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2900, easing = LinearEasing),
            )
        }
    }

    if (!mounted) return

    Dialog(
        onDismissRequest = { requestDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        ConfigureModalWindowBackdrop(
            scrimProgress = scrimAnim.value,
            blurIntensity = appearance.surfaceGlass.blurIntensity,
            glassEnabled = appearance.surfaceGlass.enabled,
        )
        BackHandler(enabled = !isExiting) {
            requestDismiss()
        }
        val scrimProgress = scrimAnim.value.coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (if (colors.isDark) 0.60f else 0.38f) * scrimProgress))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isExiting,
                    onClick = { requestDismiss() },
                )
                .imePadding()
                .testTag("celebration_dialog"),
            contentAlignment = Alignment.Center,
        ) {
            if (confettiEnabled && animationsEnabled) {
                ConfettiBurstCanvas(
                    eventKey = event,
                    intensity = confettiIntensity,
                    progress = confettiProgress.value,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            LiquidGlassLayer(
                config = appearance.surfaceGlass,
                isButtonLayer = false,
                isModalSurface = true,
                shape = RoundedCornerShape(30.dp),
                elevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 420.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                        alpha = cardAlpha.value.coerceIn(0f, 1f)
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val badgeShape = squircleShape(64.dp)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(badgeShape)
                            .background(colors.income.copy(alpha = 0.16f))
                            .border(1.2.dp, colors.income.copy(alpha = 0.45f), badgeShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = when (event) {
                                is CelebrationEvent.WishlistAchieved -> Icons.Rounded.EmojiEvents
                                is CelebrationEvent.BalanceMilestone -> Icons.AutoMirrored.Rounded.TrendingUp
                            },
                            contentDescription = null,
                            tint = colors.income,
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val titleText = when (event) {
                        is CelebrationEvent.WishlistAchieved -> strings.wishlistCelebrationTitle
                        is CelebrationEvent.BalanceMilestone -> strings.milestoneCelebrationTitle
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("celebration_title"),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val bodyText = when (event) {
                        is CelebrationEvent.WishlistAchieved ->
                            strings.wishlistCelebrationBody(event.goalName, Formatters.formatRupiah(event.targetAmount))
                        is CelebrationEvent.BalanceMilestone ->
                            strings.milestoneCelebrationBody(Formatters.formatRupiah(event.milestoneAmount))
                    }
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.secondaryBg.copy(alpha = if (colors.isDark) 0.72f else 0.78f))
                            .border(0.9.dp, colors.hairline, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (event) {
                                is CelebrationEvent.WishlistAchieved -> {
                                    CelebrationStatRow(
                                        label = strings.itemNameLabel,
                                        value = event.goalName,
                                        isMono = false,
                                    )
                                    HorizontalDivider(color = colors.hairline.copy(alpha = 0.6f))
                                    CelebrationStatRow(
                                        label = strings.targetPriceLabel,
                                        value = Formatters.formatRupiah(event.targetAmount),
                                        isMono = true,
                                    )
                                    CelebrationStatRow(
                                        label = strings.savedSuffix.replaceFirstChar { it.uppercase() },
                                        value = Formatters.formatRupiah(event.savedAmount),
                                        isMono = true,
                                        highlight = true,
                                    )
                                }

                                is CelebrationEvent.BalanceMilestone -> {
                                    CelebrationStatRow(
                                        label = strings.achievedMilestoneLabel,
                                        value = Formatters.formatRupiah(event.milestoneAmount),
                                        isMono = true,
                                        highlight = true,
                                    )
                                    HorizontalDivider(color = colors.hairline.copy(alpha = 0.6f))
                                    CelebrationStatRow(
                                        label = strings.currentTotalBalanceLabel,
                                        value = Formatters.formatRupiah(event.totalBalance),
                                        isMono = true,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    GlassButton(
                        onClick = onDismiss,
                        isPrimary = true,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 13.dp),
                        modifier = Modifier.widthIn(min = 180.dp, max = 240.dp),
                        testTag = "celebration_dismiss_button",
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.celebrationAckButton,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CelebrationStatRow(
    label: String,
    value: String,
    isMono: Boolean,
    highlight: Boolean = false,
) {
    val colors = LocalKosKuColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = if (highlight) MonoAmountTitle else if (isMono) MonoAmountBody else MaterialTheme.typography.titleMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = if (highlight) colors.income else colors.primaryText,
        )
    }
}

@Composable
private fun ConfettiBurstCanvas(
    eventKey: Any,
    intensity: Float,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val clampedIntensity = intensity.coerceIn(0.25f, 1.0f)
    val particleCount = remember(clampedIntensity) {
        (36 + clampedIntensity * 88f).toInt()
    }
    val particles = remember(eventKey, particleCount) {
        val rng = Random(eventKey.hashCode())
        List(particleCount) { idx ->
            ConfettiParticle(
                startXFrac = 0.5f + (rng.nextFloat() - 0.5f) * 0.42f,
                startYFrac = 0.08f + rng.nextFloat() * 0.20f,
                vxFrac = (rng.nextFloat() - 0.5f) * 0.95f,
                vyFrac = -0.35f - rng.nextFloat() * 0.48f,
                gravityFrac = 1.25f + rng.nextFloat() * 0.70f,
                sizeDp = 5.5f + rng.nextFloat() * 6.5f,
                aspect = 0.55f + rng.nextFloat() * 0.85f,
                kind = idx % 3,
                flutterAmp = 10f + rng.nextFloat() * 20f,
                flutterFreq = 7f + rng.nextFloat() * 9f,
                phase = rng.nextFloat() * 6.283f,
                rotationSpeedDeg = (rng.nextFloat() - 0.5f) * 760f,
                initialAngleDeg = rng.nextFloat() * 360f,
                color = CONFETTI_PALETTE[idx % CONFETTI_PALETTE.size],
            )
        }
    }

    Canvas(modifier = modifier) {
        if (progress <= 0f || progress >= 1f) return@Canvas
        val w = size.width
        val h = size.height
        val alpha = if (progress > 0.72f) {
            ((1f - progress) / 0.28f).coerceIn(0f, 1f)
        } else {
            1f
        }
        val drag = 1f - 0.24f * progress

        particles.forEach { p ->
            val t = progress
            val flutter = sin(t * p.flutterFreq + p.phase) * p.flutterAmp * density
            val x = (p.startXFrac + p.vxFrac * t * drag) * w + flutter
            val y = (p.startYFrac + p.vyFrac * t + 0.5f * p.gravityFrac * t * t) * h
            if (y < -40f || y > h + 40f || x < -40f || x > w + 40f) return@forEach

            val angle = p.initialAngleDeg + p.rotationSpeedDeg * t
            val tumbleScale = (0.35f + 0.65f * kotlin.math.abs(cos(t * 9f + p.phase)))
            val pxSize = p.sizeDp * density
            val c = p.color.copy(alpha = alpha * 0.92f)

            when (p.kind) {
                0 -> rotate(degrees = angle, pivot = Offset(x, y)) {
                    drawRect(
                        color = c,
                        topLeft = Offset(x - pxSize * 0.5f, y - pxSize * p.aspect * tumbleScale * 0.5f),
                        size = Size(pxSize, (pxSize * p.aspect * tumbleScale).coerceAtLeast(2f)),
                    )
                }
                1 -> rotate(degrees = angle * 0.8f, pivot = Offset(x, y)) {
                    drawRect(
                        color = c,
                        topLeft = Offset(x - pxSize * 0.42f, y - pxSize * 0.42f),
                        size = Size(pxSize * 0.84f, pxSize * 0.84f * tumbleScale.coerceAtLeast(0.4f)),
                    )
                }
                else -> drawCircle(
                    color = c,
                    radius = pxSize * 0.36f,
                    center = Offset(x, y),
                )
            }
        }
    }
}
