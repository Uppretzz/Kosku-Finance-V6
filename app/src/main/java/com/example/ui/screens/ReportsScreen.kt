package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.SelectableGlassChip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters
import java.util.Calendar
import kotlin.math.max

enum class ReportPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
}

@Composable
fun ReportsScreen(
    transactions: List<TransactionEntity>,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    onExportCsv: (android.net.Uri) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current

    var period by remember { mutableStateOf(ReportPeriod.MONTHLY) }
    val (initY, initM) = remember { Formatters.currentYearMonth() }
    var selectedYear by remember { mutableIntStateOf(initY) }
    var selectedMonth by remember { mutableIntStateOf(initM) }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) onExportCsv(uri)
    }

    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    // Exclude TRANSFER from income/expense report calculations!
    val periodRange = remember(period, selectedYear, selectedMonth) {
        val now = System.currentTimeMillis()
        when (period) {
            ReportPeriod.DAILY -> Formatters.startOfDayMillis(now) to Formatters.endOfDayMillis(now)
            ReportPeriod.WEEKLY -> {
                val end = Formatters.endOfDayMillis(now)
                val start = Formatters.startOfDayMillis(now - 6L * 86_400_000L)
                start to end
            }
            ReportPeriod.MONTHLY -> {
                Formatters.startOfMonthMillis(selectedYear, selectedMonth) to Formatters.endOfMonthMillis(selectedYear, selectedMonth)
            }
        }
    }

    val prevMonthRange = remember(selectedYear, selectedMonth) {
        val prevY = if (selectedMonth == 0) selectedYear - 1 else selectedYear
        val prevM = if (selectedMonth == 0) 11 else selectedMonth - 1
        Formatters.startOfMonthMillis(prevY, prevM) to Formatters.endOfMonthMillis(prevY, prevM)
    }

    val periodTxs = remember(transactions, periodRange) {
        transactions.filter {
            it.dateMillis in periodRange.first..periodRange.second && it.type != TransactionType.TRANSFER
        }
    }

    val prevMonthTxs = remember(transactions, prevMonthRange) {
        transactions.filter {
            it.dateMillis in prevMonthRange.first..prevMonthRange.second && it.type != TransactionType.TRANSFER
        }
    }

    val totalIncome = remember(periodTxs) { periodTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount } }
    val totalExpense = remember(periodTxs) { periodTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount } }
    val netCashFlow = totalIncome - totalExpense

    val prevIncome = remember(prevMonthTxs) { prevMonthTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount } }
    val prevExpense = remember(prevMonthTxs) { prevMonthTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount } }

    val expenseByCategory = remember(periodTxs, categoryMap, strings) {
        periodTxs.filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.categoryId }
            .map { (catId, list) ->
                val name = catId?.let { categoryMap[it]?.name }?.let { strings.localizeCategoryName(it) } ?: strings.uncategorized
                name to list.sumOf { it.amount }
            }
            .sortedByDescending { it.second }
    }

    val walletBreakdown = remember(wallets, periodTxs) {
        wallets.map { w ->
            val wIn = periodTxs.filter { it.walletId == w.id && it.type == TransactionType.INCOME }.sumOf { it.amount }
            val wOut = periodTxs.filter { it.walletId == w.id && it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            Triple(w, wIn, wOut)
        }
    }

    // Chart buckets (7 days for weekly, 4 weeks for monthly, 1 bar pair for daily)
    val chartBuckets = remember(period, periodTxs, selectedYear, selectedMonth, strings, totalIncome, totalExpense) {
        when (period) {
            ReportPeriod.MONTHLY -> {
                val buckets = Array(4) { 0L to 0L }
                periodTxs.forEach { tx ->
                    val dom = Formatters.dayOfMonthKey(tx.dateMillis)
                    val idx = ((dom - 1) / 8).coerceIn(0, 3)
                    val cur = buckets[idx]
                    buckets[idx] = if (tx.type == TransactionType.INCOME) {
                        (cur.first + tx.amount) to cur.second
                    } else {
                        cur.first to (cur.second + tx.amount)
                    }
                }
                listOf("M1", "M2", "M3", "M4").mapIndexed { i, label -> Triple(label, buckets[i].first, buckets[i].second) }
            }
            ReportPeriod.WEEKLY -> {
                val now = System.currentTimeMillis()
                (6 downTo 0).map { offset ->
                    val dayMs = now - offset * 86_400_000L
                    val start = Formatters.startOfDayMillis(dayMs)
                    val end = Formatters.endOfDayMillis(dayMs)
                    val dayTxs = periodTxs.filter { it.dateMillis in start..end }
                    val cal = Calendar.getInstance().apply { timeInMillis = dayMs }
                    val label = cal.get(Calendar.DAY_OF_MONTH).toString()
                    Triple(
                        label,
                        dayTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                        dayTxs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                    )
                }
            }
            ReportPeriod.DAILY -> {
                listOf(Triple(strings.todayLabel, totalIncome, totalExpense))
            }
        }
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
                        Text(strings.reportsTitle, style = MaterialTheme.typography.headlineMedium, color = colors.primaryText)
                        Text(strings.transfersExcludedSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                    }
                    GlassButton(
                        onClick = { csvLauncher.launch("kosku_transactions_${Formatters.yearMonthKey(selectedYear, selectedMonth)}.csv") },
                        isPrimary = false,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        testTag = "export_csv_button",
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "Export CSV", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CSV")
                    }
                }
            }

            // Period Selector
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReportPeriod.entries.forEach { p ->
                        val pLabel = when (p) {
                            ReportPeriod.DAILY -> strings.periodDaily
                            ReportPeriod.WEEKLY -> strings.periodWeekly
                            ReportPeriod.MONTHLY -> strings.periodMonthly
                        }
                        SelectableGlassChip(
                            label = pLabel,
                            selected = period == p,
                            onClick = { period = p },
                            modifier = Modifier.weight(1f),
                            testTag = "report_period_${p.name}",
                        )
                    }
                }
            }

            if (period == ReportPeriod.MONTHLY) {
                item {
                    GlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = {
                                if (selectedMonth == 0) {
                                    selectedMonth = 11
                                    selectedYear -= 1
                                } else {
                                    selectedMonth -= 1
                                }
                            }) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = "<")
                            }
                            Text(Formatters.formatMonthYear(selectedYear, selectedMonth, appearance.language), style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = {
                                if (selectedMonth == 11) {
                                    selectedMonth = 0
                                    selectedYear += 1
                                } else {
                                    selectedMonth += 1
                                }
                            }) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = ">")
                            }
                        }
                    }
                }
            }

            // Summary Totals Card
            item {
                GlassCard(testTag = "report_summary_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(strings.dailyIncome, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(totalIncome, showSign = true), style = MonoAmountTitle, color = colors.income)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.dailyExpense, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                            Text(
                                if (totalExpense > 0L) Formatters.formatRupiah(-totalExpense) else "-Rp0",
                                style = MonoAmountTitle,
                                color = colors.expense,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(strings.netCashFlow, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                    Text(
                        text = Formatters.formatRupiah(netCashFlow, showSign = netCashFlow > 0L),
                        style = MonoAmountTitle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
                        color = when {
                            netCashFlow > 0L -> colors.income
                            netCashFlow < 0L -> colors.expense
                            else -> colors.primaryText
                        },
                    )
                    if (period == ReportPeriod.MONTHLY) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val expDelta = totalExpense - prevExpense
                        val incDelta = totalIncome - prevIncome
                        Text(
                            text = "${strings.vsLastMonth}: ${strings.dailyIncome} ${Formatters.formatRupiah(incDelta, showSign = incDelta > 0L)} • ${strings.dailyExpense} ${Formatters.formatRupiah(expDelta, showSign = expDelta > 0L)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    }
                }
            }

            // Cashflow Bar Chart
            item {
                GlassCard(testTag = "report_chart_card") {
                    Text(strings.cashFlowChart, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    if (totalIncome == 0L && totalExpense == 0L) {
                        Text(
                            text = strings.noChartData,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText,
                        )
                    } else {
                        val maxVal = max(
                            1L,
                            chartBuckets.maxOf { max(it.second, it.third) },
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        ) {
                            val groupCount = chartBuckets.size.coerceAtLeast(1)
                            val groupWidth = size.width / groupCount
                            val barWidth = (groupWidth * 0.28f).coerceIn(10f, 36f)
                            val maxBarHeight = size.height - 16f

                            drawLine(
                                color = colors.hairline,
                                start = Offset(0f, size.height - 4f),
                                end = Offset(size.width, size.height - 4f),
                                strokeWidth = 2f,
                            )

                            chartBuckets.forEachIndexed { idx, (_, inc, exp) ->
                                val centerX = idx * groupWidth + groupWidth / 2f
                                val incHeight = (inc.toFloat() / maxVal.toFloat()) * maxBarHeight
                                val expHeight = (exp.toFloat() / maxVal.toFloat()) * maxBarHeight

                                if (inc > 0L) {
                                    drawRoundRect(
                                        color = colors.income,
                                        topLeft = Offset(centerX - barWidth - 3f, size.height - 4f - incHeight),
                                        size = Size(barWidth, incHeight),
                                        cornerRadius = CornerRadius(6f, 6f),
                                    )
                                }
                                if (exp > 0L) {
                                    drawRoundRect(
                                        color = colors.expense,
                                        topLeft = Offset(centerX + 3f, size.height - 4f - expHeight),
                                        size = Size(barWidth, expHeight),
                                        cornerRadius = CornerRadius(6f, 6f),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            chartBuckets.forEach { (label, _, _) ->
                                Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                            }
                        }
                    }
                }
            }

            // Category Breakdown
            item {
                GlassCard(testTag = "report_category_breakdown") {
                    Text(strings.categoryBreakdownExpenses, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    if (expenseByCategory.isEmpty()) {
                        Text(strings.noExpensesInPeriod, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                    } else {
                        val totalExp = expenseByCategory.sumOf { it.second }.coerceAtLeast(1L)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            expenseByCategory.forEach { (catName, amt) ->
                                val pct = ((amt * 100L) / totalExp).toInt()
                                Column {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(catName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text("${Formatters.formatRupiah(amt)} ($pct%)", style = MonoAmountBody)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                            .background(colors.secondaryBg),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((amt.toFloat() / totalExp.toFloat()).coerceIn(0.03f, 1f))
                                                .fillMaxHeight()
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

            // Wallet Breakdown
            item {
                GlassCard(testTag = "report_wallet_breakdown") {
                    Text(strings.walletBreakdown, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        walletBreakdown.forEach { (w, wIn, wOut) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(w.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "+${Formatters.formatCompactRupiah(wIn)} / -${Formatters.formatCompactRupiah(wOut)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondaryText,
                                    )
                                }
                                Text(Formatters.formatRupiah(w.balance), style = MonoAmountBody)
                            }
                        }
                    }
                }
            }
        }
    }
}
