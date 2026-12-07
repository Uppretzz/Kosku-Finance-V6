package com.example.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.GlassLayerConfig
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

/**
 * Proportional squircle corner radius (~30% of container size) used across all icon containers,
 * badges, icon buttons, and rounded assets for cohesive iOS/Apple-inspired Liquid Glass geometry.
 */
fun squircleCornerRadius(size: Dp): Dp = (size.value * 0.30f).coerceIn(8f, 24f).dp

fun squircleShape(size: Dp): RoundedCornerShape = RoundedCornerShape(squircleCornerRadius(size))

enum class GlassBackdropKind {
    AMBIENT,
    PREVIEW_STAGE,
}

class BackdropStageBoundsRef(
    var originInRoot: Offset = Offset.Zero,
    var width: Float = 0f,
    var height: Float = 0f,
)

private class LayerPositionRef(
    var originInRoot: Offset = Offset.Zero,
)

val LocalGlassBackdropKind = staticCompositionLocalOf { GlassBackdropKind.AMBIENT }
val LocalBackdropStageBounds = staticCompositionLocalOf { BackdropStageBoundsRef() }

private fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val t = ((x - edge0) / (edge1 - edge0).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * Water-glass optical refraction transform in component-local coordinates.
 * Distortion is intentionally minimal near the center for sharp text legibility and smoothly
 * intensifies toward the curved glass edges via Snell edge-lens bending + subtle dual-frequency waves.
 */
private fun refractWaterGlassPoint(
    localPt: Offset,
    width: Float,
    height: Float,
    refractionStrength: Float,
): Offset {
    if (refractionStrength <= 0.005f || width <= 1f || height <= 1f) return localPt
    val nx = (localPt.x / width - 0.5f) * 2f
    val ny = (localPt.y / height - 0.5f) * 2f
    val radial = sqrt(nx * nx + ny * ny).coerceAtMost(1.38f)
    val edgeLens = smoothstep(0.18f, 1.05f, radial)
    val minDim = minOf(width, height)

    val lensBendMag = edgeLens * refractionStrength * minDim * 0.22f
    val dirScale = if (radial > 0.001f) 1f / radial else 0f
    val bendX = -nx * dirScale * lensBendMag
    val bendY = -ny * dirScale * lensBendMag

    val rippleScale = (0.28f + 0.72f * edgeLens) * refractionStrength * minDim * 0.065f
    val waveX = sin(ny * 3.15f + nx * 1.35f) * rippleScale
    val waveY = cos(nx * 2.85f - ny * 1.55f) * rippleScale

    return Offset(localPt.x + bendX + waveX, localPt.y + bendY + waveY)
}

/**
 * Monochrome atmospheric background with architectural radial light fields and soft geometric
 * contours so Liquid Glass refraction, blur, and transparency visibly bend the backdrop behind them.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalKosKuColors.current
    val stageRef = remember { BackdropStageBoundsRef() }
    CompositionLocalProvider(
        LocalGlassBackdropKind provides GlassBackdropKind.AMBIENT,
        LocalBackdropStageBounds provides stageRef,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.primaryBg)
                .onGloballyPositioned { coords ->
                    stageRef.originInRoot = coords.positionInRoot()
                    stageRef.width = coords.size.width.toFloat()
                    stageRef.height = coords.size.height.toFloat()
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val orbPrimary = if (colors.isDark) Color.White.copy(alpha = 0.11f) else Color(0xFF697589).copy(alpha = 0.19f)
                val orbSecondary = if (colors.isDark) Color.White.copy(alpha = 0.065f) else Color(0xFF566071).copy(alpha = 0.13f)
                val contourColor = if (colors.isDark) Color.White.copy(alpha = 0.045f) else Color(0xFF39414E).copy(alpha = 0.06f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbPrimary, Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.10f),
                        radius = w * 0.72f,
                    ),
                    center = Offset(w * 0.85f, h * 0.10f),
                    radius = w * 0.72f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbSecondary, Color.Transparent),
                        center = Offset(w * 0.12f, h * 0.48f),
                        radius = w * 0.62f,
                    ),
                    center = Offset(w * 0.12f, h * 0.48f),
                    radius = w * 0.62f,
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orbPrimary.copy(alpha = orbPrimary.alpha * 0.7f), Color.Transparent),
                        center = Offset(w * 0.75f, h * 0.86f),
                        radius = w * 0.55f,
                    ),
                    center = Offset(w * 0.75f, h * 0.86f),
                    radius = w * 0.55f,
                )

                // Subtle monochrome horizon curves so refraction warping is visible across panels
                for (i in 0..4) {
                    val baseY = h * (0.14f + i * 0.18f)
                    val path = Path().apply {
                        moveTo(0f, baseY)
                        cubicTo(
                            w * 0.30f, baseY - 45f,
                            w * 0.70f, baseY + 45f,
                            w, baseY - 15f,
                        )
                    }
                    drawPath(path = path, color = contourColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.0f))
                }
            }
            content()
        }
    }
}

/**
 * Reusable clip-free interactive Liquid Glass container that unifies tap, bounds-free 360-degree
 * pointer tracking, and spring jelly physics without any invisible wall or clipping barriers.
 *
 * - Interaction hitbox matches the static visual button slot (no oversized transparent blocker).
 * - Tracks the active pointer continuously from DOWN to UP/CANCEL even when the finger moves
 *   outside the button's visual bounds in any direction (up, down, left, right, diagonal).
 * - When [captureDragGestures] is true (standard buttons & standalone pills), active drag movement
 *   is consumed so parent ScrollViews/LazyColumns never hijack the elastic pull.
 * - When [captureDragGestures] is false (large list cards & horizontal-scroll chips), parent
 *   scrolling works freely and only yields if the parent scroll takes ownership.
 * - Inner visual child moves, stretches, and springs back outside the unclipped slot seamlessly.
 */
@Composable
fun ElasticGlassInteractiveBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    animationsEnabled: Boolean = true,
    maxVisualShiftDp: Dp = 24.dp,
    captureDragGestures: Boolean = true,
    testTag: String? = null,
    content: @Composable BoxScope.(elasticModifier: Modifier, pullFraction: Offset) -> Unit,
) {
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current
    val maxVisualShiftPx = with(density) { maxVisualShiftDp.toPx() }.coerceAtLeast(1f)
    val tapSlopPx = maxOf(viewConfig.touchSlop * 2.2f, with(density) { 20.dp.toPx() })
    val graceMarginPx = with(density) { 20.dp.toPx() }
    val latestOnClick by rememberUpdatedState(onClick)

    var isPressed by remember { mutableStateOf(false) }
    var targetOffsetX by remember { mutableFloatStateOf(0f) }
    var targetOffsetY by remember { mutableFloatStateOf(0f) }
    var targetFracX by remember { mutableFloatStateOf(0f) }
    var targetFracY by remember { mutableFloatStateOf(0f) }

    val jellySpring = spring<Float>(
        dampingRatio = 0.36f,
        stiffness = 360f,
    )
    val followSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 1250f,
    )

    val animOffsetX by animateFloatAsState(
        targetValue = if (animationsEnabled) targetOffsetX else 0f,
        animationSpec = if (isPressed) followSpring else jellySpring,
        label = "elastic_ox",
    )
    val animOffsetY by animateFloatAsState(
        targetValue = if (animationsEnabled) targetOffsetY else 0f,
        animationSpec = if (isPressed) followSpring else jellySpring,
        label = "elastic_oy",
    )
    val animFracX by animateFloatAsState(
        targetValue = if (animationsEnabled) targetFracX else 0f,
        animationSpec = if (isPressed) followSpring else jellySpring,
        label = "elastic_fx",
    )
    val animFracY by animateFloatAsState(
        targetValue = if (animationsEnabled) targetFracY else 0f,
        animationSpec = if (isPressed) followSpring else jellySpring,
        label = "elastic_fy",
    )
    val pressAmount by animateFloatAsState(
        targetValue = if (isPressed && animationsEnabled) 1f else 0f,
        animationSpec = if (isPressed) followSpring else jellySpring,
        label = "elastic_press",
    )

    fun resetVisual() {
        isPressed = false
        targetOffsetX = 0f
        targetOffsetY = 0f
        targetFracX = 0f
        targetFracY = 0f
    }

    val pullX = abs(animFracX)
    val pullY = abs(animFracY)
    val animScaleX = (1f - pressAmount * 0.035f + pullX * 0.13f - pullY * 0.045f).coerceIn(0.92f, 1.15f)
    val animScaleY = (1f - pressAmount * 0.040f + pullY * 0.13f - pullX * 0.045f).coerceIn(0.92f, 1.15f)

    val visualModifier = Modifier.graphicsLayer {
        translationX = animOffsetX
        translationY = animOffsetY
        scaleX = animScaleX
        scaleY = animScaleY
    }

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (enabled) {
                    onClick {
                        latestOnClick()
                        true
                    }
                }
            }
            .pointerInput(enabled, maxVisualShiftPx, captureDragGestures) {
                if (!enabled) return@pointerInput
                val softK = maxVisualShiftPx * 1.9f
                val pointerPass = if (captureDragGestures) PointerEventPass.Main else PointerEventPass.Final

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = pointerPass)
                    val activePointerId = down.id
                    val downPos = down.position
                    val boxW = size.width.toFloat()
                    val boxH = size.height.toFloat()

                    isPressed = true
                    targetOffsetX = 0f
                    targetOffsetY = 0f
                    targetFracX = 0f
                    targetFracY = 0f

                    var hasExceededTapDrift = false
                    var cancelled = false
                    var lastLocalPos = downPos

                    while (true) {
                        val event = awaitPointerEvent(pointerPass)
                        val change = event.changes.firstOrNull { it.id == activePointerId }
                        if (change == null) {
                            cancelled = true
                            break
                        }
                        if (!change.pressed) {
                            lastLocalPos = change.position
                            if (captureDragGestures && change.changedToUpIgnoreConsumed()) {
                                change.consume()
                            }
                            break
                        }

                        lastLocalPos = change.position
                        val delta = change.position - downPos
                        val dist = delta.getDistance()

                        if (dist > tapSlopPx) {
                            hasExceededTapDrift = true
                        }

                        if (!captureDragGestures) {
                            if (change.isConsumed && dist > viewConfig.touchSlop * 0.9f) {
                                // Parent scroll took ownership of the gesture
                                cancelled = true
                                break
                            }
                        } else if (dist > 1.5f) {
                            // Claim active drag so parent scroll containers don't create a vertical/horizontal barrier
                            change.consume()
                        }

                        // Progressive asymptotic displacement across 360 degrees (no hard dead-stop wall)
                        val shiftX = if (delta.x == 0f) 0f else {
                            val ax = abs(delta.x)
                            (delta.x / ax) * maxVisualShiftPx * (ax / (ax + softK))
                        }
                        val shiftY = if (delta.y == 0f) 0f else {
                            val ay = abs(delta.y)
                            (delta.y / ay) * maxVisualShiftPx * (ay / (ay + softK))
                        }
                        targetOffsetX = shiftX
                        targetOffsetY = shiftY
                        targetFracX = (shiftX / maxVisualShiftPx).coerceIn(-1f, 1f)
                        targetFracY = (shiftY / maxVisualShiftPx).coerceIn(-1f, 1f)
                    }

                    val insideGraceBounds = lastLocalPos.x in -graceMarginPx..(boxW + graceMarginPx) &&
                        lastLocalPos.y in -graceMarginPx..(boxH + graceMarginPx)
                    val shouldFireClick = !cancelled && (!hasExceededTapDrift || insideGraceBounds)

                    resetVisual()
                    if (shouldFireClick) {
                        latestOnClick()
                    }
                }
            },
        propagateMinConstraints = true,
        contentAlignment = Alignment.Center,
    ) {
        content(visualModifier, Offset(animFracX, animFracY))
    }
}

