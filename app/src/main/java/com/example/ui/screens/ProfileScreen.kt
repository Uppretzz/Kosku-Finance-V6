package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserProfileState
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters

@Composable
fun ProfileScreen(
    userProfile: UserProfileState,
    totalBalance: Long,
    walletCount: Int,
    transactionCount: Int,
    wishlistCount: Int,
    onOpenSettings: () -> Unit,
    onOpenWallets: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenBackupRestore: () -> Unit,
    onUpdateProfile: (name: String, age: Int) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar with Liquid Glass Settings gear button on top-right
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(strings.profileTitle, style = MaterialTheme.typography.headlineMedium, color = colors.primaryText)
                        Text(strings.profileSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                    }
                    GlassIconButton(
                        onClick = onOpenSettings,
                        icon = Icons.Rounded.Settings,
                        contentDescription = strings.openSettingsLabel,
                        testTag = "profile_settings_gear_button",
                    )
                }
            }

            // User Identity Card
            item {
                GlassCard(testTag = "profile_user_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val avatarShape = squircleShape(60.dp)
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(avatarShape)
                                .background(colors.secondaryBg)
                                .border(0.8.dp, colors.hairline.copy(alpha = 0.6f), avatarShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = strings.profileTitle,
                                tint = colors.primaryText,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.name.ifBlank { "KosKu User" },
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.primaryText,
                            )
                            Text(
                                text = if (userProfile.age > 0) "${userProfile.age} ${strings.yearsOldSuffix}" else "-",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                            )
                        }
                        GlassButton(
                            onClick = { showEditProfileDialog = true },
                            isPrimary = false,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            testTag = "edit_profile_button",
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = strings.editProfile, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.editButton)
                        }
                    }
                }
            }

            // Financial Overview Card
            item {
                GlassCard(testTag = "profile_overview_card") {
                    Text(strings.financialOverview, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatRupiah(totalBalance),
                        style = MonoAmountTitle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                        color = colors.primaryText,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(strings.activeWalletsCount, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text("$walletCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.recordedTransactionsCount, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text("$transactionCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.activeWishlistCount, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text("$wishlistCount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(strings.shortcutsHeader, style = MaterialTheme.typography.labelLarge, color = colors.secondaryText)
            }

            item {
                ProfileShortcutCard(
                    title = strings.balanceAndWallets,
                    subtitle = strings.cashAndDigitalBreakdown,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    onClick = onOpenWallets,
                    testTag = "profile_wallets_shortcut",
                )
            }
            item {
                ProfileShortcutCard(
                    title = strings.budgetManagementTitle,
                    subtitle = strings.monthlyAndCategoryLimits,
                    icon = Icons.Rounded.DonutLarge,
                    onClick = onOpenBudgets,
                    testTag = "profile_budgets_shortcut",
                )
            }
            item {
                ProfileShortcutCard(
                    title = strings.wishlistTitle,
                    subtitle = strings.wishlistSubtitle,
                    icon = Icons.Rounded.Savings,
                    onClick = onOpenWishlist,
                    testTag = "profile_wishlist_shortcut",
                )
            }
            item {
                ProfileShortcutCard(
                    title = strings.backupAndRestoreTitle,
                    subtitle = strings.backupSubtitle,
                    icon = Icons.Rounded.Backup,
                    onClick = onOpenBackupRestore,
                    testTag = "profile_backup_shortcut",
                )
            }
        }
    }

    var nameInput by remember { mutableStateOf(userProfile.name) }
    var ageInput by remember { mutableStateOf(if (userProfile.age > 0) userProfile.age.toString() else "") }
    var error by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(showEditProfileDialog, userProfile) {
        if (showEditProfileDialog) {
            nameInput = userProfile.name
            ageInput = if (userProfile.age > 0) userProfile.age.toString() else ""
            error = null
        }
    }

    GlassDialog(
        visible = showEditProfileDialog,
        onDismissRequest = { showEditProfileDialog = false },
        title = strings.editProfileTitle,
    ) {
        GlassInputField(
            value = nameInput,
            onValueChange = {
                nameInput = it
                error = null
            },
            label = strings.userNameLabel,
            placeholder = strings.userNamePlaceholder,
            testTag = "profile_edit_name_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = ageInput,
            onValueChange = {
                ageInput = it.filter { c -> c.isDigit() }.take(3)
                error = null
            },
            label = strings.userAgeLabel,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "profile_edit_age_input",
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = { showEditProfileDialog = false }, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    val cleanName = nameInput.trim()
                    val age = ageInput.toIntOrNull()
                    if (cleanName.isEmpty()) {
                        error = strings.nameRequiredError
                        return@GlassButton
                    }
                    if (age == null || age !in 1..120) {
                        error = strings.validAgeError
                        return@GlassButton
                    }
                    onUpdateProfile(cleanName, age)
                    showEditProfileDialog = false
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "profile_edit_save_button",
            ) {
                Text(strings.saveButton)
            }
        }
    }
}

@Composable
private fun ProfileShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = LocalKosKuColors.current
    GlassCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        testTag = testTag,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val badgeShape = squircleShape(38.dp)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(badgeShape)
                    .background(colors.secondaryBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = colors.primaryText, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.mutedText)
        }
    }
}
