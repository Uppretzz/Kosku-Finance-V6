package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassIconButton
import com.example.ui.components.TransactionItemCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.util.Formatters
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.ceil

private data class DayMarker(
    val hasIncome: Boolean = false,
    val hasExpense: Boolean = false,
)

private const val CALENDAR_LONG_PRESS_DURATION_MS = 5_000L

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
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    val walletMap = remember(wallets) { wallets.associateBy { it.id } }
    val categoryMap = remember(categories) { categories.associateBy { it.id } }

    val todayCal = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }

    // 5-second long press state
    var holdingDayNum by remember { mutableStateOf<Int?>(null) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var popupDateMillis by remember { mutableStateOf<Long?>(null) }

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
                                        val isHolding = holdingDayNum == dayNum
                                        val marker = dayMarkers[dayNum] ?: DayMarker()
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .testTag("calendar_day_$dayNum")
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    when {
                                                        isHolding -> colors.primaryText.copy(alpha = 0.22f)
                                                        isSelected -> colors.primaryText
                                                        else -> colors.secondaryBg.copy(alpha = 0.45f)
                                                    },
                                                )
                                                .border(
                                                    width = if (isSelected || isHolding) 1.5.dp else 0.5.dp,
                                                    color = if (isSelected || isHolding) colors.primaryText else colors.hairline,
                                                    shape = RoundedCornerShape(12.dp),
                                                )
                                                .pointerInput(currentYear, currentMonth, dayNum) {
                                                    val touchSlop = viewConfiguration.touchSlop
                                                    awaitEachGesture {
                                                        val down = awaitFirstDown(requireUnconsumed = false)
                                                        val downPos = down.position
                                                        holdingDayNum = dayNum
                                                        holdProgress = 0f
                                                        var completedLongPress = false
                                                        var cancelledByMove = false
                                                        val startTime = System.currentTimeMillis()

                                                        val timerJob = coroutineScope.launch {
                                                            while (true) {
                                                                val elapsed = System.currentTimeMillis() - startTime
                                                                val progress = (elapsed.toFloat() / CALENDAR_LONG_PRESS_DURATION_MS).coerceIn(0f, 1f)
                                                                holdProgress = progress
                                                                if (elapsed >= CALENDAR_LONG_PRESS_DURATION_MS) {
                                                                    completedLongPress = true
                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    selectedDay = dayNum
                                                                    holdingDayNum = null
                                                                    holdProgress = 0f
                                                                    popupDateMillis = Calendar.getInstance().apply {
                                                                        set(Calendar.YEAR, currentYear)
                                                                        set(Calendar.MONTH, currentMonth)
                                                                        set(Calendar.DAY_OF_MONTH, dayNum)
                                                                    }.timeInMillis
                                                                    break
                                                                }
                                                                delay(16L)
                                                            }
                                                        }

                                                        try {
                                                            while (true) {
                                                                val event = awaitPointerEvent()
                                                                val change = event.changes.firstOrNull { it.id == down.id }
                                                                if (change == null || !change.pressed || change.isConsumed) {
                                                                    break
                                                                }
                                                                if ((change.position - downPos).getDistance() > touchSlop) {
                                                                    cancelledByMove = true
                                                                    break
                                                                }
                                                            }
                                                        } finally {
                                                            timerJob.cancel()
                                                            holdingDayNum = null
                                                            holdProgress = 0f
                                                        }

                                                        if (!completedLongPress && !cancelledByMove) {
                                                            selectedDay = dayNum
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (isHolding && holdProgress > 0f) {
                                                val progressArcColor = colors.income
                                                Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                                                    drawArc(
                                                        color = progressArcColor.copy(alpha = 0.25f),
                                                        startAngle = -90f,
                                                        sweepAngle = 360f,
                                                        useCenter = false,
                                                        style = Stroke(width = 3.dp.toPx()),
                                                    )
                                                    drawArc(
                                                        color = progressArcColor,
                                                        startAngle = -90f,
                                                        sweepAngle = 360f * holdProgress,
                                                        useCenter = false,
                                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                                                    )
                                                }
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected && !isHolding) colors.primaryBg else colors.primaryText,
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
                    if (holdingDayNum != null) {
                        val remainingSec = ceil(((1f - holdProgress) * 5f).toDouble()).toInt().coerceIn(1, 5)
                        Text(
                            text = "${holdingDayNum} • ${remainingSec}${strings.secondsSuffix}...",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.income,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calendar_hold_progress_label"),
                            textAlign = TextAlign.Center,
                        )
                    } else {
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
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.holdFiveSecHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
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

    // 5-second Long Press Liquid Glass Activity Popup
    popupDateMillis?.let { targetMillis ->
        val dayStart = Formatters.startOfDayMillis(targetMillis)
        val dayEnd = Formatters.endOfDayMillis(targetMillis)
        val popupTxs = remember(transactions, dayStart, dayEnd) {
            transactions.filter { it.dateMillis in dayStart..dayEnd }
                .sortedByDescending { it.dateMillis }
        }
        val incomeTxs = popupTxs.filter { it.type == TransactionType.INCOME }
        val expenseTxs = popupTxs.filter { it.type == TransactionType.EXPENSE }
        val totalIncome = incomeTxs.sumOf { it.amount }
        val totalExpense = expenseTxs.sumOf { it.amount }
        val netDiff = totalIncome - totalExpense

        GlassDialog(
            onDismissRequest = { popupDateMillis = null },
            title = strings.calendarActivityTitle(Formatters.formatDateShort(targetMillis, appearance.language)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("calendar_5sec_popup_content"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (incomeTxs.isEmpty() && expenseTxs.isEmpty()) {
                    Text(
                        text = strings.noActivityOnDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText,
                    )
                } else {
                    // Pemasukan (+)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.incomePlusHeader,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.income,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = Formatters.formatRupiah(totalIncome, showSign = true),
                                style = MonoAmountBody,
                                color = colors.income,
                            )
                        }
                        if (incomeTxs.isEmpty()) {
                            Text("-", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        } else {
                            incomeTxs.forEach { tx ->
                                val catName = tx.categoryId?.let { categoryMap[it]?.name }?.let { strings.localizeCategoryName(it) } ?: ""
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (catName.isNotEmpty()) {
                                            Text(catName, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = Formatters.formatRupiah(tx.amount, showSign = true),
                                        style = MonoAmountBody,
                                        color = colors.income,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.hairline)

                    // Pengeluaran (-)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.expenseMinusHeader,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.expense,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (totalExpense > 0L) Formatters.formatRupiah(-totalExpense) else "-Rp0",
                                style = MonoAmountBody,
                                color = colors.expense,
                            )
                        }
                        if (expenseTxs.isEmpty()) {
                            Text("-", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        } else {
                            expenseTxs.forEach { tx ->
                                val catName = tx.categoryId?.let { categoryMap[it]?.name }?.let { strings.localizeCategoryName(it) } ?: ""
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (catName.isNotEmpty()) {
                                            Text(catName, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = Formatters.formatRupiah(-tx.amount),
                                        style = MonoAmountBody,
                                        color = colors.expense,
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.hairline)

                    // Ringkasan
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.summaryHeader,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryText,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.totalIncomeLabel, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                            Text(Formatters.formatRupiah(totalIncome, showSign = true), style = MonoAmountBody, color = colors.income)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.totalExpenseLabel, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
                            Text(if (totalExpense > 0L) Formatters.formatRupiah(-totalExpense) else "-Rp0", style = MonoAmountBody, color = colors.expense)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.differenceLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = Formatters.formatRupiah(netDiff, showSign = netDiff > 0L),
                                style = MonoAmountBody,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    netDiff > 0L -> colors.income
                                    netDiff < 0L -> colors.expense
                                    else -> colors.primaryText
                                },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GlassButton(
                    onClick = { popupDateMillis = null },
                    isPrimary = false,
                    modifier = Modifier.weight(1f),
                    testTag = "calendar_5sec_popup_close",
                ) {
                    Text(strings.closeButton)
                }
                GlassButton(
                    onClick = {
                        popupDateMillis = null
                        onAddTransactionOnDate(targetMillis)
                    },
                    isPrimary = true,
                    modifier = Modifier.weight(1f),
                    testTag = "calendar_5sec_popup_add",
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addButton)
                }
            }
        }
    }
}
