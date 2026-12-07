package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionType
import com.example.data.preferences.BackupPreferences
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.GlassNavItem
import com.example.ui.components.GlassNavigationBar
import com.example.ui.components.SelectableGlassChip
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    appearance: AppearancePreferences,
    backupPrefs: BackupPreferences,
    isPinEnabled: Boolean,
    demoModeActive: Boolean,
    categories: List<CategoryEntity>,
    onBack: () -> Unit,
    onOpenGlassCustomizer: () -> Unit,
    onOpenAppearance: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSetPageTransitionSpeed: (Float) -> Unit,
    onSetIndicatorTransitionSpeed: (Float) -> Unit,
    onSetBottomNavRadius: (Float) -> Unit,
    onSetIndicatorRadius: (Float) -> Unit,
    onSetShowSplashScreen: (Boolean) -> Unit,
    onSetSplashDuration: (Float) -> Unit,
    onSetSplashTransitionDuration: (Int) -> Unit,
    onPreviewSplash: () -> Unit,
    onResetSplashSettings: () -> Unit,
    onSetConfettiEnabled: (Boolean) -> Unit,
    onSetConfettiIntensity: (Float) -> Unit,
    onOpenBackupRestore: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSavings: () -> Unit,
    onCreateCategory: (name: String, type: String) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onSetPin: (String) -> Unit,
    onRemovePin: () -> Unit,
    onActivateDemoMode: () -> Unit,
    onClearAllData: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var showCategoriesDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showResetSplashConfirm by remember { mutableStateOf(false) }
    var previewNavIdx by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.settingsTitle,
            subtitle = strings.settingsSubtitle,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    testTag = "settings_back_button",
                )
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("settings_lazy_column"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Language Setting (Bahasa Indonesia & English)
                item {
                    Text(strings.designAndExperienceSection, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    GlassCard(testTag = "settings_language_card") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(squircleShape(38.dp))
                                    .background(colors.secondaryBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = strings.languageSettingTitle, tint = colors.primaryText, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(strings.languageSettingTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SelectableGlassChip(
                                label = strings.languageIndonesianName,
                                selected = appearance.language == AppLanguage.INDONESIAN,
                                onClick = { onSelectLanguage(AppLanguage.INDONESIAN) },
                                modifier = Modifier.weight(1f),
                                testTag = "lang_option_id",
                            )
                            SelectableGlassChip(
                                label = strings.languageEnglishName,
                                selected = appearance.language == AppLanguage.ENGLISH,
                                onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                                modifier = Modifier.weight(1f),
                                testTag = "lang_option_en",
                            )
                        }
                    }
                }

                item {
                    SettingsRowCard(
                        title = strings.liquidGlassCustomization,
                        subtitle = "Button (${(appearance.buttonGlass.blurIntensity * 100).roundToInt()}%) • Surface (${(appearance.surfaceGlass.blurIntensity * 100).roundToInt()}%) • Indicator (${(appearance.indicatorGlass.blurIntensity * 100).roundToInt()}%)",
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onOpenGlassCustomizer,
                        testTag = "settings_liquid_glass",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.appearanceAndTheme,
                        subtitle = "${appearance.themeMode.name.lowercase().replaceFirstChar { it.uppercase() }} • ${if (appearance.animationsEnabled) strings.animationsOnDesc else strings.animationsReducedDesc}",
                        icon = Icons.Rounded.Palette,
                        onClick = onOpenAppearance,
                        testTag = "settings_appearance",
                    )
                }

                // Animation, Navigation & Splash Settings + Live Preview
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.animationsAndNavSection, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    GlassCard(testTag = "settings_navigation_animation_card") {
                        val previewItems = listOf(
                            GlassNavItem("p0", strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "preview_nav_0"),
                            GlassNavItem("p1", strings.navCalendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "preview_nav_1"),
                            GlassNavItem("p2", strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "preview_nav_2"),
                        )

                        Text(strings.livePreviewTitle, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                        GlassNavigationBar(
                            items = previewItems,
                            currentRoute = previewItems[previewNavIdx].route,
                            onSelect = { item -> previewNavIdx = previewItems.indexOf(item).coerceAtLeast(0) },
                            navCornerRadiusDp = appearance.bottomNavRadiusDp,
                            indicatorCornerRadiusDp = appearance.indicatorRadiusDp,
                            indicatorSpeed = appearance.indicatorTransitionSpeed,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingSliderRow(
                            label = strings.pageTransitionSpeedLabel,
                            valueLabel = "${appearance.pageTransitionDurationMs()} ms",
                            value = appearance.pageTransitionSpeed,
                            valueRange = 0f..1f,
                            onValueChange = onSetPageTransitionSpeed,
                            testTag = "slider_page_transition_speed",
                        )
                        SettingSliderRow(
                            label = strings.indicatorTransitionSpeedLabel,
                            valueLabel = "${(appearance.indicatorTransitionSpeed * 100).roundToInt()}%",
                            value = appearance.indicatorTransitionSpeed,
                            valueRange = 0f..1f,
                            onValueChange = onSetIndicatorTransitionSpeed,
                            testTag = "slider_indicator_transition_speed",
                        )
                        SettingSliderRow(
                            label = strings.bottomNavRadiusLabel,
                            valueLabel = "${appearance.bottomNavRadiusDp.roundToInt()} dp",
                            value = appearance.bottomNavRadiusDp,
                            valueRange = 8f..36f,
                            onValueChange = onSetBottomNavRadius,
                            testTag = "slider_bottom_nav_radius",
                        )
                        SettingSliderRow(
                            label = strings.indicatorRadiusLabel,
                            valueLabel = "${appearance.indicatorRadiusDp.roundToInt()} dp",
                            value = appearance.indicatorRadiusDp,
                            valueRange = 6f..28f,
                            onValueChange = onSetIndicatorRadius,
                            testTag = "slider_indicator_radius",
                        )
                    }
                }

                // Dedicated Splash Screen Settings
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.splashScreenSectionTitle, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    GlassCard(testTag = "settings_splash_card") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(squircleShape(38.dp))
                                        .background(colors.secondaryBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Slideshow,
                                        contentDescription = strings.showSplashScreenTitle,
                                        tint = colors.primaryText,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.showSplashScreenTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(strings.showSplashScreenDesc, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = appearance.showSplashScreen,
                                onCheckedChange = onSetShowSplashScreen,
                                modifier = Modifier.testTag("settings_show_splash_switch"),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val durationSeconds = appearance.splashDurationSeconds.coerceIn(3.0f, 6.0f)
                        val durationText = if ((durationSeconds * 10f).roundToInt() % 10 == 0) {
                            "${durationSeconds.roundToInt()} ${strings.secondsSuffix}"
                        } else {
                            "${String.format(Locale.US, "%.1f", durationSeconds)} ${strings.secondsSuffix}"
                        }
                        SettingSliderRow(
                            label = strings.splashDurationLabel,
                            valueLabel = durationText,
                            value = durationSeconds,
                            valueRange = 3.0f..6.0f,
                            steps = 5,
                            onValueChange = { raw ->
                                val snapped = ((raw * 2f).roundToInt() / 2f).coerceIn(3.0f, 6.0f)
                                onSetSplashDuration(snapped)
                            },
                            testTag = "slider_splash_duration",
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val transitionMs = appearance.splashTransitionDurationMs.coerceIn(300, 2000)
                        val locale = if (strings.language == AppLanguage.INDONESIAN) {
                            Locale.forLanguageTag("id-ID")
                        } else {
                            Locale.US
                        }
                        val formattedMs = NumberFormat.getIntegerInstance(locale).format(transitionMs)
                        val speedDescriptor = when {
                            transitionMs <= 500 -> strings.splashSpeedVeryFast
                            transitionMs <= 800 -> strings.splashSpeedFast
                            transitionMs <= 1100 -> strings.splashSpeedNormal
                            transitionMs <= 1400 -> strings.splashSpeedSlow
                            transitionMs <= 1700 -> strings.splashSpeedVerySlow
                            else -> strings.splashSpeedExtraSlow
                        }
                        SettingSliderRow(
                            label = strings.splashTransitionDurationLabel,
                            valueLabel = "$formattedMs ms • $speedDescriptor",
                            value = transitionMs.toFloat(),
                            valueRange = 300f..2000f,
                            steps = 16,
                            onValueChange = { raw ->
                                val snapped = ((raw / 100f).roundToInt() * 100).coerceIn(300, 2000)
                                onSetSplashTransitionDuration(snapped)
                            },
                            testTag = "slider_splash_transition_duration",
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        GlassButton(
                            onClick = onPreviewSplash,
                            isPrimary = true,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "preview_splash_button",
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.previewSplashButton)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        GlassButton(
                            onClick = { showResetSplashConfirm = true },
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "reset_splash_settings_button",
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.resetSplashButton)
                        }
                    }
                }

                // Celebration & Confetti Settings
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.celebrationSectionTitle, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    GlassCard(testTag = "settings_celebration_card") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(squircleShape(38.dp))
                                        .background(colors.secondaryBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Celebration,
                                        contentDescription = strings.enableConfettiTitle,
                                        tint = colors.primaryText,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.enableConfettiTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(strings.enableConfettiDesc, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = appearance.confettiEnabled,
                                onCheckedChange = onSetConfettiEnabled,
                                modifier = Modifier.testTag("settings_confetti_switch"),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SettingSliderRow(
                            label = strings.confettiIntensityLabel,
                            valueLabel = "${(appearance.confettiIntensity * 100f).roundToInt()}%",
                            value = appearance.confettiIntensity,
                            valueRange = 0.25f..1.0f,
                            enabled = appearance.confettiEnabled,
                            onValueChange = onSetConfettiIntensity,
                            testTag = "slider_confetti_intensity",
                        )
                    }
                }

                // Financial Modules
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.financialModulesSection, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    SettingsRowCard(
                        title = strings.balanceAndWallets,
                        subtitle = strings.cashAndDigitalBreakdown,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        onClick = onOpenWallets,
                        testTag = "settings_wallets",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.budgetManagementTitle,
                        subtitle = strings.monthlyAndCategoryLimits,
                        icon = Icons.Rounded.DonutLarge,
                        onClick = onOpenBudgets,
                        testTag = "settings_budgets",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.wishlistTitle,
                        subtitle = strings.wishlistSubtitle,
                        icon = Icons.Rounded.Savings,
                        onClick = onOpenSavings,
                        testTag = "settings_savings",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.customCategoriesTitle,
                        subtitle = "${categories.size}",
                        icon = Icons.Rounded.Category,
                        onClick = { showCategoriesDialog = true },
                        testTag = "settings_categories",
                    )
                }

                // Backup, Security & Data
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.backupSecuritySection, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
                }
                item {
                    SettingsRowCard(
                        title = strings.backupAndRestoreTitle,
                        subtitle = "${backupPrefs.lastBackupStatus}",
                        icon = Icons.Rounded.Backup,
                        onClick = onOpenBackupRestore,
                        testTag = "settings_backup_restore",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.appLockPinTitle,
                        subtitle = if (isPinEnabled) "PIN Active" else "PIN Off",
                        icon = Icons.Rounded.Lock,
                        onClick = { showPinDialog = true },
                        testTag = "settings_pin_lock",
                    )
                }
                item {
                    SettingsRowCard(
                        title = if (demoModeActive) strings.clearDemoData else strings.loadDemoDataTitle,
                        subtitle = strings.demoModeSubtitle,
                        icon = Icons.Rounded.Science,
                        onClick = {
                            if (demoModeActive) showResetConfirm = true else onActivateDemoMode()
                        },
                        testTag = "settings_demo_mode",
                    )
                }
                item {
                    SettingsRowCard(
                        title = strings.resetLedgerTitle,
                        subtitle = strings.resetLedgerConfirmBody,
                        icon = Icons.Rounded.DeleteForever,
                        onClick = { showResetConfirm = true },
                        isDestructive = true,
                        testTag = "settings_reset_data",
                    )
                }
            }
        }
    }

    CategoriesManagerDialog(
        visible = showCategoriesDialog,
        categories = categories,
        onDismiss = { showCategoriesDialog = false },
        onAdd = onCreateCategory,
        onDelete = onDeleteCategory,
    )

    PinSetupDialog(
        visible = showPinDialog,
        isPinEnabled = isPinEnabled,
        onDismiss = { showPinDialog = false },
        onSavePin = { pin ->
            onSetPin(pin)
            showPinDialog = false
        },
        onDisablePin = {
            onRemovePin()
            showPinDialog = false
        },
    )

    GlassDialog(
        visible = showResetConfirm,
        onDismissRequest = { showResetConfirm = false },
        title = strings.resetLedgerConfirmTitle,
    ) {
        Text(
            text = strings.resetLedgerConfirmBody,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = { showResetConfirm = false }, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    onClearAllData()
                    showResetConfirm = false
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "confirm_reset_data_button",
            ) {
                Text(strings.resetButton)
            }
        }
    }

    GlassDialog(
        visible = showResetSplashConfirm,
        onDismissRequest = { showResetSplashConfirm = false },
        title = strings.resetSplashConfirmTitle,
    ) {
        Text(
            text = strings.resetSplashConfirmBody,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.secondaryText,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(
                onClick = { showResetSplashConfirm = false },
                isPrimary = false,
                modifier = Modifier.weight(1f),
                testTag = "cancel_reset_splash_button",
            ) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    onResetSplashSettings()
                    showResetSplashConfirm = false
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "confirm_reset_splash_button",
            ) {
                Text(strings.resetButton)
            }
        }
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String,
    enabled: Boolean = true,
    steps: Int = 0,
) {
    val colors = LocalKosKuColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(valueLabel, style = MonoAmountBody, color = colors.secondaryText)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    testTag: String? = null,
) {
    val colors = LocalKosKuColors.current
    GlassCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        testTag = testTag,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(squircleShape(38.dp))
                    .background(if (isDestructive) colors.expense.copy(alpha = 0.12f) else colors.secondaryBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isDestructive) colors.expense else colors.primaryText,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDestructive) colors.expense else colors.primaryText,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.mutedText,
            )
        }
    }
}