/**
 * Core Liquid Glass container renderer supporting independent Button, Surface, and Page Indicator
 * Glass configs. Clips ONLY its decorative backdrop/refraction layers to [shape] while leaving
 * foreground content unclipped so child buttons can deform/translate smoothly without hitting a wall.
 */
@Composable
fun LiquidGlassLayer(
    config: GlassLayerConfig,
    isButtonLayer: Boolean,
    shape: Shape,
    modifier: Modifier = Modifier,
    elevation: Dp = if (isButtonLayer) 10.dp else 2.dp,
    accentTint: Color? = null,
    enableBlur: Boolean = true,
    elasticPullFraction: Offset = Offset.Zero,
    isModalSurface: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalKosKuColors.current
    val backdropKind = LocalGlassBackdropKind.current
    val stageRef = LocalBackdropStageBounds.current
    val layerPosRef = remember { LayerPositionRef() }
    val reusablePath = remember { Path() }
    val effectiveEnabled = config.enabled

    val baseSurfaceAlpha = if (!effectiveEnabled) {
        if (colors.isDark) 0.97f else 0.98f
    } else if (isModalSurface) {
        val modalFloor = if (colors.isDark) 0.88f else 0.91f
        (modalFloor + (1f - config.transparency) * (0.98f - modalFloor)).coerceIn(modalFloor, 0.98f)
    } else {
        val rawFill = 1f - (config.transparency * 0.82f)
        if (isButtonLayer) rawFill.coerceIn(0.16f, 0.90f) else rawFill.coerceIn(0.20f, 0.94f)
    }

    val baseTint = accentTint ?: if (colors.isDark) {
        when {
            isButtonLayer -> Color(0xFF1F232B)
            isModalSurface -> Color(0xFF161920)
            else -> Color(0xFF13161B)
        }
    } else {
        when {
            isButtonLayer -> Color(0xFFF6F8FC)
            isModalSurface -> Color(0xFFFAFBFD)
            else -> Color(0xFFFFFFFF)
        }
    }

    val refractionStrength = if (effectiveEnabled) {
        if (isModalSurface) (config.refractionIntensity * 0.65f) else config.refractionIntensity
    } else {
        0f
    }
    val reflectionStrength = if (effectiveEnabled) config.reflectionIntensity else 0f
    val borderStrength = if (effectiveEnabled) config.borderBrightness else 0.32f
    val depthStrength = if (effectiveEnabled) config.depthIntensity else 0f

    val borderTopColor = if (colors.isDark) {
        Color.White.copy(
            alpha = (borderStrength * when {
                isButtonLayer -> 0.66f
                isModalSurface -> 0.56f
                else -> 0.40f
            }).coerceIn(0.10f, 0.86f),
        )
    } else {
        Color.White.copy(alpha = (borderStrength * 0.96f).coerceIn(0.42f, 0.98f))
    }
    val borderBottomColor = if (colors.isDark) {
        Color.White.copy(alpha = (borderStrength * (if (isModalSurface) 0.22f else 0.14f)).coerceIn(0.06f, 0.36f))
    } else {
        Color(0xFF333C4B).copy(alpha = (borderStrength * (if (isModalSurface) 0.34f else 0.32f)).coerceIn(0.12f, 0.44f))
    }

    val blurDp = if (enableBlur && effectiveEnabled && (config.blurIntensity > 0.01f || isModalSurface)) {
        if (isModalSurface) {
            (8f + config.blurIntensity * 14f).dp
        } else {
            val maxBlur = if (isButtonLayer) 12f else 8f
            (config.blurIntensity * maxBlur).dp
        }
    } else {
        0.dp
    }

    val effectiveElevation = if (effectiveEnabled) elevation * (0.60f + depthStrength * 0.75f) else 1.dp
    val shadowColor = if (colors.isDark) Color.Black.copy(alpha = 0.50f + depthStrength * 0.22f) else Color(0xFF1A2230).copy(alpha = 0.12f + depthStrength * 0.12f)

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                layerPosRef.originInRoot = coords.positionInRoot()
            }
            .shadow(
                elevation = effectiveElevation,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor,
            )
            .border(
                border = BorderStroke(
                    width = if (isButtonLayer) 1.2.dp else 0.95.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(borderTopColor, borderBottomColor, borderTopColor.copy(alpha = borderTopColor.alpha * 0.58f)),
                    ),
                ),
                shape = shape,
            ),
    ) {
        // 1. Water-Glass Optical Refraction + Bounded Frosted Blur Underlayer (clipped cleanly to shape)
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .then(
                    if (blurDp > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(radius = blurDp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                    } else {
                        Modifier
                    }
                )
                .drawWithContent {
                    val w = size.width
                    val h = size.height
                    if (w <= 0f || h <= 0f) return@drawWithContent

                    // Render position-aware refracted backdrop behind this glass surface so edges
                    // curve and displace stripes, orbs, and horizon lines like optical water glass.
                    val stageW = stageRef.width
                    val stageH = stageRef.height
                    val seeThroughStrength = if (effectiveEnabled) {
                        if (isModalSurface) {
                            (0.10f + config.transparency * 0.22f).coerceIn(0f, 0.32f)
                        } else {
                            (0.22f + config.transparency * 0.78f).coerceIn(0f, 1f)
                        }
                    } else {
                        0f
                    }
                    val localOriginX = layerPosRef.originInRoot.x - stageRef.originInRoot.x
                    val localOriginY = layerPosRef.originInRoot.y - stageRef.originInRoot.y

                    if (effectiveEnabled && stageW > 1f && stageH > 1f && seeThroughStrength > 0.05f) {
                        if (backdropKind == GlassBackdropKind.PREVIEW_STAGE) {
                            val stageBg = if (colors.isDark) Color(0xFF0A0C0F) else Color(0xFFE4E8EE)
                            drawRect(color = stageBg.copy(alpha = seeThroughStrength * 0.65f))

                            val stripeColor = (if (colors.isDark) Color.White else Color.Black)
                                .copy(alpha = (0.20f * seeThroughStrength).coerceIn(0.03f, 0.28f))
                            val startX = -stageH.toInt()
                            val endX = stageW.toInt()
                            for (x in startX..endX step 32) {
                                // Coarse overlap check before path warping
                                val lineMinX = x.toFloat() - localOriginX
                                val lineMaxX = (x + stageH) - localOriginX
                                if (lineMaxX < -32f || lineMinX > w + 32f) continue

                                reusablePath.reset()
                                val steps = 10
                                for (s in 0..steps) {
                                    val t = s / steps.toFloat()
                                    val sx = (x + t * stageH) - localOriginX
                                    val sy = (t * stageH) - localOriginY
                                    val warped = refractWaterGlassPoint(Offset(sx, sy), w, h, refractionStrength)
                                    if (s == 0) reusablePath.moveTo(warped.x, warped.y)
                                    else reusablePath.lineTo(warped.x, warped.y)
                                }
                                drawPath(
                                    path = reusablePath,
                                    color = stripeColor,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 7.5f),
                                )
                            }

                            val circleStageCenter = Offset(stageW * 0.78f, stageH * 0.34f)
                            val circleLocalCenter = Offset(
                                circleStageCenter.x - localOriginX,
                                circleStageCenter.y - localOriginY,
                            )
                            val warpedCircleCenter = refractWaterGlassPoint(
                                circleLocalCenter,
                                w,
                                h,
                                refractionStrength * 0.9f,
                            )
                            val circleColor = (if (colors.isDark) Color.White else Color.Black)
                                .copy(alpha = (0.26f * seeThroughStrength).coerceIn(0.04f, 0.34f))
                            drawCircle(
                                color = circleColor,
                                radius = stageH * 0.40f * (1f + refractionStrength * 0.08f),
                                center = warpedCircleCenter,
                            )
                        } else {
                            // Ambient app backdrop orbs + horizon lines warped smoothly by glass edges
                            val orbPrimary = (if (colors.isDark) Color.White else Color(0xFF697589))
                                .copy(alpha = (if (colors.isDark) 0.14f else 0.22f) * seeThroughStrength)
                            val orbCenter = Offset(stageW * 0.85f - localOriginX, stageH * 0.10f - localOriginY)
                            val warpedOrb = refractWaterGlassPoint(orbCenter, w, h, refractionStrength * 0.85f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(orbPrimary, Color.Transparent),
                                    center = warpedOrb,
                                    radius = stageW * 0.72f,
                                ),
                                center = warpedOrb,
                                radius = stageW * 0.72f,
                            )

                            val contourColor = (if (colors.isDark) Color.White else Color(0xFF39414E))
                                .copy(alpha = (if (colors.isDark) 0.07f else 0.08f) * seeThroughStrength)
                            for (i in 0..4) {
                                val baseY = stageH * (0.14f + i * 0.18f) - localOriginY
                                if (baseY < -80f || baseY > h + 80f) continue
                                reusablePath.reset()
                                val segs = 12
                                for (s in 0..segs) {
                                    val u = s / segs.toFloat()
                                    val sx = (u * stageW) - localOriginX
                                    val curveY = baseY + sin(u * 4.2f) * 28f
                                    val warped = refractWaterGlassPoint(Offset(sx, curveY), w, h, refractionStrength)
                                    if (s == 0) reusablePath.moveTo(warped.x, warped.y)
                                    else reusablePath.lineTo(warped.x, warped.y)
                                }
                                drawPath(
                                    path = reusablePath,
                                    color = contourColor,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f),
                                )
                            }
                        }
                    }

                    // Translucent frosted liquid glass body fill
                    drawRect(color = baseTint.copy(alpha = baseSurfaceAlpha))
                    if (isModalSurface) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (colors.isDark) 0.055f else 0.22f),
                                    Color.Transparent,
                                    (if (colors.isDark) Color.Black else Color(0xFFCFD6E2)).copy(alpha = if (colors.isDark) 0.14f else 0.10f),
                                ),
                            ),
                        )
                    }

                    if (effectiveEnabled && refractionStrength > 0.02f) {
                        val waveAlpha = refractionStrength * (if (isButtonLayer) 0.20f else 0.12f)
                        val waveColor = if (colors.isDark) Color.White else Color(0xFF475060)
                        val phase = sin(refractionStrength * 3.14159f)

                        // Primary curved water caustic ribbon
                        reusablePath.reset()
                        reusablePath.moveTo(0f, h * (0.64f - 0.10f * refractionStrength))
                        reusablePath.cubicTo(
                            w * 0.28f,
                            h * (0.28f + 0.18f * phase),
                            w * 0.68f,
                            h * (0.86f - 0.20f * refractionStrength),
                            w,
                            h * 0.44f,
                        )
                        reusablePath.lineTo(w, h)
                        reusablePath.lineTo(0f, h)
                        reusablePath.close()
                        drawPath(
                            path = reusablePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(waveColor.copy(alpha = waveAlpha), Color.Transparent),
                            ),
                        )

                        // Upper liquid meniscus wave
                        reusablePath.reset()
                        reusablePath.moveTo(0f, h * 0.18f)
                        reusablePath.cubicTo(
                            w * 0.35f,
                            h * (0.40f - 0.12f * refractionStrength),
                            w * 0.72f,
                            h * (0.08f + 0.14f * phase),
                            w,
                            h * 0.26f,
                        )
                        reusablePath.lineTo(w, 0f)
                        reusablePath.lineTo(0f, 0f)
                        reusablePath.close()
                        drawPath(
                            path = reusablePath,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = waveAlpha * 0.70f), Color.Transparent),
                            ),
                        )
                    }
                    drawContent()
                },
        )

        // 2. Optical Edge Prism Dispersion, Volumetric Depth Bevel & Specular Reflection Layer
        if (effectiveEnabled && (reflectionStrength > 0.01f || refractionStrength > 0.01f || depthStrength > 0.01f)) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .drawWithContent {
                        if (size.width <= 0f || size.height <= 0f) return@drawWithContent
                        drawContent()

                        val sloshX = elasticPullFraction.x * size.width * 0.14f
                        val sloshY = elasticPullFraction.y * size.height * 0.14f

                        // Volumetric Glass Depth bevel (curved rim shadow + lower internal bounce light)
                        if (depthStrength > 0.02f) {
                            val rimShadowAlpha = depthStrength * (if (isButtonLayer) 0.22f else 0.14f)
                            val rimBounceAlpha = depthStrength * (if (isButtonLayer) 0.26f else 0.14f)
                            val rimTint = if (colors.isDark) Color.Black else Color(0xFF1A2230)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = rimBounceAlpha * 0.55f),
                                        Color.Transparent,
                                        Color.Transparent,
                                        rimTint.copy(alpha = rimShadowAlpha),
                                    ),
                                ),
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent,
                                        rimTint.copy(alpha = rimShadowAlpha * 0.62f),
                                    ),
                                    center = Offset(size.width * 0.5f + sloshX, size.height * 0.5f + sloshY),
                                    radius = maxOf(size.width, size.height, 1f) * 0.68f,
                                ),
                            )
                        }

                        // Edge lens refraction rim (stronger near outer edge, crystal clear in middle)
                        if (refractionStrength > 0.02f) {
                            val lensAlpha = refractionStrength * (if (isButtonLayer) 0.28f else 0.16f)
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color.White.copy(alpha = lensAlpha * 0.42f),
                                        Color.White.copy(alpha = lensAlpha),
                                    ),
                                    center = Offset(size.width * 0.5f - sloshX, size.height * 0.5f - sloshY),
                                    radius = maxOf(size.width, size.height, 1f) * 0.66f,
                                ),
                            )
                        }

                        // Specular reflection following element contour & pull angle
                        if (reflectionStrength > 0.01f) {
                            val topSheenAlpha = reflectionStrength * (if (isButtonLayer) 0.34f else 0.18f)
                            val midSheenAlpha = reflectionStrength * (if (isButtonLayer) 0.11f else 0.055f)

                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = topSheenAlpha),
                                        Color.White.copy(alpha = midSheenAlpha),
                                        Color.Transparent,
                                        Color.White.copy(alpha = midSheenAlpha * 0.65f),
                                    ),
                                    start = Offset(sloshX * 0.6f, sloshY * 0.6f),
                                    end = Offset(size.width + sloshX * 0.6f, size.height + sloshY * 0.6f),
                                ),
                            )

                            // Top liquid meniscus highlight
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = (reflectionStrength * (if (isButtonLayer) 0.65f else 0.38f)).coerceIn(0f, 0.82f)),
                                        Color.Transparent,
                                    ),
                                ),
                                start = Offset(size.width * 0.06f, 2f),
                                end = Offset(size.width * 0.94f, 2f),
                                strokeWidth = if (isButtonLayer) 2.5f else 1.6f,
                            )
                        }
                    },
            )
        }

        // 3. Crisp Foreground Content
        content()
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimary: Boolean = true,
    shape: Shape = RoundedCornerShape(18.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
    testTag: String? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current

    val buttonAccentTint = when {
        !enabled -> if (colors.isDark) Color(0xFF181A1F) else Color(0xFFE4E7EC)
        isPrimary -> if (colors.isDark) Color(0xFF2B303A) else Color(0xFF1B1F27)
        else -> null
    }
    val contentColor = when {
        !enabled -> colors.mutedText
        isPrimary -> Color.White
        else -> colors.primaryText
    }

    ElasticGlassInteractiveBox(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        animationsEnabled = appearance.animationsEnabled,
        maxVisualShiftDp = 24.dp,
        captureDragGestures = true,
        testTag = testTag,
    ) { elasticModifier, pullFraction ->
        LiquidGlassLayer(
            config = appearance.buttonGlass,
            isButtonLayer = true,
            shape = shape,
            elevation = if (isPrimary) 10.dp else 4.dp,
            accentTint = buttonAccentTint,
            elasticPullFraction = pullFraction,
            modifier = elasticModifier,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                Row(
                    modifier = Modifier
                        .padding(contentPadding)
                        .align(Alignment.Center),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color? = null,
    testTag: String? = null,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current
    val buttonShape = squircleShape(size)

    ElasticGlassInteractiveBox(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = true,
        animationsEnabled = appearance.animationsEnabled,
        maxVisualShiftDp = 18.dp,
        captureDragGestures = true,
        testTag = testTag,
    ) { elasticModifier, pullFraction ->
        LiquidGlassLayer(
            config = appearance.buttonGlass,
            isButtonLayer = true,
            shape = buttonShape,
            elevation = 6.dp,
            elasticPullFraction = pullFraction,
            modifier = elasticModifier,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint ?: colors.primaryText,
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.Center),
            )
        }
    }
}

@Composable
fun GlassFloatingActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    testTag: String? = null,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current
    val shape = if (label != null) RoundedCornerShape(20.dp) else RoundedCornerShape(18.dp)
    val tint = if (colors.isDark) Color(0xFF2E333E) else Color(0xFF14171D)

    ElasticGlassInteractiveBox(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        enabled = true,
        animationsEnabled = appearance.animationsEnabled,
        maxVisualShiftDp = 26.dp,
        captureDragGestures = true,
        testTag = testTag,
    ) { elasticModifier, pullFraction ->
        LiquidGlassLayer(
            config = appearance.buttonGlass,
            isButtonLayer = true,
            shape = shape,
            elevation = 14.dp,
            accentTint = tint,
            elasticPullFraction = pullFraction,
            modifier = elasticModifier,
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = if (label != null) 20.dp else 16.dp, vertical = 14.dp)
                    .align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
                if (label != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current

    if (onClick != null) {
        ElasticGlassInteractiveBox(
            onClick = onClick,
            modifier = modifier,
            enabled = true,
            animationsEnabled = appearance.animationsEnabled,
            maxVisualShiftDp = 12.dp,
            captureDragGestures = false,
            testTag = testTag,
        ) { elasticModifier, pullFraction ->
            LiquidGlassLayer(
                config = appearance.surfaceGlass,
                isButtonLayer = false,
                shape = shape,
                elevation = 2.dp,
                elasticPullFraction = pullFraction,
                modifier = elasticModifier,
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.primaryText) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(contentPadding),
                        content = content,
                    )
                }
            }
        }
    } else {
        LiquidGlassLayer(
            config = appearance.surfaceGlass,
            isButtonLayer = false,
            shape = shape,
            elevation = 2.dp,
            modifier = modifier.then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.primaryText) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(contentPadding),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun GlassAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current

    LiquidGlassLayer(
        config = appearance.surfaceGlass,
        isButtonLayer = false,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        elevation = 2.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null) {
                navigationIcon()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.primaryText,
                    maxLines = 1,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                        maxLines = 1,
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions,
            )
        }
    }
}

