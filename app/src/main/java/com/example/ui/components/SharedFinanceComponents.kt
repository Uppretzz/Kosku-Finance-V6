package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalAppearancePrefs
import com.example.ui.theme.LocalKosKuColors
import com.example.ui.theme.MonoAmountBody
import com.example.ui.theme.MonoAmountTitle
import com.example.util.Formatters

@Composable
fun TransactionItemCard(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    wallet: WalletEntity?,
    toWallet: WalletEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val isIncome = transaction.type == TransactionType.INCOME
    val isTransfer = transaction.type == TransactionType.TRANSFER

    val amountColor = when (transaction.type) {
        TransactionType.INCOME -> colors.income
        TransactionType.EXPENSE -> colors.expense
        else -> colors.primaryText
    }
    val formattedAmount = when (transaction.type) {
        TransactionType.INCOME -> Formatters.formatRupiah(transaction.amount, showSign = true)
        TransactionType.EXPENSE -> Formatters.formatRupiah(-transaction.amount)
        else -> Formatters.formatRupiah(transaction.amount)
    }
    val icon = when (transaction.type) {
        TransactionType.TRANSFER -> Icons.Rounded.SwapHoriz
        else -> CategoryIcons.forKey(category?.iconKey)
    }

    val localizedCat = category?.name?.let { strings.localizeCategoryName(it) } ?: strings.uncategorized
    val dateStr = Formatters.formatDateShort(transaction.dateMillis, appearance.language)
    val subtitle = when (transaction.type) {
        TransactionType.TRANSFER -> "${wallet?.name ?: "?"} -> ${toWallet?.name ?: "?"} • $dateStr"
        else -> "$localizedCat • ${wallet?.name ?: strings.walletLabel} • $dateStr"
    }

    GlassCard(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        modifier = modifier,
        testTag = "tx_card_${transaction.id}",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val badgeShape = squircleShape(44.dp)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(badgeShape)
                    .background(
                        when {
                            isIncome -> colors.income.copy(alpha = 0.14f)
                            isTransfer -> colors.secondaryText.copy(alpha = 0.14f)
                            else -> colors.expense.copy(alpha = 0.14f)
                        },
                    )
                    .border(0.8.dp, colors.hairline.copy(alpha = 0.45f), badgeShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = transaction.type,
                    tint = amountColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description.ifBlank { strings.internalTransferLabel },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = formattedAmount,
                style = MonoAmountTitle,
                color = amountColor,
            )
        }
    }
}

