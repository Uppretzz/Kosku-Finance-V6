package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.TransactionItemCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.util.Formatters
import java.util.Calendar

private data class DayMarker(
    val hasIncome: Boolean = false,
    val hasExpense: Boolean = false,
)

@Composable
fun CalendarScreen(
    transactions: List<TransactionEntity>,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddTransactionOnDate: (Long) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val walletMap = remember(wallets) { wallets.associateBy { it.id } }
    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val todayCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

    val daysInMonth = remember(currentYear, currentMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val clampedSelectedDay = selectedDay.coerceIn(1, daysInMonth)

    val firstDayOffset = remember(currentYear, currentMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        cal.get(Calendar.DAY_OF_WEEK) - 1
    }

    val monthTransactions = remember(transactions, currentYear, currentMonth) {
        val start = Formatters.startOfMonthMillis(currentYear, currentMonth)
        val end = Formatters.endOfMonthMillis(currentYear, currentMonth)
        transactions.filter { it.dateMillis in start..end }
    }

    val dayMarkers = remember(monthTransactions) {
        val map = mutableMapOf<Int, DayMarker>()
        monthTransactions.forEach { tx ->
            val d = Formatters.dayOfMonthKey(tx.dateMillis)
            val prev = map[d] ?: DayMarker()
            map[d] = when (tx.type) {
                TransactionType.INCOME -> prev.copy(hasIncome = true)
                TransactionType.EXPENSE -> prev.copy(hasExpense = true)
                else -> prev
            }
        }
        map
    }

    val selectedDayTransactions = remember(monthTransactions, clampedSelectedDay) {
        monthTransactions.filter { Formatters.dayOfMonthKey(it.dateMillis) == clampedSelectedDay }
            .sortedByDescending { it.dateMillis }
    }

    val dailyIncome = remember(selectedDayTransactions) {
        selectedDayTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    }
    val dailyExpense = remember(selectedDayTransactions) {
        selectedDayTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    }
    val dailyNet = dailyIncome - dailyExpense

    val selectedDateMillis = remember(currentYear, currentMonth, clampedSelectedDay) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, currentYear)
            set(Calendar.MONTH, currentMonth)
            set(Calendar.DAY_OF_MONTH, clampedSelectedDay)
        }.timeInMillis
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
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.financialCalendarTitle, style = MaterialTheme.typography.headlineMedium, color = colors.primaryText)
                        Text(strings.calendarSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                    }
                    GlassIconButton(
                        onClick = {
                            val now = Calendar.getInstance()
                            currentYear = now.get(Calendar.YEAR)
                            currentMonth = now.get(Calendar.MONTH)
                            selectedDay = now.get(Calendar.DAY_OF_MONTH)
                        },
                        icon = Icons.Rounded.Today,
                        contentDescription = strings.todayLabel,
                        testTag = "calendar_today_button",
                    )
                }
            }

            // Monthly Calendar Grid Card
            item {
                GlassCard(testTag = "calendar_grid_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassIconButton(
                            onClick = {
                                if (currentMonth == 0) {
                                    currentMonth = 11
                                    currentYear -= 1
                                } else {
                                    currentMonth -= 1
                                }
                            },
                            icon = Icons.Rounded.ChevronLeft,
                            contentDescription = "<",
                            size = 44.dp,
                            testTag = "calendar_prev_month",
                        )
                        Text(
                            text = Formatters.formatMonthYear(currentYear, currentMonth, appearance.language),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.primaryText,
                        )
                        GlassIconButton(
                            onClick = {
                                if (currentMonth == 11) {
                                    currentMonth = 0
                                    currentYear += 1
                                } else {
                                    currentMonth += 1
                                }
                            },
                            icon = Icons.Rounded.ChevronRight,
                            contentDescription = ">",
                            size = 44.dp,
                            testTag = "calendar_next_month",
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weekday headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        strings.weekdayHeaders.forEach { dayName ->
                            Text(
                                text = dayName,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondaryText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val totalCells = firstDayOffset + daysInMonth
                    val weeks = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (week in 0 until weeks) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                for (dow in 0 until 7) {
                                    val cellIndex = week * 7 + dow
                                    val dayNum = cellIndex - firstDayOffset + 1
                                    if (dayNum !in 1..daysInMonth) {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val isSelected = dayNum == clampedSelectedDay
                                        val marker = dayMarkers[dayNum] ?: DayMarker()
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .testTag("calendar_day_$dayNum")
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) colors.primaryText else colors.secondaryBg.copy(alpha = 0.45f),
                                                )
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                                    color = if (isSelected) colors.primaryText else colors.hairline,
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                                .clickable { selectedDay = dayNum },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) colors.primaryBg else colors.primaryText,
                                                )
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    modifier = Modifier.height(6.dp),
                                                ) {
                                                    if (marker.hasIncome) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(colors.income),
                                                        )
                                                    }
                                                    if (marker.hasExpense) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(colors.expense),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(colors.income))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(strings.dailyIncome, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(colors.expense))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(strings.dailyExpense, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                    }
                }
            }

            // Selected Day Totals Card
            item {
                GlassCard(testTag = "calendar_selected_day_summary") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Formatters.formatDayHeader(selectedDateMillis, appearance.language),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryText,
                            )
                            Text(
                                text = strings.recordsCount(selectedDayTransactions.size),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.secondaryText,
                            )
                        }
                        TextButton(onClick = { onAddTransactionOnDate(selectedDateMillis) }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.addButton)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(strings.dailyIncome, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(dailyIncome, showSign = true), style = MonoAmountBody, color = colors.income)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(strings.dailyExpense, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text(
                                if (dailyExpense > 0L) Formatters.formatRupiah(-dailyExpense) else "-Rp0",
                                style = MonoAmountBody,
                                color = colors.expense,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.netChange, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            Text(
                                Formatters.formatRupiah(dailyNet, showSign = dailyNet > 0L),
                                style = MonoAmountBody,
                                color = when {
                                    dailyNet > 0L -> colors.income
                                    dailyNet < 0L -> colors.expense
                                    else -> colors.primaryText
                                },
                            )
                        }
                    }
                }
            }

            if (selectedDayTransactions.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = strings.noTransactionsOnDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                }
            } else {
                items(selectedDayTransactions, key = { it.id }) { tx ->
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
