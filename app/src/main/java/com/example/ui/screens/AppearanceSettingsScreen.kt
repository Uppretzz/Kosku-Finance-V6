package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.ThemeMode

@Composable
fun AppearanceSettingsScreen(
    appearance: AppearancePreferences,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSetAnimationsEnabled: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.appearanceAndTheme,
            subtitle = strings.motionAndAnimations,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    testTag = "appearance_back_button",
                )
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(strings.themeModeTitle, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                Text(
                    text = strings.themePreservesGlassHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                )
            }

            item {
                val options = listOf(
                    Triple(ThemeMode.SYSTEM, strings.themeFollowSystem, Icons.Rounded.BrightnessAuto),
                    Triple(ThemeMode.DARK, strings.themeDarkMode, Icons.Rounded.DarkMode),
                    Triple(ThemeMode.LIGHT, strings.themeLightMode, Icons.Rounded.LightMode),
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { (mode, label, icon) ->
                        val selected = appearance.themeMode == mode
                        GlassCard(
                            onClick = { onSelectThemeMode(mode) },
                            testTag = "theme_option_${mode.name}",
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(icon, contentDescription = label, tint = colors.primaryText)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = colors.income)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(strings.motionAndAnimations, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            }

            item {
                GlassCard(testTag = "animations_toggle_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.enableAnimations, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (appearance.animationsEnabled) strings.animationsOnDesc else strings.animationsReducedDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = appearance.animationsEnabled,
                            onCheckedChange = onSetAnimationsEnabled,
                        )
                    }
                }
            }
        }
    }
}
