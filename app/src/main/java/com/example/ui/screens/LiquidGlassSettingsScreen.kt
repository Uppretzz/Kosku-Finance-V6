package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.BackdropStageBoundsRef
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassBackdropKind
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassNavItem
import com.example.ui.components.GlassNavigationBar
import com.example.ui.components.LocalBackdropStageBounds
import com.example.ui.components.LocalGlassBackdropKind
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.GlassLayerConfig
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import kotlin.math.roundToInt

@Composable
fun LiquidGlassSettingsScreen(
    appearance: AppearancePreferences,
    onUpdateButtonGlass: (GlassLayerConfig) -> Unit,
    onUpdateSurfaceGlass: (GlassLayerConfig) -> Unit,
    onUpdateIndicatorGlass: (GlassLayerConfig) -> Unit,
    onResetButtonGlass: () -> Unit,
    onResetSurfaceGlass: () -> Unit,
    onResetIndicatorGlass: () -> Unit,
    onResetAllGlass: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val btn = appearance.buttonGlass
    val surf = appearance.surfaceGlass
    val indicator = appearance.indicatorGlass
    var previewIndicatorIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.liquidGlassCustomization,
            subtitle = "${strings.buttonGlassTitle}, ${strings.surfaceGlassTitle} & Page Indicator",
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    testTag = "glass_back_button",
                )
            },
            actions = {
                GlassIconButton(
                    onClick = onResetAllGlass,
                    icon = Icons.Rounded.RestartAlt,
                    contentDescription = strings.resetAllGlass,
                    testTag = "reset_all_glass_icon",
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .testTag("liquid_glass_settings_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Live Preview Stage with high-contrast stripes & circles so blur + refraction warp visibly
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.livePreviewTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                    val previewStageRef = remember { BackdropStageBoundsRef() }
                    CompositionLocalProvider(
                        LocalGlassBackdropKind provides GlassBackdropKind.PREVIEW_STAGE,
                        LocalBackdropStageBounds provides previewStageRef,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .onGloballyPositioned { coords ->
                                    previewStageRef.originInRoot = coords.positionInRoot()
                                    previewStageRef.width = coords.size.width.toFloat()
                                    previewStageRef.height = coords.size.height.toFloat()
                                },
                        ) {
                            PreviewStageBackdrop(
                                isDark = colors.isDark,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp)),
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                GlassCard(
                                    contentPadding = PaddingValues(14.dp),
                                    testTag = "live_preview_surface_card",
                                ) {
                                    Text(strings.surfaceGlassPreviewTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(strings.surfaceGlassPreviewDesc, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GlassButton(
                                        onClick = {},
                                        isPrimary = true,
                                        modifier = Modifier.weight(1f),
                                        testTag = "live_preview_primary_button",
                                    ) {
                                        Text(strings.primaryButtonGlassLabel)
                                    }
                                    GlassIconButton(
                                        onClick = {},
                                        icon = Icons.Rounded.Add,
                                        contentDescription = "Preview Icon Button",
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section A: Button Liquid Glass
            item {
                GlassLayerEditorCard(
                    title = "A. ${strings.buttonGlassTitle}",
                    subtitle = strings.buttonGlassSubtitle,
                    blurLabel = strings.blurIntensityLabel,
                    config = btn,
                    onConfigChange = onUpdateButtonGlass,
                    onReset = onResetButtonGlass,
                    resetButtonText = strings.resetButtonGlass,
                    tagPrefix = "button_glass",
                    showDepthSlider = false,
                )
            }

            // Section B: Surface Liquid Glass
            item {
                GlassLayerEditorCard(
                    title = "B. ${strings.surfaceGlassTitle}",
                    subtitle = strings.surfaceGlassSubtitle,
                    blurLabel = strings.backgroundBlurLabel,
                    config = surf,
                    onConfigChange = onUpdateSurfaceGlass,
                    onReset = onResetSurfaceGlass,
                    resetButtonText = strings.resetSurfaceGlass,
                    tagPrefix = "surface_glass",
                    showDepthSlider = false,
                )
            }

            // Section C: Page Indicator Liquid Glass + Interactive Live Indicator Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassCard(testTag = "live_indicator_preview_card") {
                        Text(strings.indicatorPreviewTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(strings.indicatorPreviewHint, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        Spacer(modifier = Modifier.height(10.dp))

                        val indicatorStageRef = remember { BackdropStageBoundsRef() }
                        val previewNavItems = remember(strings) {
                            listOf(
                                GlassNavItem("ind_0", strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "ind_preview_tab_0"),
                                GlassNavItem("ind_1", strings.navCalendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "ind_preview_tab_1"),
                                GlassNavItem("ind_2", strings.navReports, Icons.Filled.Assessment, Icons.Outlined.Assessment, "ind_preview_tab_2"),
                                GlassNavItem("ind_3", strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "ind_preview_tab_3"),
                            )
                        }
                        CompositionLocalProvider(
                            LocalGlassBackdropKind provides GlassBackdropKind.PREVIEW_STAGE,
                            LocalBackdropStageBounds provides indicatorStageRef,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        indicatorStageRef.originInRoot = coords.positionInRoot()
                                        indicatorStageRef.width = coords.size.width.toFloat()
                                        indicatorStageRef.height = coords.size.height.toFloat()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                PreviewStageBackdrop(
                                    isDark = colors.isDark,
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clip(RoundedCornerShape(24.dp)),
                                )
                                Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 14.dp)) {
                                    GlassNavigationBar(
                                        items = previewNavItems,
                                        currentRoute = previewNavItems[previewIndicatorIdx].route,
                                        onSelect = { chosen ->
                                            previewIndicatorIdx = previewNavItems.indexOf(chosen).coerceAtLeast(0)
                                        },
                                        navCornerRadiusDp = appearance.bottomNavRadiusDp,
                                        indicatorCornerRadiusDp = appearance.indicatorRadiusDp,
                                        indicatorSpeed = appearance.indicatorTransitionSpeed,
                                        modifier = Modifier.testTag("live_preview_indicator_bar"),
                                    )
                                }
                            }
                        }
                    }

                    GlassLayerEditorCard(
                        title = "C. ${strings.indicatorGlassTitle}",
                        subtitle = strings.indicatorGlassSubtitle,
                        blurLabel = strings.backgroundBlurLabel,
                        config = indicator,
                        onConfigChange = onUpdateIndicatorGlass,
                        onReset = onResetIndicatorGlass,
                        resetButtonText = strings.resetIndicatorGlass,
                        tagPrefix = "indicator_glass",
                        showDepthSlider = true,
                    )
                }
            }

            item {
                GlassButton(
                    onClick = onResetAllGlass,
                    isPrimary = false,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_all_glass_button",
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.resetAllGlass)
                }
            }
        }
    }
}