data class GlassNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

/**
 * Floating Liquid Glass bottom navigation bar with:
 * - Configurable bar & indicator corner radii
 * - Configurable indicator spring transition speed
 * - Draggable Liquid Glass page indicator (long-press + drag with floating preview badge;
 *   only navigates when released inside nav bar bounds, canceling back if released outside).
 */
@Composable
fun GlassNavigationBar(
    items: List<GlassNavItem>,
    currentRoute: String?,
    onSelect: (GlassNavItem) -> Unit,
    modifier: Modifier = Modifier,
    navCornerRadiusDp: Float = 28f,
    indicatorCornerRadiusDp: Float = 20f,
    indicatorSpeed: Float = 0.7f,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val activeIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    var barHeightPx by remember { mutableFloatStateOf(0f) }

    var isDragging by remember { mutableStateOf(false) }
    var dragFingerX by remember { mutableFloatStateOf(0f) }
    var dragOutsideBounds by remember { mutableStateOf(false) }
    var previewIndex by remember { mutableIntStateOf(activeIndex) }

    val horizontalPadPx = with(density) { 6.dp.toPx() }
    val usableWidth = (barWidthPx - horizontalPadPx * 2f).coerceAtLeast(1f)
    val itemWidthPx = usableWidth / items.size.coerceAtLeast(1)

    val targetIndicatorLeftPx = if (isDragging) {
        (dragFingerX - itemWidthPx / 2f).coerceIn(0f, (usableWidth - itemWidthPx).coerceAtLeast(0f))
    } else {
        activeIndex * itemWidthPx
    }

    val indicatorStiffness = 140f + indicatorSpeed.coerceIn(0f, 1f) * 810f
    val animatedIndicatorLeftPx by animateFloatAsState(
        targetValue = targetIndicatorLeftPx,
        animationSpec = if (!appearance.animationsEnabled || isDragging) {
            spring(stiffness = 2200f, dampingRatio = Spring.DampingRatioNoBouncy)
        } else {
            spring(stiffness = indicatorStiffness, dampingRatio = 0.68f)
        },
        label = "nav_indicator_x",
    )

    val indicatorWidthDp = with(density) { itemWidthPx.toDp() }
    val barShape = RoundedCornerShape(navCornerRadiusDp.dp)
    val indicatorShape = RoundedCornerShape(indicatorCornerRadiusDp.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Floating preview pill shown while dragging the indicator
        AnimatedVisibility(
            visible = isDragging && !dragOutsideBounds,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
        ) {
            val previewItem = items.getOrNull(previewIndex)
            if (previewItem != null) {
                LiquidGlassLayer(
                    config = appearance.buttonGlass,
                    isButtonLayer = true,
                    shape = RoundedCornerShape(18.dp),
                    elevation = 10.dp,
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("nav_drag_preview_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = previewItem.selectedIcon,
                            contentDescription = previewItem.label,
                            tint = colors.primaryText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = previewItem.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.primaryText,
                        )
                    }
                }
            }
        }

        LiquidGlassLayer(
            config = appearance.surfaceGlass,
            isButtonLayer = false,
            shape = barShape,
            elevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged {
                    barWidthPx = it.width.toFloat()
                    barHeightPx = it.height.toFloat()
                }
                .pointerInput(items, activeIndex, barWidthPx, barHeightPx) {
                    detectDragGesturesAfterLongPress(
                        onDragStart = { offset ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isDragging = true
                            dragOutsideBounds = false
                            dragFingerX = offset.x - horizontalPadPx
                            val idx = ((dragFingerX / itemWidthPx).toInt()).coerceIn(0, items.lastIndex)
                            previewIndex = idx
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val pos = change.position
                            val outY = pos.y < -barHeightPx * 0.85f || pos.y > barHeightPx * 1.85f
                            val outX = pos.x < -24f || pos.x > barWidthPx + 24f
                            dragOutsideBounds = outX || outY
                            dragFingerX = pos.x - horizontalPadPx
                            if (!dragOutsideBounds) {
                                val nextIdx = ((dragFingerX / itemWidthPx).toInt()).coerceIn(0, items.lastIndex)
                                if (nextIdx != previewIndex) {
                                    previewIndex = nextIdx
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        },
                        onDragEnd = {
                            val chosen = if (!dragOutsideBounds) items.getOrNull(previewIndex) else null
                            isDragging = false
                            dragOutsideBounds = false
                            if (chosen != null && chosen.route != currentRoute) {
                                onSelect(chosen)
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            dragOutsideBounds = false
                        },
                    )
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                // Independent Liquid Glass draggable page indicator (uses appearance.indicatorGlass)
                if (barWidthPx > 0f) {
                    val indicatorScale by animateFloatAsState(
                        targetValue = if (isDragging) 1.08f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 380f),
                        label = "nav_indicator_scale",
                    )
                    val motionDelta = abs(targetIndicatorLeftPx - animatedIndicatorLeftPx)
                    val liquidStretch = if (appearance.animationsEnabled) {
                        (motionDelta / 200f).coerceIn(0f, 0.12f)
                    } else {
                        0f
                    }
                    LiquidGlassLayer(
                        config = appearance.indicatorGlass,
                        isButtonLayer = true,
                        shape = indicatorShape,
                        elevation = if (isDragging) 12.dp else 4.dp,
                        accentTint = if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f),
                        enableBlur = true,
                        modifier = Modifier
                            .offset { IntOffset(animatedIndicatorLeftPx.roundToInt(), 0) }
                            .width(indicatorWidthDp)
                            .height(54.dp)
                            .graphicsLayer {
                                scaleX = indicatorScale + liquidStretch
                                scaleY = indicatorScale - liquidStretch * 0.40f
                            }
                            .testTag("nav_glass_indicator"),
                    ) {}
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { idx, item ->
                        val selected = if (isDragging && !dragOutsideBounds) idx == previewIndex else currentRoute == item.route
                        val scale by animateFloatAsState(
                            targetValue = if (selected && appearance.animationsEnabled) 1.08f else 1f,
                            animationSpec = spring(stiffness = indicatorStiffness, dampingRatio = 0.65f),
                            label = "nav_item_scale",
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag(item.testTag)
                                .minimumInteractiveComponentSize()
                                .clip(indicatorShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = true),
                                    onClick = { onSelect(item) },
                                )
                                .padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = if (selected) colors.primaryText else colors.secondaryText,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    },
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) colors.primaryText else colors.secondaryText,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Configures native hardware window blur behind modal dialogs/sheets on Android 12+ and delegates
 * smooth backdrop dimming/frosted tinting to Compose so enter/exit transitions stay synchronized.
 */
@Composable
internal fun ConfigureModalWindowBackdrop(
    scrimProgress: Float,
    blurIntensity: Float,
    glassEnabled: Boolean,
) {
    val view = LocalView.current
    SideEffect {
        runCatching {
            val dialogWindow = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            dialogWindow.setDimAmount(0f)
            dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (glassEnabled && scrimProgress > 0.01f) {
                    val targetRadius = ((26f + blurIntensity * 42f) * scrimProgress).roundToInt().coerceIn(0, 84)
                    dialogWindow.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    dialogWindow.attributes = dialogWindow.attributes.apply {
                        blurBehindRadius = targetRadius
                    }
                } else {
                    dialogWindow.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    dialogWindow.attributes = dialogWindow.attributes.apply {
                        blurBehindRadius = 0
                    }
                }
            }
        }
    }
}

/**
 * Keeps nullable modal state alive until its spring bounce exit animation completes, preventing
 * sudden mid-transition unmounts when the caller clears state on Save / Delete / Cancel / Back.
 */
@Composable
fun <T> AnimatedGlassModalHost(
    targetState: T?,
    content: @Composable (value: T, visible: Boolean, onExitFinished: () -> Unit) -> Unit,
) {
    var retained by remember { mutableStateOf(targetState) }
    if (targetState != null) {
        retained = targetState
    }
    val active = retained
    if (active != null) {
        content(active, targetState != null) {
            if (targetState == null) {
                retained = null
            }
        }
    }
}

@Composable
fun GlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
    title: String? = null,
    showCloseButton: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val appearance = LocalAppearancePrefs.current
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current

    var mounted by remember { mutableStateOf(visible) }
    if (visible) mounted = true
    var localCloseRequested by remember { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }

    val scaleAnim = remember { Animatable(if (visible && appearance.animationsEnabled) 0.90f else 1f) }
    val alphaAnim = remember { Animatable(if (visible && !appearance.animationsEnabled) 1f else 0f) }
    val scrimAnim = remember { Animatable(if (visible && !appearance.animationsEnabled) 1f else 0f) }

    fun requestDismiss() {
        if (isExiting || localCloseRequested) return
        localCloseRequested = true
    }

    LaunchedEffect(visible, localCloseRequested, appearance.animationsEnabled) {
        val shouldShow = visible && !localCloseRequested
        if (shouldShow) {
            isExiting = false
            if (appearance.animationsEnabled) {
                scaleAnim.snapTo(0.90f)
                alphaAnim.snapTo(0f)
                scrimAnim.snapTo(0f)
                coroutineScope {
                    launch { scrimAnim.animateTo(1f, tween(durationMillis = 220)) }
                    launch { alphaAnim.animateTo(1f, tween(durationMillis = 190)) }
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1.00f,
                            initialVelocity = 3.2f,
                            animationSpec = spring(
                                dampingRatio = 0.58f,
                                stiffness = 420f,
                            ),
                        )
                    }
                }
            } else {
                scrimAnim.snapTo(1f)
                alphaAnim.snapTo(1f)
                scaleAnim.snapTo(1f)
            }
        } else if (mounted) {
            isExiting = true
            if (appearance.animationsEnabled) {
                coroutineScope {
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1.036f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 1150f),
                        )
                        scaleAnim.animateTo(
                            targetValue = 0.85f,
                            animationSpec = tween(durationMillis = 185, easing = FastOutLinearInEasing),
                        )
                    }
                    launch {
                        delay(45L)
                        alphaAnim.animateTo(0f, tween(durationMillis = 180, easing = FastOutLinearInEasing))
                    }
                    launch {
                        delay(30L)
                        scrimAnim.animateTo(0f, tween(durationMillis = 195))
                    }
                }
            } else {
                scrimAnim.snapTo(0f)
                alphaAnim.snapTo(0f)
            }
            val initiatedInternally = localCloseRequested
            mounted = false
            isExiting = false
            localCloseRequested = false
            if (initiatedInternally) {
                onDismissRequest()
            }
            onExitFinished()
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
        val dimColor = if (colors.isDark) {
            Color(0xFF04060A).copy(alpha = 0.62f * scrimProgress)
        } else {
            Color(0xFF0F172A).copy(alpha = 0.34f * scrimProgress)
        }
        val frostVeilColor = if (colors.isDark) {
            Color(0xFF1F2735).copy(alpha = (0.10f + appearance.surfaceGlass.blurIntensity * 0.12f) * scrimProgress)
        } else {
            Color(0xFFE2E8F0).copy(alpha = (0.14f + appearance.surfaceGlass.blurIntensity * 0.18f) * scrimProgress)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(dimColor)
                .background(frostVeilColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isExiting,
                    onClick = { requestDismiss() },
                )
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            LiquidGlassLayer(
                config = appearance.surfaceGlass,
                isButtonLayer = false,
                isModalSurface = true,
                shape = RoundedCornerShape(28.dp),
                elevation = 20.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .graphicsLayer {
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        alpha = alphaAnim.value.coerceIn(0f, 1f)
                    },
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.primaryText) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                    ) {
                        if (!title.isNullOrBlank() || showCloseButton) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!title.isNullOrBlank()) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.primaryText,
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                if (showCloseButton) {
                                    IconButton(
                                        onClick = { requestDismiss() },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(squircleShape(36.dp))
                                            .background(colors.secondaryBg.copy(alpha = 0.72f))
                                            .testTag("modal_close_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = strings.closeButton,
                                            tint = colors.secondaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun GlassBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
    title: String? = null,
    showCloseButton: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalKosKuColors.current
    val appearance = LocalAppearancePrefs.current
    val strings = LocalAppStrings.current
    val density = LocalDensity.current

    var mounted by remember { mutableStateOf(visible) }
    if (visible) mounted = true
    var localCloseRequested by remember { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }

    val entrySlidePx = with(density) { 44.dp.toPx() }
    val exitSlidePx = with(density) { 58.dp.toPx() }
    val dismissThresholdPx = with(density) { 96.dp.toPx() }

    val scaleAnim = remember { Animatable(if (visible && appearance.animationsEnabled) 0.90f else 1f) }
    val translateYAnim = remember { Animatable(if (visible && appearance.animationsEnabled) entrySlidePx else 0f) }
    val alphaAnim = remember { Animatable(if (visible && !appearance.animationsEnabled) 1f else 0f) }
    val scrimAnim = remember { Animatable(if (visible && !appearance.animationsEnabled) 1f else 0f) }

    fun requestDismiss() {
        if (isExiting || localCloseRequested) return
        localCloseRequested = true
    }

    LaunchedEffect(visible, localCloseRequested, appearance.animationsEnabled) {
        val shouldShow = visible && !localCloseRequested
        if (shouldShow) {
            isExiting = false
            dragOffsetPx = 0f
            if (appearance.animationsEnabled) {
                scaleAnim.snapTo(0.90f)
                translateYAnim.snapTo(entrySlidePx)
                alphaAnim.snapTo(0f)
                scrimAnim.snapTo(0f)
                coroutineScope {
                    launch { scrimAnim.animateTo(1f, tween(durationMillis = 220)) }
                    launch { alphaAnim.animateTo(1f, tween(durationMillis = 190)) }
                    launch {
                        translateYAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 440f),
                        )
                    }
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1.00f,
                            initialVelocity = 3.0f,
                            animationSpec = spring(
                                dampingRatio = 0.58f,
                                stiffness = 420f,
                            ),
                        )
                    }
                }
            } else {
                scrimAnim.snapTo(1f)
                alphaAnim.snapTo(1f)
                translateYAnim.snapTo(0f)
                scaleAnim.snapTo(1f)
            }
        } else if (mounted) {
            isExiting = true
            if (appearance.animationsEnabled) {
                coroutineScope {
                    launch {
                        scaleAnim.animateTo(
                            targetValue = 1.032f,
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 1150f),
                        )
                        scaleAnim.animateTo(
                            targetValue = 0.86f,
                            animationSpec = tween(durationMillis = 195, easing = FastOutLinearInEasing),
                        )
                    }
                    launch {
                        delay(45L)
                        translateYAnim.animateTo(
                            targetValue = dragOffsetPx + exitSlidePx,
                            animationSpec = tween(durationMillis = 195, easing = FastOutLinearInEasing),
                        )
                    }
                    launch {
                        delay(45L)
                        alphaAnim.animateTo(0f, tween(durationMillis = 185, easing = FastOutLinearInEasing))
                    }
                    launch {
                        delay(30L)
                        scrimAnim.animateTo(0f, tween(durationMillis = 205))
                    }
                }
            } else {
                scrimAnim.snapTo(0f)
                alphaAnim.snapTo(0f)
            }
            val initiatedInternally = localCloseRequested
            mounted = false
            isExiting = false
            localCloseRequested = false
            dragOffsetPx = 0f
            if (initiatedInternally) {
                onDismissRequest()
            }
            onExitFinished()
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
        val dimColor = if (colors.isDark) {
            Color(0xFF04060A).copy(alpha = 0.62f * scrimProgress)
        } else {
            Color(0xFF0F172A).copy(alpha = 0.34f * scrimProgress)
        }
        val frostVeilColor = if (colors.isDark) {
            Color(0xFF1F2735).copy(alpha = (0.10f + appearance.surfaceGlass.blurIntensity * 0.12f) * scrimProgress)
        } else {
            Color(0xFFE2E8F0).copy(alpha = (0.14f + appearance.surfaceGlass.blurIntensity * 0.18f) * scrimProgress)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(dimColor)
                .background(frostVeilColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = !isExiting,
                    onClick = { requestDismiss() },
                )
                .imePadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            LiquidGlassLayer(
                config = appearance.surfaceGlass,
                isButtonLayer = false,
                isModalSurface = true,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                elevation = 18.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.85f)
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                        translationY = translateYAnim.value + dragOffsetPx
                        alpha = alphaAnim.value.coerceIn(0f, 1f)
                    },
            ) {
                CompositionLocalProvider(LocalContentColor provides colors.primaryText) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            if (dragOffsetPx > dismissThresholdPx) {
                                                requestDismiss()
                                            } else {
                                                dragOffsetPx = 0f
                                            }
                                        },
                                        onDragCancel = { dragOffsetPx = 0f },
                                        onVerticalDrag = { _, dragAmount ->
                                            if (!isExiting) {
                                                dragOffsetPx = (dragOffsetPx + dragAmount).coerceAtLeast(0f)
                                            }
                                        },
                                    )
                                }
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(colors.mutedText.copy(alpha = 0.55f)),
                            )
                        }
                        if (!title.isNullOrBlank() || showCloseButton) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!title.isNullOrBlank()) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.primaryText,
                                        modifier = Modifier.weight(1f),
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                                if (showCloseButton) {
                                    IconButton(
                                        onClick = { requestDismiss() },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(squircleShape(36.dp))
                                            .background(colors.secondaryBg.copy(alpha = 0.72f))
                                            .testTag("modal_close_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = strings.closeButton,
                                            tint = colors.secondaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        content()
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassDatePickerDialog(
    visible: Boolean,
    state: DatePickerState,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismissButtonClick: () -> Unit,
    onDismissRequest: () -> Unit,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    GlassDialog(
        visible = visible,
        onDismissRequest = onDismissRequest,
        onExitFinished = onExitFinished,
        showCloseButton = false,
    ) {
        DatePicker(
            state = state,
            colors = DatePickerDefaults.colors(
                containerColor = Color.Transparent,
                titleContentColor = colors.secondaryText,
                headlineContentColor = colors.primaryText,
                weekdayContentColor = colors.secondaryText,
                subheadContentColor = colors.secondaryText,
                yearContentColor = colors.primaryText,
                currentYearContentColor = colors.primaryText,
                selectedYearContentColor = colors.primaryBg,
                selectedYearContainerColor = colors.primaryText,
                dayContentColor = colors.primaryText,
                selectedDayContentColor = colors.primaryBg,
                selectedDayContainerColor = colors.primaryText,
                todayContentColor = colors.primaryText,
                todayDateBorderColor = colors.primaryText,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlassButton(
                onClick = onDismissButtonClick,
                isPrimary = false,
                modifier = Modifier.weight(1f),
            ) {
                Text(dismissLabel)
            }
            GlassButton(
                onClick = onConfirm,
                isPrimary = true,
                modifier = Modifier.weight(1f),
            ) {
                Text(confirmLabel)
            }
        }
    }
}

@Composable
fun GlassInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    testTag: String? = null,
) {
    val colors = LocalKosKuColors.current
    val appearance = LocalAppearancePrefs.current
    val fillAlpha = if (appearance.surfaceGlass.enabled) {
        (0.76f + (1f - appearance.surfaceGlass.transparency) * 0.20f).coerceIn(0.76f, 0.96f)
    } else {
        0.96f
    }
    val containerColor = colors.secondaryBg.copy(alpha = fillAlpha)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = colors.mutedText) } },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        prefix = prefix,
        supportingText = supportingText?.let {
            { Text(it, color = if (isError) colors.expense else colors.secondaryText) }
        },
        isError = isError,
        singleLine = singleLine,
        readOnly = readOnly,
        textStyle = textStyle.copy(color = colors.primaryText),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedBorderColor = colors.primaryText.copy(alpha = 0.84f),
            unfocusedBorderColor = colors.hairline.copy(alpha = if (colors.isDark) 0.90f else 0.98f),
            errorBorderColor = colors.expense,
            focusedLabelColor = colors.primaryText,
            unfocusedLabelColor = colors.secondaryText,
            cursorColor = colors.primaryText,
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    )
}