@Composable
fun TransactionDetailDialog(
    transaction: TransactionEntity,
    category: CategoryEntity?,
    wallet: WalletEntity?,
    toWallet: WalletEntity?,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current
    val amountColor = when (transaction.type) {
        TransactionType.INCOME -> colors.income
        TransactionType.EXPENSE -> colors.expense
        else -> colors.primaryText
    }
    val typeLabel = when (transaction.type) {
        TransactionType.INCOME -> strings.filterIncome
        TransactionType.EXPENSE -> strings.filterExpense
        TransactionType.TRANSFER -> strings.filterTransfer
        else -> transaction.type
    }

    GlassDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        onExitFinished = onExitFinished,
        title = strings.transactionDetails,
    ) {
        Text(
            text = when (transaction.type) {
                TransactionType.INCOME -> Formatters.formatRupiah(transaction.amount, showSign = true)
                TransactionType.EXPENSE -> Formatters.formatRupiah(-transaction.amount)
                else -> Formatters.formatRupiah(transaction.amount)
            },
            style = MonoAmountTitle.copy(fontSize = MaterialTheme.typography.headlineMedium.fontSize),
            color = amountColor,
        )
        Spacer(modifier = Modifier.height(10.dp))
        DetailKeyValueRow(strings.descriptionMandatoryLabel.replace(" *", ""), transaction.description.ifBlank { strings.internalTransferLabel })
        DetailKeyValueRow(strings.accountTypeLabel, typeLabel)
        if (transaction.type == TransactionType.TRANSFER) {
            DetailKeyValueRow(strings.fromWalletLabel, wallet?.name ?: "-")
            DetailKeyValueRow(strings.toWalletLabel, toWallet?.name ?: "-")
        } else {
            DetailKeyValueRow(
                strings.categoryLabel,
                category?.name?.let { strings.localizeCategoryName(it) } ?: "-",
            )
            DetailKeyValueRow(strings.walletLabel, wallet?.name ?: "-")
        }
        DetailKeyValueRow(strings.dateLabel, Formatters.formatDateTime(transaction.dateMillis, appearance.language))
        if (transaction.notes.isNotBlank()) {
            DetailKeyValueRow(strings.notesOptionalLabel, transaction.notes)
        }
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            GlassButton(
                onClick = onDelete,
                isPrimary = false,
                modifier = Modifier.weight(1f),
                testTag = "delete_tx_button",
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = strings.deleteButton, tint = colors.expense, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.deleteButton, color = colors.expense)
            }
            GlassButton(
                onClick = onEdit,
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "edit_tx_button",
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = strings.editButton, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.editButton)
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    val colors = LocalKosKuColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.secondaryText)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.primaryText)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheet(
    initialType: String,
    initialDateMillis: Long? = null,
    existingTransaction: TransactionEntity? = null,
    wallets: List<WalletEntity>,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAddCustomCategory: (String, String) -> Unit,
    onSave: (
        existingId: Long?,
        type: String,
        amount: Long,
        description: String,
        notes: String,
        categoryId: Long?,
        walletId: Long,
        toWalletId: Long?,
        dateMillis: Long,
    ) -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    val appearance = LocalAppearancePrefs.current

    var selectedType by remember(existingTransaction, initialType) {
        mutableStateOf(existingTransaction?.type ?: initialType)
    }
    var amountText by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.amount?.toString() ?: "")
    }
    var description by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.description ?: "")
    }
    var notes by remember(existingTransaction) {
        mutableStateOf(existingTransaction?.notes ?: "")
    }
    var dateMillis by remember(existingTransaction, initialDateMillis) {
        mutableLongStateOf(existingTransaction?.dateMillis ?: initialDateMillis ?: System.currentTimeMillis())
    }

    val filteredCategories = remember(categories, selectedType) {
        categories.filter { it.type == selectedType }
    }

    var selectedCategoryId by remember(existingTransaction, selectedType, filteredCategories) {
        mutableStateOf(
            existingTransaction?.categoryId?.takeIf { id -> filteredCategories.any { it.id == id } }
                ?: filteredCategories.firstOrNull()?.id,
        )
    }

    var selectedWalletId by remember(wallets, existingTransaction) {
        mutableStateOf(existingTransaction?.walletId ?: wallets.firstOrNull()?.id ?: 0L)
    }

    var selectedToWalletId by remember(wallets, existingTransaction, selectedWalletId) {
        mutableStateOf(
            existingTransaction?.toWalletId
                ?: wallets.firstOrNull { it.id != selectedWalletId }?.id,
        )
    }

    var errorText by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }

    GlassBottomSheet(
        visible = visible,
        onDismissRequest = onDismiss,
        onExitFinished = onExitFinished,
        title = if (existingTransaction != null) strings.editTransaction else strings.newTransaction,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Type Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(TransactionType.INCOME, strings.filterIncome, Icons.Rounded.ArrowDownward),
                    Triple(TransactionType.EXPENSE, strings.filterExpense, Icons.Rounded.ArrowUpward),
                    Triple(TransactionType.TRANSFER, strings.filterTransfer, Icons.Rounded.SwapHoriz),
                ).forEach { (typeKey, label, icon) ->
                    val selected = selectedType == typeKey
                    val pillShape = RoundedCornerShape(14.dp)
                    ElasticGlassInteractiveBox(
                        onClick = { selectedType = typeKey },
                        modifier = Modifier.weight(1f),
                        animationsEnabled = appearance.animationsEnabled,
                        maxVisualShiftDp = 18.dp,
                        captureDragGestures = true,
                        testTag = "tx_type_$typeKey",
                    ) { elasticModifier, _ ->
                        Box(
                            modifier = elasticModifier
                                .clip(pillShape)
                                .background(
                                    if (selected) colors.primaryText else colors.secondaryBg.copy(alpha = 0.65f),
                                )
                                .border(1.dp, colors.hairline, pillShape)
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    icon,
                                    contentDescription = label,
                                    tint = if (selected) colors.primaryBg else colors.primaryText,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.primaryBg else colors.primaryText,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Amount Input (Integer Rupiah only)
            val parsedAmount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
            GlassInputField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(13)
                    errorText = null
                },
                label = strings.amountLabel,
                placeholder = "25000",
                prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
                supportingText = if (parsedAmount > 0L) Formatters.formatRupiah(parsedAmount) else null,
                textStyle = MonoAmountTitle,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                testTag = "tx_amount_input",
            )

            // Description / Keterangan (Mandatory for Income/Expense)
            GlassInputField(
                value = description,
                onValueChange = {
                    description = it
                    errorText = null
                },
                label = if (selectedType == TransactionType.TRANSFER) strings.transferNoteOptionalLabel else strings.descriptionMandatoryLabel,
                placeholder = when (selectedType) {
                    TransactionType.INCOME -> "Uang bulanan"
                    TransactionType.EXPENSE -> "Makan siang di warteg"
                    else -> "Top up DANA dari Cash"
                },
                testTag = "tx_description_input",
            )

            // Wallet Selector
            Text(
                text = if (selectedType == TransactionType.TRANSFER) strings.fromWalletLabel else strings.walletLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.secondaryText,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                wallets.forEach { w ->
                    val active = w.id == selectedWalletId
                    SelectableGlassChip(
                        label = "${w.name} (${Formatters.formatCompactRupiah(w.balance)})",
                        selected = active,
                        onClick = {
                            selectedWalletId = w.id
                            if (selectedToWalletId == w.id) {
                                selectedToWalletId = wallets.firstOrNull { it.id != w.id }?.id
                            }
                        },
                        yieldToParentScroll = true,
                        testTag = "wallet_chip_${w.id}",
                    )
                }
            }

            if (selectedType == TransactionType.TRANSFER) {
                Text(
                    text = strings.toWalletLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.secondaryText,
                )
                if (wallets.size < 2) {
                    Text(
                        text = strings.needTwoWalletsTransfer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.warning,
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        wallets.filter { it.id != selectedWalletId }.forEach { w ->
                            SelectableGlassChip(
                                label = "${w.name} (${Formatters.formatCompactRupiah(w.balance)})",
                                selected = w.id == selectedToWalletId,
                                onClick = { selectedToWalletId = w.id },
                                yieldToParentScroll = true,
                                testTag = "to_wallet_chip_${w.id}",
                            )
                        }
                    }
                }
            } else {
                // Category Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.categoryLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.secondaryText,
                    )
                    TextButton(onClick = { showNewCategoryDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.customButton)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    filteredCategories.forEach { cat ->
                        SelectableGlassChip(
                            label = strings.localizeCategoryName(cat.name),
                            selected = cat.id == selectedCategoryId,
                            onClick = { selectedCategoryId = cat.id },
                            yieldToParentScroll = true,
                            testTag = "category_chip_${cat.id}",
                        )
                    }
                }
            }

            // Date Selector
            GlassCard(
                onClick = { showDatePicker = true },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                testTag = "tx_date_picker_button",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(strings.dateLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
                        Text(Formatters.formatDayHeader(dateMillis, appearance.language), style = MaterialTheme.typography.bodyLarge, color = colors.primaryText)
                    }
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.dateLabel, tint = colors.primaryText)
                }
            }

            GlassInputField(
                value = notes,
                onValueChange = { notes = it },
                label = strings.notesOptionalLabel,
                placeholder = strings.notesPlaceholder,
                singleLine = false,
                testTag = "tx_notes_input",
            )

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
            }

            GlassButton(
                onClick = {
                    val amt = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    if (amt <= 0L) {
                        errorText = strings.amountError
                        return@GlassButton
                    }
                    if (selectedType != TransactionType.TRANSFER && description.trim().isEmpty()) {
                        errorText = strings.descriptionRequiredError
                        return@GlassButton
                    }
                    if (selectedType == TransactionType.TRANSFER && (selectedToWalletId == null || selectedToWalletId == selectedWalletId)) {
                        errorText = strings.differentWalletTransferError
                        return@GlassButton
                    }
                    onSave(
                        existingTransaction?.id,
                        selectedType,
                        amt,
                        description,
                        notes,
                        selectedCategoryId,
                        selectedWalletId,
                        selectedToWalletId,
                        dateMillis,
                    )
                },
                isPrimary = true,
                modifier = Modifier.fillMaxWidth(),
                testTag = "save_tx_button",
            ) {
                Text(if (existingTransaction != null) strings.updateTransaction else strings.saveTransaction)
            }
        }
    }

    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
    LaunchedEffect(showDatePicker) {
        if (showDatePicker) {
            datePickerState.selectedDateMillis = dateMillis
        }
    }
    GlassDatePickerDialog(
        visible = showDatePicker,
        state = datePickerState,
        confirmLabel = strings.selectButton,
        dismissLabel = strings.cancelButton,
        onConfirm = {
            datePickerState.selectedDateMillis?.let { dateMillis = it }
            showDatePicker = false
        },
        onDismissButtonClick = { showDatePicker = false },
        onDismissRequest = { showDatePicker = false },
    )

    var newCatName by remember { mutableStateOf("") }
    LaunchedEffect(showNewCategoryDialog) {
        if (showNewCategoryDialog) newCatName = ""
    }
    GlassDialog(
        visible = showNewCategoryDialog,
        onDismissRequest = { showNewCategoryDialog = false },
        title = if (selectedType == TransactionType.INCOME) strings.newIncomeCategory else strings.newExpenseCategory,
    ) {
        GlassInputField(
            value = newCatName,
            onValueChange = { newCatName = it },
            label = strings.categoryNameLabel,
            placeholder = "Laundry / Subscriptions",
            testTag = "new_category_input",
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = { showNewCategoryDialog = false }, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    if (newCatName.isNotBlank()) {
                        onAddCustomCategory(newCatName.trim(), selectedType)
                        showNewCategoryDialog = false
                    }
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "confirm_new_category_button",
            ) {
                Text(strings.addButton)
            }
        }
    }
}

