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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.ui.BudgetProgressItem
import com.example.ui.DashboardSummary
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.TransactionItemCard
import com.example.ui.components.squircleShape
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.ui.theme.MonoAmountDisplay
import com.example.util.Formatters

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    budgetProgress: List<BudgetProgressItem>,
    savingsGoals: List<SavingsGoalEntity>,
    demoModeActive: Boolean,
    onSeeBalanceDetails: () -> Unit,
    onQuickActionTransaction: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenSavings: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onActivateDemoMode: () -> Unit,
    onClearDemoMode: () -> Unit,
    contentBottomPadding: PaddingValues,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val walletMap = wallets.associateBy { it.id }
    val categoryMap = categories.associateBy { it.id }
    val warningBudgets = budgetProgress.filter { it.percentage >= 80 }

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
                bottom = contentBottomPadding.calculateBottomPadding() + 88.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.primaryText,
                        )
                        Text(
                            text = if (demoModeActive) strings.demoModeSubtitle else strings.offlineLedgerSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                    GlassIconButton(
                        onClick = onSeeBalanceDetails,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = strings.balanceAndWallets,
                        testTag = "home_wallets_icon_button",
                    )
                }
            }

            // Hero Total Balance Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "home_total_balance_card",
                ) {
                    Text(
                        text = strings.totalBalanceLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.secondaryText,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatRupiah(summary.totalBalance),
                        style = MonoAmountDisplay,
                        color = colors.primaryText,
                        modifier = Modifier.testTag("home_total_balance_value"),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${strings.cashLabel} ${Formatters.formatRupiah(summary.cashBalance)}  •  ${strings.digitalLabel} ${Formatters.formatRupiah(summary.digitalBalance)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Income & Expense Indicators (Current Month)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.income.copy(alpha = 0.10f))
                                .padding(12.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        contentDescription = strings.incomeMonthLabel,
                                        tint = colors.income,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.incomeMonthLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = Formatters.formatRupiah(summary.monthlyIncome, showSign = true),
                                    style = MonoAmountBody,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.income,
                                    modifier = Modifier.testTag("home_monthly_income"),
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.expense.copy(alpha = 0.10f))
                                .padding(12.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        contentDescription = strings.expenseMonthLabel,
                                        tint = colors.expense,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.expenseMonthLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (summary.monthlyExpense > 0L) Formatters.formatRupiah(-summary.monthlyExpense) else "-Rp0",
                                    style = MonoAmountBody,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.expense,
                                    modifier = Modifier.testTag("home_monthly_expense"),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlassButton(
                        onClick = onSeeBalanceDetails,
                        isPrimary = false,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "see_all_details_button",
                    ) {
                        Text(strings.seeAllDetails)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Quick Actions (Button Liquid Glass)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.quickActions,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionGlassTile(
                            label = strings.addIncome,
                            icon = Icons.Rounded.ArrowDownward,
                            onClick = { onQuickActionTransaction(TransactionType.INCOME) },
                            modifier = Modifier.weight(1f),
                            testTag = "quick_add_income",
                        )
                        QuickActionGlassTile(
                            label = strings.addExpense,
                            icon = Icons.Rounded.ArrowUpward,
                            onClick = { onQuickActionTransaction(TransactionType.EXPENSE) },
                            modifier = Modifier.weight(1f),
                            testTag = "quick_add_expense",
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionGlassTile(
                            label = strings.transfer,
                            icon = Icons.Rounded.SwapHoriz,
                            onClick = { onQuickActionTransaction(TransactionType.TRANSFER) },
                            modifier = Modifier.weight(1f),
                            testTag = "quick_transfer",
                        )
                        QuickActionGlassTile(
                            label = strings.viewCalendar,
                            icon = Icons.Rounded.CalendarMonth,
                            onClick = onOpenCalendar,
                            modifier = Modifier.weight(1f),
                            testTag = "quick_view_calendar",
                        )
                    }
                }
            }

            // Budget Alerts if >= 80%
            if (warningBudgets.isNotEmpty()) {
                item {
                    GlassCard(
                        onClick = onOpenBudgets,
                        testTag = "home_budget_alert_card",
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = strings.budgetsTitle,
                                tint = if (warningBudgets.any { it.percentage >= 100 }) colors.expense else colors.warning,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.budgetAlertSummaryTitle(warningBudgets.size),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.primaryText,
                                )
                                val top = warningBudgets.maxBy { it.percentage }
                                Text(
                                    text = "${top.budget.name} (${top.percentage}%): ${Formatters.formatRupiah(top.spentAmount)} / ${Formatters.formatRupiah(top.budget.limitAmount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText,
                                )
                            }
                        }
                    }
                }
            }

            // Budgets & Savings Goals Entry Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GlassCard(
                        onClick = onOpenBudgets,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        testTag = "home_budgets_shortcut",
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DonutLarge, contentDescription = strings.budgetsTitle, tint = colors.primaryText, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.budgetsTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (budgetProgress.isEmpty()) strings.noBudgetsSet else strings.activePlans(budgetProgress.size),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }

                    GlassCard(
                        onClick = onOpenSavings,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(14.dp),
                        testTag = "home_savings_shortcut",
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Savings, contentDescription = strings.savingsGoalsTitle, tint = colors.primaryText, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.savingsGoalsTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val totalSaved = savingsGoals.sumOf { it.savedAmount }
                        Text(
                            text = if (savingsGoals.isEmpty()) strings.createAGoal else "${Formatters.formatCompactRupiah(totalSaved)} ${strings.savedSuffix}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                }
            }

            // Recent Transactions Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.recentTransactions,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.primaryText,
                    )
                    if (summary.recentTransactions.isNotEmpty()) {
                        TextButton(onClick = onOpenTransactions) {
                            Text(strings.seeAll)
                        }
                    }
                }
            }

            if (summary.recentTransactions.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_empty_state",
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(squircleShape(56.dp))
                                    .background(colors.secondaryBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = strings.emptyLedgerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.emptyLedgerSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                GlassButton(
                                    onClick = { onQuickActionTransaction(TransactionType.EXPENSE) },
                                    isPrimary = true,
                                    testTag = "empty_record_first_tx",
                                ) {
                                    Text(strings.recordTransaction)
                                }
                                GlassButton(
                                    onClick = onActivateDemoMode,
                                    isPrimary = false,
                                    testTag = "empty_try_demo_button",
                                ) {
                                    Text(strings.tryDemoMode)
                                }
                            }
                        }
                    }
                }
            } else {
                items(summary.recentTransactions, key = { it.id }) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        category = tx.categoryId?.let { categoryMap[it] },
                        wallet = walletMap[tx.walletId],
                        toWallet = tx.toWalletId?.let { walletMap[it] },
                        onClick = { onTransactionClick(tx) },
                    )
                }

                if (demoModeActive) {
                    item {
                        GlassButton(
                            onClick = onClearDemoMode,
                            isPrimary = false,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "exit_demo_mode_button",
                        ) {
                            Text(strings.clearDemoData)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionGlassTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    GlassButton(
        onClick = onClick,
        isPrimary = false,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        testTag = testTag,
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}
