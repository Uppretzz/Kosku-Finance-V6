package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionType
import com.example.ui.BudgetProgressItem
import com.example.ui.components.AnimatedGlassModalHost
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.SelectableGlassChip
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.util.Formatters

@Composable
fun BudgetsScreen(
    budgetProgressList: List<BudgetProgressItem>,
    categories: List<CategoryEntity>,
    onBack: () -> Unit,
    onSaveBudget: (
        existingId: Long?,
        name: String,
        categoryId: Long?,
        limitAmount: Long,
        yearMonth: String,
        notify80: Boolean,
        notify100: Boolean,
    ) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var showBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }

    var hasNotifPerm by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasNotifPerm = granted
    }

    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassAppBar(
            title = strings.budgetManagementTitle,
            subtitle = strings.monthlyAndCategoryLimits,
            navigationIcon = {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.closeButton,
                    testTag = "budgets_back_button",
                )
            },
            actions = {
                GlassIconButton(
                    onClick = { showBudgetDialog = true },
                    icon = Icons.Rounded.Add,
                    contentDescription = strings.newBudgetTitle,
                    testTag = "add_budget_button",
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
            if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(squircleShape(36.dp))
                                    .background(colors.secondaryBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = colors.primaryText, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.allowNotificationsTitle, style = MaterialTheme.typography.titleMedium)
                                Text(strings.allowNotificationsSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GlassButton(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                isPrimary = true,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(strings.allowButton)
                            }
                        }
                    }
                }
            }

            if (budgetProgressList.isEmpty()) {
                item {
                    GlassCard(testTag = "budgets_empty_state") {
                        Text(strings.noBudgetsConfigured, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.noBudgetsDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassButton(
                            onClick = { showBudgetDialog = true },
                            isPrimary = true,
                            testTag = "create_first_budget_button",
                        ) {
                            Text(strings.createBudget)
                        }
                    }
                }
            } else {
                items(budgetProgressList, key = { it.budget.id }) { item ->
                    val statusColor = when {
                        item.percentage >= 100 -> colors.expense
                        item.percentage >= 80 -> colors.warning
                        else -> colors.income
                    }
                    val statusBadge = when {
                        item.percentage > 100 -> strings.above100Status(item.percentage)
                        item.percentage == 100 -> strings.reached100Status
                        item.percentage >= 80 -> strings.warning80Status(item.percentage)
                        else -> strings.usedPercentStatus(item.percentage)
                    }
                    val scopeLabel = if (item.budget.categoryId == null) {
                        strings.monthlyTotalScope
                    } else {
                        strings.localizeCategoryName(item.categoryName)
                    }

                    GlassCard(testTag = "budget_card_${item.budget.id}") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.budget.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "$scopeLabel • ${item.budget.yearMonth}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText,
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { editingBudget = item.budget },
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.editButton, tint = colors.secondaryText)
                                }
                                IconButton(
                                    onClick = { onDeleteBudget(item.budget) },
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteButton, tint = colors.expense)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(colors.secondaryBg),
                        ) {
                            val fillFraction = (item.percentage / 100f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(statusColor),
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(strings.usedLabel, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                Text(Formatters.formatRupiah(item.spentAmount), style = MonoAmountBody)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.statusLabel, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                Text(statusBadge, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = statusColor)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.remainingLabel, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                Text(
                                    text = Formatters.formatRupiah(item.remainingAmount),
                                    style = MonoAmountBody,
                                    color = if (item.remainingAmount < 0L) colors.expense else colors.primaryText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val dialogTarget: Pair<Boolean, BudgetEntity?>? = when {
        editingBudget != null -> true to editingBudget
        showBudgetDialog -> false to null
        else -> null
    }
    AnimatedGlassModalHost(targetState = dialogTarget) { (_, targetBudget), visible, onExitFinished ->
        BudgetFormDialog(
            existing = targetBudget,
            expenseCategories = categories.filter { it.type == TransactionType.EXPENSE },
            onDismiss = {
                showBudgetDialog = false
                editingBudget = null
            },
            onSave = { name, catId, limit, ym, n80, n100 ->
                onSaveBudget(targetBudget?.id, name, catId, limit, ym, n80, n100)
                showBudgetDialog = false
                editingBudget = null
            },
            visible = visible,
            onExitFinished = onExitFinished,
        )
    }
}

@Composable
private fun BudgetFormDialog(
    existing: BudgetEntity?,
    expenseCategories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (name: String, catId: Long?, limit: Long, ym: String, n80: Boolean, n100: Boolean) -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val (curY, curM) = remember { Formatters.currentYearMonth() }
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var selectedCategoryId by remember(existing) { mutableStateOf(existing?.categoryId) }
    var limitText by remember(existing) { mutableStateOf(existing?.limitAmount?.toString() ?: "") }
    val yearMonth = remember(existing) { existing?.yearMonth ?: Formatters.yearMonthKey(curY, curM) }
    var notify80 by remember(existing) { mutableStateOf(existing?.notifyAt80 ?: true) }
    var notify100 by remember(existing) { mutableStateOf(existing?.notifyAt100 ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    GlassDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        onExitFinished = onExitFinished,
        title = if (existing != null) strings.editBudgetTitle else "${strings.newBudgetTitle} ($yearMonth)",
    ) {
        GlassInputField(
            value = name,
            onValueChange = { name = it },
            label = strings.budgetNameLabel,
            placeholder = strings.monthlyTotalScope,
            testTag = "budget_name_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = limitText,
            onValueChange = {
                limitText = it.filter { c -> c.isDigit() }.take(13)
                error = null
            },
            label = strings.limitAmountLabel,
            prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "budget_limit_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(strings.scopeLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectableGlassChip(
                label = strings.monthlyTotalScope,
                selected = selectedCategoryId == null,
                onClick = { selectedCategoryId = null },
                yieldToParentScroll = true,
            )
            expenseCategories.forEach { cat ->
                val catLabel = strings.localizeCategoryName(cat.name)
                SelectableGlassChip(
                    label = catLabel,
                    selected = selectedCategoryId == cat.id,
                    onClick = {
                        selectedCategoryId = cat.id
                        if (name.isBlank()) name = catLabel
                    },
                    yieldToParentScroll = true,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(strings.alert80Label, style = MaterialTheme.typography.bodyMedium)
            Switch(checked = notify80, onCheckedChange = { notify80 = it })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(strings.alert100Label, style = MaterialTheme.typography.bodyMedium)
            Switch(checked = notify100, onCheckedChange = { notify100 = it })
        }

        if (error != null) {
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = onDismiss, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    val limit = limitText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (limit <= 0L) {
                        error = strings.amountError
                        return@GlassButton
                    }
                    onSave(name.ifBlank { strings.monthlyTotalScope }, selectedCategoryId, limit, yearMonth, notify80, notify100)
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "save_budget_button",
            ) {
                Text(strings.saveButton)
            }
        }
    }
}