@Composable
fun SelectableGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    yieldToParentScroll: Boolean = false,
    testTag: String? = null,
) {
    val colors = LocalKosKuColors.current
    val appearance = LocalAppearancePrefs.current
    val chipShape = RoundedCornerShape(14.dp)
    ElasticGlassInteractiveBox(
        onClick = onClick,
        modifier = modifier,
        animationsEnabled = appearance.animationsEnabled,
        maxVisualShiftDp = if (yieldToParentScroll) 12.dp else 18.dp,
        captureDragGestures = !yieldToParentScroll,
        testTag = testTag,
    ) { elasticModifier, _ ->
        Box(
            modifier = elasticModifier
                .clip(chipShape)
                .background(
                    if (selected) colors.primaryText else colors.secondaryBg.copy(alpha = 0.7f),
                )
                .border(
                    width = 1.dp,
                    color = if (selected) colors.primaryText else colors.hairline,
                    shape = chipShape,
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.primaryBg else colors.primaryText,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun WalletFormDialog(
    existingWallet: WalletEntity? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, subType: String, balance: Long) -> Unit,
    visible: Boolean = true,
    onExitFinished: () -> Unit = {},
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var name by remember(existingWallet) { mutableStateOf(existingWallet?.name ?: "") }
    var type by remember(existingWallet) { mutableStateOf(existingWallet?.type ?: WalletType.DIGITAL) }
    var subType by remember(existingWallet) { mutableStateOf(existingWallet?.subType ?: "DANA") }
    var balanceText by remember(existingWallet) { mutableStateOf(existingWallet?.balance?.toString() ?: "0") }
    var error by remember { mutableStateOf<String?>(null) }

    val digitalSubTypes = listOf("Bank", "DANA", "GoPay", "OVO", "Other")

    GlassDialog(
        visible = visible,
        onDismissRequest = onDismiss,
        onExitFinished = onExitFinished,
        title = if (existingWallet != null) strings.editWallet else strings.addWallet,
    ) {
        if (existingWallet == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SelectableGlassChip(
                    label = strings.walletTypeCash,
                    selected = type == WalletType.CASH,
                    onClick = {
                        type = WalletType.CASH
                        subType = "Cash"
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "wallet_type_cash",
                )
                SelectableGlassChip(
                    label = strings.walletTypeDigital,
                    selected = type == WalletType.DIGITAL,
                    onClick = {
                        type = WalletType.DIGITAL
                        if (subType == "Cash") subType = "DANA"
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "wallet_type_digital",
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (type == WalletType.DIGITAL) {
            Text(strings.accountTypeLabel, style = MaterialTheme.typography.labelMedium, color = colors.secondaryText)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                digitalSubTypes.forEach { st ->
                    SelectableGlassChip(
                        label = st,
                        selected = subType == st,
                        onClick = {
                            subType = st
                            if (name.isBlank()) name = st
                        },
                        yieldToParentScroll = true,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        GlassInputField(
            value = name,
            onValueChange = {
                name = it
                error = null
            },
            label = strings.walletNameLabel,
            placeholder = if (type == WalletType.CASH) "Dompet Kos" else "DANA / BCA",
            testTag = "wallet_name_input",
        )
        Spacer(modifier = Modifier.height(10.dp))
        GlassInputField(
            value = balanceText,
            onValueChange = { balanceText = it.filter { c -> c.isDigit() }.take(13) },
            label = strings.balanceLabel,
            prefix = { Text("Rp ", style = MonoAmountBody, color = colors.secondaryText) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            testTag = "wallet_balance_input",
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            GlassButton(onClick = onDismiss, isPrimary = false, modifier = Modifier.weight(1f)) {
                Text(strings.cancelButton)
            }
            GlassButton(
                onClick = {
                    if (name.trim().isEmpty()) {
                        error = strings.nameRequiredError
                        return@GlassButton
                    }
                    val bal = balanceText.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    onSave(name.trim(), type, subType, bal)
                },
                isPrimary = true,
                modifier = Modifier.weight(1f),
                testTag = "save_wallet_button",
            ) {
                Text(strings.saveButton)
            }
        }
    }
}