@Composable
private fun PreviewStageBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    Canvas(modifier = modifier) {
        drawRect(if (isDark) Color(0xFF0A0C0F) else Color(0xFFE4E8EE))
        val stripeColor = if (isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.14f)
        for (x in -size.height.toInt()..size.width.toInt() step 32) {
            drawLine(
                color = stripeColor,
                start = Offset(x.toFloat(), 0f),
                end = Offset(x + size.height, size.height),
                strokeWidth = 7f,
            )
        }
        drawCircle(
            color = if (isDark) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.18f),
            radius = size.height * 0.40f,
            center = Offset(size.width * 0.78f, size.height * 0.34f),
        )
    }
}

@Composable
private fun GlassLayerEditorCard(
    title: String,
    subtitle: String,
    blurLabel: String,
    config: GlassLayerConfig,
    onConfigChange: (GlassLayerConfig) -> Unit,
    onReset: () -> Unit,
    resetButtonText: String,
    tagPrefix: String,
    showDepthSlider: Boolean = false,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current

    GlassCard(testTag = "${tagPrefix}_editor_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
            }
            Switch(
                checked = config.enabled,
                onCheckedChange = { onConfigChange(config.copy(enabled = it)) },
                modifier = Modifier.testTag("${tagPrefix}_enabled_switch"),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        GlassPercentSlider(
            label = strings.transparencyLabel,
            value = config.transparency,
            enabled = config.enabled,
            onValueChange = { onConfigChange(config.copy(transparency = it)) },
            testTag = "${tagPrefix}_transparency_slider",
        )
        GlassPercentSlider(
            label = blurLabel,
            value = config.blurIntensity,
            enabled = config.enabled,
            onValueChange = { onConfigChange(config.copy(blurIntensity = it)) },
            testTag = "${tagPrefix}_blur_slider",
        )
        GlassPercentSlider(
            label = strings.refractionLabel,
            value = config.refractionIntensity,
            enabled = config.enabled,
            onValueChange = { onConfigChange(config.copy(refractionIntensity = it)) },
            testTag = "${tagPrefix}_refraction_slider",
        )
        GlassPercentSlider(
            label = strings.reflectionLabel,
            value = config.reflectionIntensity,
            enabled = config.enabled,
            onValueChange = { onConfigChange(config.copy(reflectionIntensity = it)) },
            testTag = "${tagPrefix}_reflection_slider",
        )
        if (showDepthSlider) {
            GlassPercentSlider(
                label = strings.glassDepthLabel,
                value = config.depthIntensity,
                enabled = config.enabled,
                onValueChange = { onConfigChange(config.copy(depthIntensity = it)) },
                testTag = "${tagPrefix}_depth_slider",
            )
        }
        GlassPercentSlider(
            label = strings.borderBrightnessLabel,
            value = config.borderBrightness,
            enabled = config.enabled,
            onValueChange = { onConfigChange(config.copy(borderBrightness = it)) },
            testTag = "${tagPrefix}_border_slider",
        )

        Spacer(modifier = Modifier.height(8.dp))
        GlassButton(
            onClick = onReset,
            isPrimary = false,
            modifier = Modifier.fillMaxWidth(),
            testTag = "${tagPrefix}_reset_button",
        ) {
            Text(resetButtonText)
        }
    }
}

@Composable
private fun GlassPercentSlider(
    label: String,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    testTag: String,
) {
    val colors = LocalKosKuColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${(value * 100f).roundToInt()}%", style = MonoAmountBody, color = colors.secondaryText)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            valueRange = 0f..1f,
            modifier = Modifier.testTag(testTag),
        )
    }
}