@Composable
private fun CategoriesManagerDialog(
    visible: Boolean,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit,
    onDelete: (CategoryEntity) -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var newName by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(TransactionType.EXPENSE) }

    androidx.compose.runtime.LaunchedEffect(visible) {
        if (visible) {
            newName = ""
        }
    }

    GlassDialog(visible = visible, onDismissRequest = onDismiss, title = strings.customCategoriesTitle) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SelectableGlassChip(
                label = strings.filterExpense,
                selected = newType == TransactionType.EXPENSE,
                onClick = { newType = TransactionType.EXPENSE },
                modifier = Modifier.weight(1f),
            )
            SelectableGlassChip(
                label = strings.filterIncome,
                selected = newType == TransactionType.INCOME,
                onClick = { newType = TransactionType.INCOME },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassInputField(
                value = newName,
                onValueChange = { newName = it },
                label = strings.categoryNameLabel,
                modifier = Modifier.weight(1f),
            )
            GlassButton(
                onClick = {
                    if (newName.isNotBlank()) {
                        onAdd(newName.trim(), newType)
                        newName = ""
                    }
                },
                isPrimary = true,
            ) { Text(strings.addButton) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        val customOnes = categories.filter { it.isCustom && it.type == newType }
        customOnes.forEach { cat ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(cat.name, style = MaterialTheme.typography.bodyMedium)
                GlassButton(
                    onClick = { onDelete(cat) },
                    isPrimary = false,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                ) { Text(strings.deleteButton, color = colors.expense) }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        GlassButton(onClick = onDismiss, isPrimary = false, modifier = Modifier.fillMaxWidth()) {
            Text(strings.doneButton)
        }
    }
}

@Composable
private fun PinSetupDialog(
    visible: Boolean,
    isPinEnabled: Boolean,
    onDismiss: () -> Unit,
    onSavePin: (String) -> Unit,
    onDisablePin: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var pinInput by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(visible) {
        if (visible) {
            pinInput = ""
            error = null
        }
    }

    GlassDialog(visible = visible, onDismissRequest = onDismiss, title = strings.appLockPinTitle) {
        GlassInputField(
            value = pinInput,
            onValueChange = {
                pinInput = it.filter { c -> c.isDigit() }.take(6)
                error = null
            },
            label = "PIN (4-6)",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            visualTransformation = PasswordVisualTransformation(),
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (isPinEnabled) {
                GlassButton(onClick = onDisablePin, isPrimary = false, modifier = Modifier.weight(1f)) {
                    Text(strings.deleteButton, color = colors.expense)
                }
            } else {
                GlassButton(onClick = onDismiss, isPrimary = false, modifier = Modifier.weight(1f)) {
                    Text(strings.cancelButton)
                }
            }
            GlassButton(
                onClick = {
                    if (pinInput.length < 4) {
                        error = "4-6 digits"
                    } else {
                        onSavePin(pinInput)
                    }
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
            ) {
                Text(strings.saveButton)
            }
        }
    }
}
