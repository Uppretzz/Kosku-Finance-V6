package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.KosKuDatabase
import com.example.data.local.entity.BackupMetadataEntity
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import com.example.data.preferences.PreferencesRepository
import com.example.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

data class BudgetAlertEvent(
    val budgetName: String,
    val percentage: Int,
    val spent: Long,
    val limit: Long,
)

class FinanceRepository(
    private val database: KosKuDatabase,
    private val preferencesRepository: PreferencesRepository,
) {
    private val walletDao = database.walletDao()
    private val categoryDao = database.categoryDao()
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()
    private val savingsGoalDao = database.savingsGoalDao()
    private val backupMetadataDao = database.backupMetadataDao()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var autoBackupJob: Job? = null
    private var onDatabaseMutatedCallback: (suspend () -> Unit)? = null

    private val _budgetAlerts = MutableSharedFlow<BudgetAlertEvent>(extraBufferCapacity = 8)
    val budgetAlerts: SharedFlow<BudgetAlertEvent> = _budgetAlerts.asSharedFlow()

    private val _celebrationEvents = MutableSharedFlow<CelebrationEvent>(extraBufferCapacity = 8)
    val celebrationEvents: SharedFlow<CelebrationEvent> = _celebrationEvents.asSharedFlow()

    val wallets: Flow<List<WalletEntity>> = walletDao.observeAll()
    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val budgets: Flow<List<BudgetEntity>> = budgetDao.observeAll()
    val savingsGoals: Flow<List<SavingsGoalEntity>> = savingsGoalDao.observeAll()
    val backupHistory: Flow<List<BackupMetadataEntity>> = backupMetadataDao.observeRecent()

    fun setAutoBackupCallback(callback: suspend () -> Unit) {
        onDatabaseMutatedCallback = callback
    }

    suspend fun ensureDefaultsSeeded() {
        KosKuDatabase.seedDefaultsIfEmpty(database)
    }

    private fun scheduleDebouncedAutoBackup() {
        autoBackupJob?.cancel()
        autoBackupJob = scope.launch {
            delay(2500L)
            onDatabaseMutatedCallback?.invoke()
        }
    }

    // --- WALLETS ---

    suspend fun createWallet(name: String, type: String, subType: String, initialBalance: Long): Result<Long> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Wallet name is required"))
        val id = database.withTransaction {
            val now = System.currentTimeMillis()
            walletDao.insert(
                WalletEntity(
                    name = cleanName,
                    type = type,
                    subType = subType.ifBlank { if (type == WalletType.CASH) "Cash" else "Other" },
                    balance = initialBalance,
                    isDefault = false,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
        }
        scheduleDebouncedAutoBackup()
        return Result.success(id)
    }

    suspend fun updateWallet(wallet: WalletEntity): Result<Unit> {
        val cleanName = wallet.name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Wallet name is required"))
        database.withTransaction {
            walletDao.update(wallet.copy(name = cleanName, updatedAt = System.currentTimeMillis()))
        }
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    suspend fun deleteWalletSafely(wallet: WalletEntity): Result<Unit> {
        if (wallet.isDefault) {
            return Result.failure(IllegalStateException("Default Cash wallet cannot be deleted"))
        }
        val txCount = transactionDao.countForWallet(wallet.id)
        if (txCount > 0) {
            return Result.failure(
                IllegalStateException("Cannot delete '${wallet.name}' because $txCount transaction(s) reference it. Reassign or delete those transactions first."),
            )
        }
        database.withTransaction {
            walletDao.delete(wallet)
        }
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    // --- CATEGORIES ---

    suspend fun createCategory(name: String, type: String, iconKey: String = "custom"): Result<Long> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Category name is required"))
        val id = categoryDao.insert(
            CategoryEntity(
                name = cleanName,
                type = type,
                iconKey = iconKey,
                isCustom = true,
            ),
        )
        scheduleDebouncedAutoBackup()
        return Result.success(id)
    }

    suspend fun deleteCategory(category: CategoryEntity): Result<Unit> {
        if (!category.isCustom) {
            return Result.failure(IllegalStateException("Default categories cannot be deleted"))
        }
        categoryDao.delete(category)
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    // --- TRANSACTIONS (ATOMIC DOUBLE-ENTRY SAFE BALANCE UPDATES) ---

    suspend fun saveTransaction(
        existingId: Long? = null,
        type: String,
        amount: Long,
        description: String,
        notes: String,
        categoryId: Long?,
        walletId: Long,
        toWalletId: Long?,
        dateMillis: Long,
    ): Result<Long> {
        if (amount <= 0L) {
            return Result.failure(IllegalArgumentException("Amount must be greater than Rp0"))
        }
        val cleanDesc = description.trim()
        if (type != TransactionType.TRANSFER && cleanDesc.isEmpty()) {
            return Result.failure(IllegalArgumentException("Description / Keterangan is required"))
        }
        if (type == TransactionType.TRANSFER) {
            if (toWalletId == null || toWalletId == walletId) {
                return Result.failure(IllegalArgumentException("Select two different wallets for transfer"))
            }
        }

        val finalDesc = if (type == TransactionType.TRANSFER && cleanDesc.isEmpty()) {
            "Internal Transfer"
        } else {
            cleanDesc
        }

        val previousTotalBalance = walletDao.getAllOnce().sumOf { it.balance }

        val savedId = database.withTransaction {
            val now = System.currentTimeMillis()
            if (existingId != null && existingId > 0L) {
                val oldTx = transactionDao.getById(existingId)
                if (oldTx != null) {
                    applyWalletDelta(oldTx, reverse = true, timestamp = now)
                }
            }

            val newTx = TransactionEntity(
                id = existingId ?: 0L,
                type = type,
                amount = amount,
                description = finalDesc,
                notes = notes.trim(),
                categoryId = if (type == TransactionType.TRANSFER) null else categoryId,
                walletId = walletId,
                toWalletId = if (type == TransactionType.TRANSFER) toWalletId else null,
                dateMillis = dateMillis,
                createdAt = if (existingId != null && existingId > 0L) {
                    transactionDao.getById(existingId)?.createdAt ?: now
                } else {
                    now
                },
                updatedAt = now,
            )

            val id = transactionDao.insert(newTx)
            applyWalletDelta(newTx, reverse = false, timestamp = now)
            id
        }

        val newTotalBalance = walletDao.getAllOnce().sumOf { it.balance }
        if (newTotalBalance > previousTotalBalance) {
            val alreadyCelebrated = preferencesRepository.getCelebratedMilestonesOnce()
            val newlyCrossed = BalanceMilestones.findNewlyCrossedMilestones(
                previousBalance = previousTotalBalance,
                newBalance = newTotalBalance,
                alreadyCelebrated = alreadyCelebrated,
            )
            if (newlyCrossed.isNotEmpty()) {
                preferencesRepository.markMilestonesCelebrated(newlyCrossed)
                _celebrationEvents.tryEmit(
                    CelebrationEvent.BalanceMilestone(
                        milestoneAmount = newlyCrossed.max(),
                        totalBalance = newTotalBalance,
                    ),
                )
            }
        }

        if (type == TransactionType.EXPENSE) {
            checkBudgetThresholdsForDate(dateMillis, categoryId)
        }

        scheduleDebouncedAutoBackup()
        return Result.success(savedId)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity): Result<Unit> {
        database.withTransaction {
            val existing = transactionDao.getById(transaction.id) ?: return@withTransaction
            applyWalletDelta(existing, reverse = true, timestamp = System.currentTimeMillis())
            transactionDao.delete(existing)
        }
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    private suspend fun applyWalletDelta(tx: TransactionEntity, reverse: Boolean, timestamp: Long) {
        val factor = if (reverse) -1L else 1L
        when (tx.type) {
            TransactionType.INCOME -> {
                walletDao.adjustBalance(tx.walletId, tx.amount * factor, timestamp)
            }
            TransactionType.EXPENSE -> {
                walletDao.adjustBalance(tx.walletId, -tx.amount * factor, timestamp)
            }
            TransactionType.TRANSFER -> {
                walletDao.adjustBalance(tx.walletId, -tx.amount * factor, timestamp)
                tx.toWalletId?.let { destId ->
                    walletDao.adjustBalance(destId, tx.amount * factor, timestamp)
                }
            }
        }
    }

    private suspend fun checkBudgetThresholdsForDate(dateMillis: Long, categoryId: Long?) {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = dateMillis }
        val year = cal.get(java.util.Calendar.YEAR)
        val month = cal.get(java.util.Calendar.MONTH)
        val ym = Formatters.yearMonthKey(year, month)
        val start = Formatters.startOfMonthMillis(year, month)
        val end = Formatters.endOfMonthMillis(year, month)

        val allBudgets = budgetDao.getAllOnce().filter { it.yearMonth == ym }
        if (allBudgets.isEmpty()) return

        val monthExpenses = transactionDao.getAllOnce().filter {
            it.type == TransactionType.EXPENSE && it.dateMillis in start..end
        }

        allBudgets.forEach { budget ->
            val relevant = budget.categoryId == null || budget.categoryId == categoryId
            if (relevant && budget.limitAmount > 0L) {
                val spent = if (budget.categoryId == null) {
                    monthExpenses.sumOf { it.amount }
                } else {
                    monthExpenses.filter { it.categoryId == budget.categoryId }.sumOf { it.amount }
                }
                val pct = ((spent * 100L) / budget.limitAmount).toInt()
                if ((pct >= 100 && budget.notifyAt100) || (pct >= 80 && budget.notifyAt80)) {
                    _budgetAlerts.tryEmit(
                        BudgetAlertEvent(
                            budgetName = budget.name,
                            percentage = pct,
                            spent = spent,
                            limit = budget.limitAmount,
                        ),
                    )
                }
            }
        }
    }

    // --- BUDGETS ---

    suspend fun saveBudget(
        existingId: Long? = null,
        name: String,
        categoryId: Long?,
        limitAmount: Long,
        yearMonth: String,
        notifyAt80: Boolean = true,
        notifyAt100: Boolean = true,
    ): Result<Long> {
        if (limitAmount <= 0L) return Result.failure(IllegalArgumentException("Budget limit must be greater than Rp0"))
        val cleanName = name.trim().ifEmpty { "Monthly Budget" }
        val id = budgetDao.insert(
            BudgetEntity(
                id = existingId ?: 0L,
                name = cleanName,
                categoryId = categoryId,
                limitAmount = limitAmount,
                yearMonth = yearMonth,
                notifyAt80 = notifyAt80,
                notifyAt100 = notifyAt100,
            ),
        )
        scheduleDebouncedAutoBackup()
        return Result.success(id)
    }

    suspend fun deleteBudget(budget: BudgetEntity) {
        budgetDao.delete(budget)
        scheduleDebouncedAutoBackup()
    }

    // --- SAVINGS GOALS ---

    suspend fun saveSavingsGoal(
        existingId: Long? = null,
        name: String,
        targetAmount: Long,
        savedAmount: Long,
        targetDateMillis: Long?,
        imagePath: String? = null,
    ): Result<Long> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Goal name is required"))
        if (targetAmount <= 0L) return Result.failure(IllegalArgumentException("Target amount must be greater than Rp0"))

        val cleanSaved = savedAmount.coerceAtLeast(0L)
        val existingGoal = if (existingId != null && existingId > 0L) {
            savingsGoalDao.getById(existingId)
        } else {
            null
        }
        val preservedCelebrated = if (existingGoal != null && existingGoal.targetAmount == targetAmount) {
            existingGoal.celebratedTargetAmount
        } else {
            null
        }
        val shouldCelebrate = cleanSaved >= targetAmount && preservedCelebrated != targetAmount
        val nextCelebrated = if (shouldCelebrate) targetAmount else preservedCelebrated

        val now = System.currentTimeMillis()
        val id = savingsGoalDao.insert(
            SavingsGoalEntity(
                id = existingId ?: 0L,
                name = cleanName,
                targetAmount = targetAmount,
                savedAmount = cleanSaved,
                targetDateMillis = targetDateMillis,
                imagePath = imagePath,
                celebratedTargetAmount = nextCelebrated,
                createdAt = existingGoal?.createdAt ?: now,
                updatedAt = now,
            ),
        )
        if (shouldCelebrate) {
            _celebrationEvents.tryEmit(
                CelebrationEvent.WishlistAchieved(
                    goalId = id,
                    goalName = cleanName,
                    targetAmount = targetAmount,
                    savedAmount = cleanSaved,
                ),
            )
        }
        scheduleDebouncedAutoBackup()
        return Result.success(id)
    }

    suspend fun contributeToSavingsGoal(
        goal: SavingsGoalEntity,
        amount: Long,
        recordWalletExpenseId: Long? = null,
    ): Result<Unit> {
        if (amount <= 0L) return Result.failure(IllegalArgumentException("Contribution must be greater than Rp0"))
        var achievedEvent: CelebrationEvent.WishlistAchieved? = null

        database.withTransaction {
            val current = savingsGoalDao.getById(goal.id) ?: goal
            val newSaved = current.savedAmount + amount
            val shouldCelebrate = current.targetAmount > 0L &&
                newSaved >= current.targetAmount &&
                current.celebratedTargetAmount != current.targetAmount
            val now = System.currentTimeMillis()

            savingsGoalDao.update(
                current.copy(
                    savedAmount = newSaved,
                    celebratedTargetAmount = if (shouldCelebrate) current.targetAmount else current.celebratedTargetAmount,
                    updatedAt = now,
                ),
            )
            if (shouldCelebrate) {
                achievedEvent = CelebrationEvent.WishlistAchieved(
                    goalId = current.id,
                    goalName = current.name,
                    targetAmount = current.targetAmount,
                    savedAmount = newSaved,
                )
            }
            if (recordWalletExpenseId != null) {
                val savingsCat = categoryDao.getAllOnce()
                    .firstOrNull { it.type == TransactionType.EXPENSE && it.name.equals("Savings", ignoreCase = true) }
                val tx = TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amount = amount,
                    description = "Savings: ${current.name}",
                    notes = "Recorded contribution to savings goal",
                    categoryId = savingsCat?.id,
                    walletId = recordWalletExpenseId,
                    dateMillis = now,
                    createdAt = now,
                    updatedAt = now,
                )
                transactionDao.insert(tx)
                applyWalletDelta(tx, reverse = false, timestamp = now)
            }
        }
        achievedEvent?.let { _celebrationEvents.tryEmit(it) }
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        savingsGoalDao.delete(goal)
        scheduleDebouncedAutoBackup()
    }

    // --- DEMO MODE (ONLY WHEN EXPLICITLY ACTIVATED BY USER) ---

    suspend fun activateDemoMode() {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        database.withTransaction {
            clearAllFinancialDataInternal()
            val cats = KosKuDatabase.defaultCategories()
            categoryDao.insertAll(cats)
            val savedCats = categoryDao.getAllOnce()

            val cashId = walletDao.insert(
                WalletEntity(name = "Cash", type = WalletType.CASH, subType = "Cash", balance = 425_000L, isDefault = true),
            )
            val danaId = walletDao.insert(
                WalletEntity(name = "DANA", type = WalletType.DIGITAL, subType = "DANA", balance = 850_000L),
            )
            val bcaId = walletDao.insert(
                WalletEntity(name = "BCA Mobile", type = WalletType.DIGITAL, subType = "Bank", balance = 2_450_000L),
            )

            fun catId(name: String): Long? = savedCats.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id

            val demoTxs = listOf(
                TransactionEntity(
                    type = TransactionType.INCOME,
                    amount = 2_500_000L,
                    description = "Uang bulanan dari orang tua",
                    categoryId = catId("Uang bulanan"),
                    walletId = bcaId,
                    dateMillis = now - 5 * dayMs,
                ),
                TransactionEntity(
                    type = TransactionType.INCOME,
                    amount = 650_000L,
                    description = "Gaji kerja sampingan desain",
                    categoryId = catId("Gaji"),
                    walletId = danaId,
                    dateMillis = now - 3 * dayMs,
                ),
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amount = 25_000L,
                    description = "Makan siang di warteg",
                    categoryId = catId("Food and drinks"),
                    walletId = cashId,
                    dateMillis = now - 2 * dayMs,
                ),
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amount = 48_000L,
                    description = "Bayar laundry kiloan",
                    categoryId = catId("Laundry"),
                    walletId = danaId,
                    dateMillis = now - dayMs,
                ),
                TransactionEntity(
                    type = TransactionType.EXPENSE,
                    amount = 85_000L,
                    description = "Membeli kebutuhan mandi & tisu",
                    categoryId = catId("Boarding-house needs"),
                    walletId = cashId,
                    dateMillis = now - 4 * 3_600_000L,
                ),
                TransactionEntity(
                    type = TransactionType.TRANSFER,
                    amount = 200_000L,
                    description = "Top up DANA dari BCA",
                    walletId = bcaId,
                    toWalletId = danaId,
                    dateMillis = now - 2 * 3_600_000L,
                ),
            )
            transactionDao.insertAll(demoTxs)

            val (year, month) = Formatters.currentYearMonth()
            val ym = Formatters.yearMonthKey(year, month)
            budgetDao.insert(
                BudgetEntity(
                    name = "Monthly Kos Living",
                    categoryId = null,
                    limitAmount = 2_000_000L,
                    yearMonth = ym,
                ),
            )
            budgetDao.insert(
                BudgetEntity(
                    name = "Food & Coffee",
                    categoryId = catId("Food and drinks"),
                    limitAmount = 750_000L,
                    yearMonth = ym,
                ),
            )

            savingsGoalDao.insert(
                SavingsGoalEntity(
                    name = "Emergency Fund",
                    targetAmount = 5_000_000L,
                    savedAmount = 1_250_000L,
                    targetDateMillis = now + 180 * dayMs,
                ),
            )
            savingsGoalDao.insert(
                SavingsGoalEntity(
                    name = "Laptop Upgrade",
                    targetAmount = 12_000_000L,
                    savedAmount = 3_400_000L,
                    targetDateMillis = now + 300 * dayMs,
                ),
            )
        }
        val demoTotal = 425_000L + 850_000L + 2_450_000L
        preferencesRepository.markMilestonesCelebrated(
            BalanceMilestones.tiersUpTo(demoTotal).filter { it <= demoTotal },
        )
        preferencesRepository.setDemoModeActive(true)
    }

    suspend fun clearAllAndResetToClean() {
        database.withTransaction {
            clearAllFinancialDataInternal()
            KosKuDatabase.seedDefaultsIfEmpty(database)
        }
        preferencesRepository.clearCelebratedMilestones()
        preferencesRepository.setDemoModeActive(false)
    }

    suspend fun completeOnboardingInitialSetup(
        cashBalance: Long,
        bankBalance: Long,
    ): Result<Unit> {
        if (cashBalance < 0L || bankBalance < 0L) {
            return Result.failure(IllegalArgumentException("Initial balances cannot be negative"))
        }
        database.withTransaction {
            KosKuDatabase.seedDefaultsIfEmpty(database)
            val now = System.currentTimeMillis()
            val allWallets = walletDao.getAllOnce()
            val defaultCash = allWallets.firstOrNull { it.type == WalletType.CASH }
            if (defaultCash != null) {
                walletDao.update(defaultCash.copy(balance = cashBalance, updatedAt = now))
            } else {
                walletDao.insert(
                    WalletEntity(
                        name = "Cash",
                        type = WalletType.CASH,
                        subType = "Cash",
                        balance = cashBalance,
                        isDefault = true,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }

            val existingDigital = allWallets.firstOrNull { it.type == WalletType.DIGITAL }
            if (existingDigital != null) {
                walletDao.update(existingDigital.copy(balance = bankBalance, updatedAt = now))
            } else if (bankBalance > 0L || allWallets.none { it.type == WalletType.DIGITAL }) {
                walletDao.insert(
                    WalletEntity(
                        name = "Rekening",
                        type = WalletType.DIGITAL,
                        subType = "Bank",
                        balance = bankBalance,
                        isDefault = false,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
            }
        }
        val initialTotal = walletDao.getAllOnce().sumOf { it.balance }
        if (initialTotal > 0L) {
            preferencesRepository.markMilestonesCelebrated(
                BalanceMilestones.tiersUpTo(initialTotal).filter { it <= initialTotal },
            )
        }
        scheduleDebouncedAutoBackup()
        return Result.success(Unit)
    }

    private suspend fun clearAllFinancialDataInternal() {
        transactionDao.deleteAll()
        budgetDao.deleteAll()
        savingsGoalDao.deleteAll()
        walletDao.deleteAll()
        categoryDao.deleteAll()
    }
}
