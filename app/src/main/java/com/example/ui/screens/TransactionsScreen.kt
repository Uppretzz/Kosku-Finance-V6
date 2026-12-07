package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.SelectableGlassChip
import com.example.ui.components.TransactionItemCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.util.Formatters

enum class TransactionSort {
    NEWEST,
    OLDEST,
    HIGHEST,
    LOWEST,
}

@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddTransaction: () -> Unit,
    contentBottomPadding: PaddingValues,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val walletMap = remember(wallets) { wallets.associateBy { it.id } }
    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    var searchQuery by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<String?>(null) }
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedWalletId by remember { mutableStateOf<Long?>(null) }
    var monthlyFilterEnabled by remember { mutableStateOf(false) }
    val (initYear, initMonth) = remember { Formatters.currentYearMonth() }
    var filterYear by remember { mutableIntStateOf(initYear) }
    var filterMonth by remember { mutableIntStateOf(initMonth) }
    var sortBy by remember { mutableStateOf(TransactionSort.NEWEST) }
    var showSortMenu by remember { mutableStateOf(false) }

    val hasActiveFilters = searchQuery.isNotBlank() ||
        typeFilter != null ||
        selectedCategoryId != null ||
        selectedWalletId != null ||
        monthlyFilterEnabled

    val filteredTransactions = remember(
        transactions,
        searchQuery,
        typeFilter,
        selectedCategoryId,
        selectedWalletId,
        monthlyFilterEnabled,
        filterYear,
        filterMonth,
        sortBy,
    ) {
        val monthStart = Formatters.startOfMonthMillis(filterYear, filterMonth)
        val monthEnd = Formatters.endOfMonthMillis(filterYear, filterMonth)
        val q = searchQuery.trim().lowercase()

        transactions.filter { tx ->
            val matchesQuery = q.isEmpty() ||
                tx.description.lowercase().contains(q) ||
                tx.notes.lowercase().contains(q) ||
                tx.amount.toString().contains(q)
            val matchesType = typeFilter == null || tx.type == typeFilter
            val matchesCat = selectedCategoryId == null || tx.categoryId == selectedCategoryId
            val matchesWallet = selectedWalletId == null || tx.walletId == selectedWalletId || tx.toWalletId == selectedWalletId
            val matchesMonth = !monthlyFilterEnabled || (tx.dateMillis in monthStart..monthEnd)
            matchesQuery && matchesType && matchesCat && matchesWallet && matchesMonth
        }.let { list ->
            when (sortBy) {
                TransactionSort.NEWEST -> list.sortedByDescending { it.dateMillis }
                TransactionSort.OLDEST -> list.sortedBy { it.dateMillis }
                TransactionSort.HIGHEST -> list.sortedByDescending { it.amount }
                TransactionSort.LOWEST -> list.sortedBy { it.amount }
            }
        }
    }

    val filteredIncome = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val filteredExpense = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(strings.transactionsTitle, style = MaterialTheme.typography.headlineMedium, color = colors.primaryText)
                        Text(strings.recordsCount(filteredTransactions.size), style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box {
                            GlassIconButton(
                                onClick = { showSortMenu = true },
                                icon = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = strings.sortNewest,
                                testTag = "tx_sort_button",
                            )
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false },
                                shape = RoundedCornerShape(18.dp),
                                containerColor = if (colors.isDark) Color(0xF0171B22) else Color(0xF7FAFBFD),
                            ) {
                                TransactionSort.entries.forEach { option ->
                                    val optionLabel = when (option) {
                                        TransactionSort.NEWEST -> strings.sortNewest
                                        TransactionSort.OLDEST -> strings.sortOldest
                                        TransactionSort.HIGHEST -> strings.sortHighest
                                        TransactionSort.LOWEST -> strings.sortLowest
                                    }
                                    DropdownMenuItem(
                                        text = { Text(optionLabel) },
                                        onClick = {
                                            sortBy = option
                                            showSortMenu = false
                                        },
                                    )
                                }
                            }
                        }
                        GlassIconButton(
                            onClick = onAddTransaction,
                            icon = Icons.Rounded.Add,
                            contentDescription = strings.newTransaction,
                            testTag = "tx_add_button",
                        )
                    }
                }
            }

            // Search Field
            item {
                GlassInputField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = strings.searchTransactions,
                    placeholder = strings.searchPlaceholder,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = strings.clearButton)
                            }
                        }
                    } else null,
                    testTag = "tx_search_input",
                )
            }

            // Type & Monthly Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SelectableGlassChip(
                            label = strings.filterAll,
                            selected = typeFilter == null,
                            onClick = { typeFilter = null },
                            yieldToParentScroll = true,
                            testTag = "filter_all",
                        )
                        SelectableGlassChip(
                            label = strings.filterIncome,
                            selected = typeFilter == TransactionType.INCOME,
                            onClick = { typeFilter = if (typeFilter == TransactionType.INCOME) null else TransactionType.INCOME },
                            yieldToParentScroll = true,
                            testTag = "filter_income",
                        )
                        SelectableGlassChip(
                            label = strings.filterExpense,
                            selected = typeFilter == TransactionType.EXPENSE,
                            onClick = { typeFilter = if (typeFilter == TransactionType.EXPENSE) null else TransactionType.EXPENSE },
                            yieldToParentScroll = true,
                            testTag = "filter_expense",
                        )
                        SelectableGlassChip(
                            label = strings.filterTransfer,
                            selected = typeFilter == TransactionType.TRANSFER,
                            onClick = { typeFilter = if (typeFilter == TransactionType.TRANSFER) null else TransactionType.TRANSFER },
                            yieldToParentScroll = true,
                            testTag = "filter_transfer",
                        )
                        SelectableGlassChip(
                            label = if (monthlyFilterEnabled) Formatters.formatMonthYear(filterYear, filterMonth, appearance.language) else strings.monthFilter,
                            selected = monthlyFilterEnabled,
                            onClick = { monthlyFilterEnabled = !monthlyFilterEnabled },
                            yieldToParentScroll = true,
                            testTag = "filter_monthly",
                        )
                    }

                    if (monthlyFilterEnabled) {
                        GlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = {
                                    if (filterMonth == 0) {
                                        filterMonth = 11
                                        filterYear -= 1
                                    } else {
                                        filterMonth -= 1
                                    }
                                }) {
                                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "<")
                                }
                                Text(
                                    text = Formatters.formatMonthYear(filterYear, filterMonth, appearance.language),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                IconButton(onClick = {
                                    if (filterMonth == 11) {
                                        filterMonth = 0
                                        filterYear += 1
                                    } else {
                                        filterMonth += 1
                                    }
                                }) {
                                    Icon(Icons.Rounded.ChevronRight, contentDescription = ">")
                                }
                            }
                        }
                    }

                    // Wallet & Category filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        wallets.forEach { w ->
                            SelectableGlassChip(
                                label = "${strings.walletLabel}: ${w.name}",
                                selected = selectedWalletId == w.id,
                                onClick = { selectedWalletId = if (selectedWalletId == w.id) null else w.id },
                                yieldToParentScroll = true,
                            )
                        }
                        categories.forEach { c ->
                            SelectableGlassChip(
                                label = strings.localizeCategoryName(c.name),
                                selected = selectedCategoryId == c.id,
                                onClick = { selectedCategoryId = if (selectedCategoryId == c.id) null else c.id },
                                yieldToParentScroll = true,
                            )
                        }
                    }

                    if (hasActiveFilters) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    typeFilter = null
                                    selectedCategoryId = null
                                    selectedWalletId = null
                                    monthlyFilterEnabled = false
                                },
                                modifier = Modifier.testTag("clear_filters_button"),
                            ) {
                                Text(strings.clearFilters)
                            }
                        }
                    }
                }
            }

            // Filtered Totals Strip
            item {
                GlassCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(strings.filteredIncome, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(filteredIncome, showSign = true), style = MonoAmountBody, color = colors.income)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.filteredExpense, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(
                                text = if (filteredExpense > 0L) Formatters.formatRupiah(-filteredExpense) else "-Rp0",
                                style = MonoAmountBody,
                                color = colors.expense,
                            )
                        }
                    }
                }
            }

            if (filteredTransactions.isEmpty()) {
                item {
                    GlassCard(testTag = "tx_empty_state") {
                        Text(
                            text = if (transactions.isEmpty()) strings.noTransactionsYet else strings.noMatchingTransactions,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.secondaryText,
                        )
                    }
                }
            } else {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        category = tx.categoryId?.let { categoryMap[it] },
                        wallet = walletMap[tx.walletId],
                        toWallet = tx.toWalletId?.let { walletMap[it] },
                        onClick = { onTransactionClick(tx) },
                    )
                }
            }
        }
    }
}
