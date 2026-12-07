package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.KosKuApplication
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPreview
import com.example.data.local.entity.BackupMetadataEntity
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import com.example.data.preferences.BackupPreferences
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserProfileState
import com.example.data.repository.BudgetAlertEvent
import com.example.data.repository.CelebrationEvent
import com.example.data.repository.FinanceRepository
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.GlassLayerConfig
import com.example.ui.theme.ThemeMode
import com.example.util.Formatters
import com.example.util.WishlistPhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
    val totalBalance: Long = 0L,
    val cashBalance: Long = 0L,
    val digitalBalance: Long = 0L,
    val monthlyIncome: Long = 0L,
    val monthlyExpense: Long = 0L,
    val cashWallets: List<WalletEntity> = emptyList(),
    val digitalWallets: List<WalletEntity> = emptyList(),
    val recentTransactions: List<TransactionEntity> = emptyList(),
)

data class BudgetProgressItem(
    val budget: BudgetEntity,
    val categoryName: String,
    val spentAmount: Long,
    val remainingAmount: Long,
    val percentage: Int,
)

class KosKuViewModel(
    private val financeRepository: FinanceRepository,
    private val preferencesRepository: PreferencesRepository,
    private val backupManager: BackupManager,
) : ViewModel() {

    val wallets: StateFlow<List<WalletEntity>> = financeRepository.wallets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<CategoryEntity>> = financeRepository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = financeRepository.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<BudgetEntity>> = financeRepository.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoalEntity>> = financeRepository.savingsGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val backupHistory: StateFlow<List<BackupMetadataEntity>> = financeRepository.backupHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val startupAppearance: StateFlow<AppearancePreferences?> = preferencesRepository.appearanceFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val appearance: StateFlow<AppearancePreferences> = preferencesRepository.appearanceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppearancePreferences())

    val userProfile: StateFlow<UserProfileState?> = preferencesRepository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val backupPreferences: StateFlow<BackupPreferences> = preferencesRepository.backupPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BackupPreferences())

    val isPinEnabled: StateFlow<Boolean> = preferencesRepository.isPinEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val demoModeActive: StateFlow<Boolean> = preferencesRepository.demoModeActiveFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val dashboardSummary: StateFlow<DashboardSummary> = combine(wallets, transactions) { walletList, txList ->
        val cashWallets = walletList.filter { it.type == WalletType.CASH }
        val digitalWallets = walletList.filter { it.type == WalletType.DIGITAL }
        val cashBal = cashWallets.sumOf { it.balance }
        val digitalBal = digitalWallets.sumOf { it.balance }

        val (year, month) = Formatters.currentYearMonth()
        val monthStart = Formatters.startOfMonthMillis(year, month)
        val monthEnd = Formatters.endOfMonthMillis(year, month)

        val currentMonthTxs = txList.filter { it.dateMillis in monthStart..monthEnd }
        val monthIncome = currentMonthTxs
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val monthExpense = currentMonthTxs
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }

        DashboardSummary(
            totalBalance = cashBal + digitalBal,
            cashBalance = cashBal,
            digitalBalance = digitalBal,
            monthlyIncome = monthIncome,
            monthlyExpense = monthExpense,
            cashWallets = cashWallets,
            digitalWallets = digitalWallets,
            recentTransactions = txList.take(8),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    val budgetProgressList: StateFlow<List<BudgetProgressItem>> = combine(
        budgets,
        transactions,
        categories,
    ) { budgetList, txList, catList ->
        val catMap = catList.associateBy { it.id }
        budgetList.map { b ->
            val parts = b.yearMonth.split("-")
            val y = parts.getOrNull(0)?.toIntOrNull() ?: Formatters.currentYearMonth().first
            val m = (parts.getOrNull(1)?.toIntOrNull() ?: (Formatters.currentYearMonth().second + 1)) - 1
            val start = Formatters.startOfMonthMillis(y, m)
            val end = Formatters.endOfMonthMillis(y, m)
            val spent = txList.filter { tx ->
                tx.type == TransactionType.EXPENSE &&
                    tx.dateMillis in start..end &&
                    (b.categoryId == null || tx.categoryId == b.categoryId)
            }.sumOf { it.amount }
            val pct = if (b.limitAmount > 0L) ((spent * 100L) / b.limitAmount).toInt() else 0
            BudgetProgressItem(
                budget = b,
                categoryName = b.categoryId?.let { catMap[it]?.name } ?: "All Expenses (Monthly)",
                spentAmount = spent,
                remainingAmount = b.limitAmount - spent,
                percentage = pct,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    val budgetAlerts: SharedFlow<BudgetAlertEvent> = financeRepository.budgetAlerts

    val celebrationEvents: SharedFlow<CelebrationEvent> = financeRepository.celebrationEvents

    private val _isBackupBusy = MutableStateFlow(false)
    val isBackupBusy: StateFlow<Boolean> = _isBackupBusy.asStateFlow()

    private val _pendingRestorePreview = MutableStateFlow<BackupPreview?>(null)
    val pendingRestorePreview: StateFlow<BackupPreview?> = _pendingRestorePreview.asStateFlow()

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.isPinEnabledFlow.collect { enabled ->
                if (!enabled) _isLocked.value = false
            }
        }
    }

    fun lockIfPinConfigured() {
        viewModelScope.launch {
            if (preferencesRepository.isPinEnabledFlow.first()) {
                _isLocked.value = true
            }
        }
    }

    fun unlockWithPin(pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = preferencesRepository.verifyPin(pin)
            if (ok) _isLocked.value = false
            onResult(ok)
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            preferencesRepository.setPin(pin)
            _uiMessages.tryEmit("App PIN lock enabled")
        }
    }

    fun removePin() {
        viewModelScope.launch {
            preferencesRepository.clearPin()
            _isLocked.value = false
            _uiMessages.tryEmit("App PIN lock disabled")
        }
    }

    // --- TRANSACTIONS ---

    fun saveTransaction(
        existingId: Long? = null,
        type: String,
        amount: Long,
        description: String,
        notes: String,
        categoryId: Long?,
        walletId: Long,
        toWalletId: Long?,
        dateMillis: Long,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = financeRepository.saveTransaction(
                existingId = existingId,
                type = type,
                amount = amount,
                description = description,
                notes = notes,
                categoryId = categoryId,
                walletId = walletId,
                toWalletId = toWalletId,
                dateMillis = dateMillis,
            )
            result.onSuccess {
                _uiMessages.tryEmit(if (existingId != null) "Transaction updated" else "Transaction saved")
                onSuccess()
            }.onFailure {
                _uiMessages.tryEmit(it.message ?: "Could not save transaction")
            }
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            financeRepository.deleteTransaction(tx)
                .onSuccess { _uiMessages.tryEmit("Transaction deleted & balance recalculated") }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Delete failed") }
        }
    }

    // --- WALLETS ---

    fun createWallet(name: String, type: String, subType: String, initialBalance: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            financeRepository.createWallet(name, type, subType, initialBalance)
                .onSuccess {
                    _uiMessages.tryEmit("Wallet '$name' created")
                    onSuccess()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Failed to create wallet") }
        }
    }

    fun updateWallet(wallet: WalletEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            financeRepository.updateWallet(wallet)
                .onSuccess {
                    _uiMessages.tryEmit("Wallet updated")
                    onSuccess()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Failed to update wallet") }
        }
    }

    fun deleteWalletSafely(wallet: WalletEntity) {
        viewModelScope.launch {
            financeRepository.deleteWalletSafely(wallet)
                .onSuccess { _uiMessages.tryEmit("Wallet '${wallet.name}' deleted") }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Cannot delete wallet") }
        }
    }

    // --- CATEGORIES ---

    fun createCategory(name: String, type: String) {
        viewModelScope.launch {
            financeRepository.createCategory(name, type)
                .onSuccess { _uiMessages.tryEmit("Category '$name' added") }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Failed to add category") }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            financeRepository.deleteCategory(category)
                .onSuccess { _uiMessages.tryEmit("Category removed") }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Cannot remove default category") }
        }
    }

    // --- BUDGETS ---

    fun saveBudget(
        existingId: Long? = null,
        name: String,
        categoryId: Long?,
        limitAmount: Long,
        yearMonth: String,
        notifyAt80: Boolean,
        notifyAt100: Boolean,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            financeRepository.saveBudget(existingId, name, categoryId, limitAmount, yearMonth, notifyAt80, notifyAt100)
                .onSuccess {
                    _uiMessages.tryEmit("Budget saved")
                    onSuccess()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Could not save budget") }
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            financeRepository.deleteBudget(budget)
            _uiMessages.tryEmit("Budget deleted")
        }
    }

    // --- SAVINGS GOALS ---

    fun saveSavingsGoal(
        existingId: Long? = null,
        name: String,
        targetAmount: Long,
        savedAmount: Long,
        targetDateMillis: Long?,
        imagePath: String? = null,
        previousImagePath: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            financeRepository.saveSavingsGoal(existingId, name, targetAmount, savedAmount, targetDateMillis, imagePath)
                .onSuccess {
                    if (previousImagePath != null && previousImagePath != imagePath) {
                        WishlistPhotoStorage.deletePhotoIfManaged(previousImagePath)
                    }
                    _uiMessages.tryEmit("Wishlist saved")
                    onSuccess()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Could not save goal") }
        }
    }

    fun contributeToSavingsGoal(goal: SavingsGoalEntity, amount: Long, walletIdForTransaction: Long?, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            financeRepository.contributeToSavingsGoal(goal, amount, walletIdForTransaction)
                .onSuccess {
                    _uiMessages.tryEmit("Savings progress updated")
                    onSuccess()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Contribution failed") }
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch {
            financeRepository.deleteSavingsGoal(goal)
            WishlistPhotoStorage.deletePhotoIfManaged(goal.imagePath)
            _uiMessages.tryEmit("Wishlist item deleted")
        }
    }

    // --- ONBOARDING & PROFILE ---

    fun completeOnboarding(name: String, age: Int, cashBalance: Long, bankBalance: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            preferencesRepository.saveUserProfile(name, age)
            financeRepository.completeOnboardingInitialSetup(cashBalance, bankBalance)
                .onSuccess {
                    preferencesRepository.setOnboardingCompleted(true)
                    onDone()
                }
                .onFailure { _uiMessages.tryEmit(it.message ?: "Failed to save initial balances") }
        }
    }

    fun updateUserProfile(name: String, age: Int) {
        viewModelScope.launch {
            preferencesRepository.saveUserProfile(name, age)
            _uiMessages.tryEmit("Profile updated")
        }
    }

    // --- APPEARANCE, LANGUAGE, NAVIGATION & LIQUID GLASS ---

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepository.setThemeMode(mode) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAnimationsEnabled(enabled) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setPageTransitionSpeed(speed: Float) {
        viewModelScope.launch { preferencesRepository.setPageTransitionSpeed(speed) }
    }

    fun setIndicatorTransitionSpeed(speed: Float) {
        viewModelScope.launch { preferencesRepository.setIndicatorTransitionSpeed(speed) }
    }

    fun setBottomNavRadius(radiusDp: Float) {
        viewModelScope.launch { preferencesRepository.setBottomNavRadius(radiusDp) }
    }

    fun setIndicatorRadius(radiusDp: Float) {
        viewModelScope.launch { preferencesRepository.setIndicatorRadius(radiusDp) }
    }

    fun setShowSplashScreen(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowSplashScreen(enabled) }
    }

    fun setSplashDurationSeconds(seconds: Float) {
        viewModelScope.launch { preferencesRepository.setSplashDurationSeconds(seconds) }
    }

    fun setSplashTransitionDurationMs(durationMs: Int) {
        viewModelScope.launch { preferencesRepository.setSplashTransitionDurationMs(durationMs) }
    }

    fun resetSplashSettings() {
        viewModelScope.launch {
            preferencesRepository.resetSplashSettings()
            _uiMessages.tryEmit("Splash screen settings reset to defaults")
        }
    }

    fun setConfettiEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setConfettiEnabled(enabled) }
    }

    fun setConfettiIntensity(intensity: Float) {
        viewModelScope.launch { preferencesRepository.setConfettiIntensity(intensity) }
    }

    fun updateButtonGlass(config: GlassLayerConfig) {
        viewModelScope.launch { preferencesRepository.updateButtonGlass(config) }
    }

    fun updateSurfaceGlass(config: GlassLayerConfig) {
        viewModelScope.launch { preferencesRepository.updateSurfaceGlass(config) }
    }

    fun updateIndicatorGlass(config: GlassLayerConfig) {
        viewModelScope.launch { preferencesRepository.updateIndicatorGlass(config) }
    }

    fun resetButtonGlass() {
        viewModelScope.launch {
            preferencesRepository.resetButtonGlass()
            _uiMessages.tryEmit("Button Glass reset to defaults")
        }
    }

    fun resetSurfaceGlass() {
        viewModelScope.launch {
            preferencesRepository.resetSurfaceGlass()
            _uiMessages.tryEmit("Surface Glass reset to defaults")
        }
    }

    fun resetIndicatorGlass() {
        viewModelScope.launch {
            preferencesRepository.resetIndicatorGlass()
            _uiMessages.tryEmit("Page Indicator Glass reset to defaults")
        }
    }

    fun resetAllGlass() {
        viewModelScope.launch {
            preferencesRepository.resetAllGlass()
            _uiMessages.tryEmit("All Liquid Glass settings reset")
        }
    }

    // --- DEMO & RESET ---

    fun activateDemoMode() {
        viewModelScope.launch {
            financeRepository.activateDemoMode()
            _uiMessages.tryEmit("Demo Mode activated with sample Indonesian kos data")
        }
    }

    fun clearAllFinancialData() {
        viewModelScope.launch {
            financeRepository.clearAllAndResetToClean()
            _uiMessages.tryEmit("All financial records cleared")
        }
    }

    // --- BACKUP & RESTORE ---

    fun setBackupDirectory(uri: Uri, displayLabel: String) {
        viewModelScope.launch {
            preferencesRepository.setBackupDirectory(uri.toString(), displayLabel)
            _uiMessages.tryEmit("Backup folder selected: $displayLabel")
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoBackupEnabled(enabled)
            val prefs = preferencesRepository.getBackupPreferencesOnce()
            backupManager.schedulePeriodicAutoBackup(enabled, prefs.scheduleIntervalHours)
        }
    }

    fun setBackupRetention(count: Int) {
        viewModelScope.launch { preferencesRepository.setBackupRetention(count) }
    }

    fun setBackupScheduleHours(hours: Int) {
        viewModelScope.launch {
            preferencesRepository.setBackupIntervalHours(hours)
            val prefs = preferencesRepository.getBackupPreferencesOnce()
            backupManager.schedulePeriodicAutoBackup(prefs.autoBackupEnabled, hours)
        }
    }

    fun backupNowToSelectedDirectory() {
        viewModelScope.launch(Dispatchers.IO) {
            _isBackupBusy.value = true
            backupManager.performBackupToDirectory(isAutoBackup = false)
                .onSuccess { fileName -> _uiMessages.tryEmit("Backup created: $fileName") }
                .onFailure { err -> _uiMessages.tryEmit(err.message ?: "Backup failed") }
            _isBackupBusy.value = false
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _isBackupBusy.value = true
            backupManager.exportBackupToUri(uri)
                .onSuccess { fileName -> _uiMessages.tryEmit("Backup exported: $fileName") }
                .onFailure { err -> _uiMessages.tryEmit(err.message ?: "Export failed") }
            _isBackupBusy.value = false
        }
    }

    fun exportTransactionsCsvToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.exportTransactionsCsvToUri(uri)
                .onSuccess { count -> _uiMessages.tryEmit("Exported $count transactions to CSV") }
                .onFailure { err -> _uiMessages.tryEmit(err.message ?: "CSV export failed") }
        }
    }

    fun inspectRestoreFile(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            backupManager.validateBackupFromUri(uri)
                .onSuccess { preview -> _pendingRestorePreview.value = preview }
                .onFailure { err -> _uiMessages.tryEmit(err.message ?: "Invalid backup file") }
        }
    }

    fun dismissRestorePreview() {
        _pendingRestorePreview.value = null
    }

    fun confirmRestore() {
        val preview = _pendingRestorePreview.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _isBackupBusy.value = true
            backupManager.restoreFromValidatedPreview(preview)
                .onSuccess {
                    _pendingRestorePreview.value = null
                    _uiMessages.tryEmit("Backup restored cleanly (safety copy saved)")
                }
                .onFailure { err ->
                    _uiMessages.tryEmit(err.message ?: "Restore failed")
                }
            _isBackupBusy.value = false
        }
    }

    class Factory(private val app: KosKuApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return KosKuViewModel(
                financeRepository = app.financeRepository,
                preferencesRepository = app.preferencesRepository,
                backupManager = app.backupManager,
            ) as T
        }
    }
}
