package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.repository.CelebrationEvent
import com.example.ui.components.AnimatedGlassModalHost
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFloatingActionButton
import com.example.ui.components.GlassInputField
import com.example.ui.components.GlassNavItem
import com.example.ui.components.GlassNavigationBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.TransactionDetailDialog
import com.example.ui.components.TransactionFormSheet
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.screens.AppearanceSettingsScreen
import com.example.ui.screens.BackupRestoreScreen
import com.example.ui.screens.BalanceDetailsScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiquidGlassSettingsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SavingsGoalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.KosKuTheme
import com.example.ui.theme.LocalKosKuColors
import com.example.util.Formatters
import kotlin.math.roundToInt

object KosKuRoutes {
    const val HOME = "home"
    const val TRANSACTIONS = "transactions"
    const val CALENDAR = "calendar"
    const val REPORTS = "reports"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val BALANCE_DETAILS = "balance_details"
    const val BUDGETS = "budgets"
    const val SAVINGS = "savings"
    const val APPEARANCE = "appearance"
    const val LIQUID_GLASS = "liquid_glass"
    const val BACKUP_RESTORE = "backup_restore"
}

private enum class AppRootStage {
    BOOTING,
    SPLASH,
    ONBOARDING,
    MAIN,
}

@Composable
fun KosKuApp(viewModel: KosKuViewModel) {
    val startupAppearance by viewModel.startupAppearance.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val dashboardSummary by viewModel.dashboardSummary.collectAsStateWithLifecycle()
    val budgetProgress by viewModel.budgetProgressList.collectAsStateWithLifecycle()
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()
    val backupPrefs by viewModel.backupPreferences.collectAsStateWithLifecycle()
    val backupHistory by viewModel.backupHistory.collectAsStateWithLifecycle()
    val isBackupBusy by viewModel.isBackupBusy.collectAsStateWithLifecycle()
    val pendingRestorePreview by viewModel.pendingRestorePreview.collectAsStateWithLifecycle()
    val isPinEnabled by viewModel.isPinEnabled.collectAsStateWithLifecycle()
    val demoModeActive by viewModel.demoModeActive.collectAsStateWithLifecycle()
    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()

    var rootStage by rememberSaveable { mutableStateOf(AppRootStage.BOOTING) }
    var splashCompletedOnce by rememberSaveable { mutableStateOf(false) }
    var showSplashPreview by rememberSaveable { mutableStateOf(false) }

    val effectiveAppearance = startupAppearance ?: appearance

    // Wait until BOTH splash/appearance prefs AND onboarding profile finish loading from DataStore
    LaunchedEffect(startupAppearance, userProfile) {
        val loadedPrefs = startupAppearance
        val loadedProfile = userProfile
        if (loadedPrefs != null && loadedProfile != null) {
            when (rootStage) {
                AppRootStage.BOOTING -> {
                    rootStage = if (loadedPrefs.showSplashScreen) {
                        AppRootStage.SPLASH
                    } else {
                        splashCompletedOnce = true
                        if (loadedProfile.onboardingCompleted) AppRootStage.MAIN else AppRootStage.ONBOARDING
                    }
                }
                AppRootStage.SPLASH -> {
                    if (splashCompletedOnce) {
                        rootStage = if (loadedProfile.onboardingCompleted) AppRootStage.MAIN else AppRootStage.ONBOARDING
                    }
                }
                else -> Unit
            }
        }
    }

    KosKuTheme(appearance = effectiveAppearance) {
        val rootBgColor = LocalKosKuColors.current.primaryBg
        val splashFadeMs = effectiveAppearance.splashTransitionDurationMs.coerceIn(300, 2000)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rootBgColor),
        ) {
            AnimatedContent(
                targetState = rootStage,
                transitionSpec = {
                    when {
                        initialState == AppRootStage.BOOTING -> {
                            (EnterTransition.None togetherWith ExitTransition.None) using SizeTransform(clip = false)
                        }
                        initialState == AppRootStage.SPLASH -> {
                            val exitSpec = tween<Float>(
                                durationMillis = splashFadeMs,
                                easing = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f),
                            )
                            val enterDelay = (splashFadeMs * 0.14f).roundToInt()
                            val enterDur = (splashFadeMs - enterDelay).coerceAtLeast(180)
                            val enterSpec = tween<Float>(
                                durationMillis = enterDur,
                                delayMillis = enterDelay,
                                easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f),
                            )
                            ((fadeIn(enterSpec) togetherWith fadeOut(exitSpec)) using SizeTransform(clip = false)).apply {
                                targetContentZIndex = 1f
                            }
                        }
                        else -> {
                            val transitionMs = effectiveAppearance.pageTransitionDurationMs().coerceAtLeast(320)
                            ((fadeIn(tween(transitionMs, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(transitionMs, easing = FastOutSlowInEasing))) using SizeTransform(clip = false)).apply {
                                targetContentZIndex = 1f
                            }
                        }
                    }
                },
                label = "root_stage_transition",
            ) { stage ->
                when (stage) {
                    AppRootStage.BOOTING -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(rootBgColor),
                        )
                    }

                    AppRootStage.SPLASH -> {
                        SplashScreen(
                            durationSeconds = effectiveAppearance.splashDurationSeconds,
                            onFinished = {
                                if (!splashCompletedOnce) {
                                    splashCompletedOnce = true
                                    val loadedProfile = userProfile
                                    if (loadedProfile != null) {
                                        rootStage = if (loadedProfile.onboardingCompleted) {
                                            AppRootStage.MAIN
                                        } else {
                                            AppRootStage.ONBOARDING
                                        }
                                    }
                                }
                            },
                        )
                    }

                    AppRootStage.ONBOARDING -> {
                        OnboardingScreen(
                            onCompleteOnboarding = { name, age, cashBalance, bankBalance ->
                                viewModel.completeOnboarding(name, age, cashBalance, bankBalance) {
                                    rootStage = AppRootStage.MAIN
                                }
                            },
                        )
                    }

                    AppRootStage.MAIN -> {
                        MainAppShell(
                            viewModel = viewModel,
                            appearance = effectiveAppearance,
                            userProfile = userProfile,
                            wallets = wallets,
                            categories = categories,
                            transactions = transactions,
                            dashboardSummary = dashboardSummary,
                            budgetProgress = budgetProgress,
                            savingsGoals = savingsGoals,
                            backupPrefs = backupPrefs,
                            backupHistory = backupHistory,
                            isBackupBusy = isBackupBusy,
                            pendingRestorePreview = pendingRestorePreview,
                            isPinEnabled = isPinEnabled,
                            demoModeActive = demoModeActive,
                            isLocked = isLocked,
                            onPreviewSplash = { showSplashPreview = true },
                        )
                    }
                }
            }

            // Live Splash Screen Preview overlay keeping Settings backstack and user data intact
            BackHandler(enabled = showSplashPreview) {
                showSplashPreview = false
            }
            AnimatedVisibility(
                visible = showSplashPreview,
                enter = fadeIn(
                    animationSpec = tween(
                        durationMillis = (splashFadeMs * 0.35f).roundToInt().coerceIn(180, 480),
                        easing = FastOutSlowInEasing,
                    ),
                ),
                exit = fadeOut(
                    animationSpec = tween(
                        durationMillis = splashFadeMs,
                        easing = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f),
                    ),
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        },
                ) {
                    SplashScreen(
                        durationSeconds = effectiveAppearance.splashDurationSeconds,
                        onFinished = { showSplashPreview = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun MainAppShell(
    viewModel: KosKuViewModel,
    appearance: com.example.ui.theme.AppearancePreferences,
    userProfile: com.example.data.preferences.UserProfileState?,
    wallets: List<com.example.data.local.entity.WalletEntity>,
    categories: List<com.example.data.local.entity.CategoryEntity>,
    transactions: List<TransactionEntity>,
    dashboardSummary: DashboardSummary,
    budgetProgress: List<BudgetProgressItem>,
    savingsGoals: List<com.example.data.local.entity.SavingsGoalEntity>,
    backupPrefs: com.example.data.preferences.BackupPreferences,
    backupHistory: List<com.example.data.local.entity.BackupMetadataEntity>,
    isBackupBusy: Boolean,
    pendingRestorePreview: com.example.data.backup.BackupPreview?,
    isPinEnabled: Boolean,
    demoModeActive: Boolean,
    isLocked: Boolean,
    onPreviewSplash: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var sheetInitialDateMillis by remember { mutableStateOf<Long?>(null) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var inspectingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    val celebrationQueue = remember { mutableStateListOf<CelebrationEvent>() }

    LaunchedEffect(Unit) {
        viewModel.uiMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.budgetAlerts.collect { alert ->
            val msg = if (alert.percentage > 100) {
                "${alert.budgetName} (${alert.percentage}%): ${Formatters.formatRupiah(alert.spent)} / ${Formatters.formatRupiah(alert.limit)}"
            } else {
                "${alert.budgetName} (${alert.percentage}%)"
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.celebrationEvents.collect { event ->
            celebrationQueue.add(event)
        }
    }

    val navItems = remember(strings) {
        listOf(
            GlassNavItem(KosKuRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            GlassNavItem(KosKuRoutes.TRANSACTIONS, strings.navTransactions, Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong, "nav_transactions"),
            GlassNavItem(KosKuRoutes.CALENDAR, strings.navCalendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
            GlassNavItem(KosKuRoutes.REPORTS, strings.navReports, Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_reports"),
            GlassNavItem(KosKuRoutes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomNav = currentRoute in navItems.map { it.route }

    LiquidGlassBackground {
        if (isLocked) {
            PinLockOverlay(
                onUnlock = { pin, onResult -> viewModel.unlockWithPin(pin, onResult) },
            )
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showBottomNav) {
                        GlassNavigationBar(
                            items = navItems,
                            currentRoute = currentRoute,
                            navCornerRadiusDp = appearance.bottomNavRadiusDp,
                            indicatorCornerRadiusDp = appearance.indicatorRadiusDp,
                            indicatorSpeed = appearance.indicatorTransitionSpeed,
                            onSelect = { item ->
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                },
                floatingActionButton = {
                    if (currentRoute == KosKuRoutes.HOME || currentRoute == KosKuRoutes.TRANSACTIONS) {
                        GlassFloatingActionButton(
                            onClick = {
                                editingTransaction = null
                                sheetInitialDateMillis = null
                                sheetInitialType = TransactionType.EXPENSE
                                showTransactionSheet = true
                            },
                            icon = Icons.Rounded.Add,
                            contentDescription = strings.newTransaction,
                            testTag = "global_add_tx_fab",
                        )
                    }
                },
            ) { innerPadding ->
                val animDuration = appearance.pageTransitionDurationMs()

                NavHost(
                    navController = navController,
                    startDestination = KosKuRoutes.HOME,
                    enterTransition = {
                        if (animDuration > 0) fadeIn(tween(animDuration)) else EnterTransition.None
                    },
                    exitTransition = {
                        if (animDuration > 0) fadeOut(tween(animDuration)) else ExitTransition.None
                    },
                ) {
                    composable(KosKuRoutes.HOME) {
                        HomeScreen(
                            summary = dashboardSummary,
                            wallets = wallets,
                            categories = categories,
                            budgetProgress = budgetProgress,
                            savingsGoals = savingsGoals,
                            demoModeActive = demoModeActive,
                            onSeeBalanceDetails = { navController.navigate(KosKuRoutes.BALANCE_DETAILS) },
                            onQuickActionTransaction = { txType ->
                                editingTransaction = null
                                sheetInitialDateMillis = null
                                sheetInitialType = txType
                                showTransactionSheet = true
                            },
                            onOpenCalendar = {
                                navController.navigate(KosKuRoutes.CALENDAR) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenTransactions = {
                                navController.navigate(KosKuRoutes.TRANSACTIONS) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenBudgets = { navController.navigate(KosKuRoutes.BUDGETS) },
                            onOpenSavings = { navController.navigate(KosKuRoutes.SAVINGS) },
                            onTransactionClick = { inspectingTransaction = it },
                            onActivateDemoMode = { viewModel.activateDemoMode() },
                            onClearDemoMode = { viewModel.clearAllFinancialData() },
                            contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        )
                    }

                    composable(KosKuRoutes.TRANSACTIONS) {
                        TransactionsScreen(
                            transactions = transactions,
                            wallets = wallets,
                            categories = categories,
                            onTransactionClick = { inspectingTransaction = it },
                            onAddTransaction = {
                                editingTransaction = null
                                sheetInitialDateMillis = null
                                sheetInitialType = TransactionType.EXPENSE
                                showTransactionSheet = true
                            },
                            contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        )
                    }

                    composable(KosKuRoutes.CALENDAR) {
                        CalendarScreen(
                            transactions = transactions,
                            wallets = wallets,
                            categories = categories,
                            onTransactionClick = { inspectingTransaction = it },
                            onAddTransactionOnDate = { dateMillis ->
                                editingTransaction = null
                                sheetInitialDateMillis = dateMillis
                                sheetInitialType = TransactionType.EXPENSE
                                showTransactionSheet = true
                            },
                            contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        )
                    }

                    composable(KosKuRoutes.REPORTS) {
                        ReportsScreen(
                            transactions = transactions,
                            wallets = wallets,
                            categories = categories,
                            onExportCsv = { uri -> viewModel.exportTransactionsCsvToUri(uri) },
                            contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        )
                    }

                    composable(KosKuRoutes.PROFILE) {
                        ProfileScreen(
                            userProfile = userProfile ?: com.example.data.preferences.UserProfileState(),
                            totalBalance = dashboardSummary.totalBalance,
                            walletCount = wallets.size,
                            transactionCount = transactions.size,
                            wishlistCount = savingsGoals.size,
                            onOpenSettings = { navController.navigate(KosKuRoutes.SETTINGS) },
                            onOpenWallets = { navController.navigate(KosKuRoutes.BALANCE_DETAILS) },
                            onOpenBudgets = { navController.navigate(KosKuRoutes.BUDGETS) },
                            onOpenWishlist = { navController.navigate(KosKuRoutes.SAVINGS) },
                            onOpenBackupRestore = { navController.navigate(KosKuRoutes.BACKUP_RESTORE) },
                            onUpdateProfile = { name, age -> viewModel.updateUserProfile(name, age) },
                            contentBottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding()),
                        )
                    }

                    composable(KosKuRoutes.SETTINGS) {
                        SettingsScreen(
                            appearance = appearance,
                            backupPrefs = backupPrefs,
                            isPinEnabled = isPinEnabled,
                            demoModeActive = demoModeActive,
                            categories = categories,
                            onBack = { navController.popBackStack() },
                            onOpenGlassCustomizer = { navController.navigate(KosKuRoutes.LIQUID_GLASS) },
                            onOpenAppearance = { navController.navigate(KosKuRoutes.APPEARANCE) },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onSetPageTransitionSpeed = { viewModel.setPageTransitionSpeed(it) },
                            onSetIndicatorTransitionSpeed = { viewModel.setIndicatorTransitionSpeed(it) },
                            onSetBottomNavRadius = { viewModel.setBottomNavRadius(it) },
                            onSetIndicatorRadius = { viewModel.setIndicatorRadius(it) },
                            onSetShowSplashScreen = { viewModel.setShowSplashScreen(it) },
                            onSetSplashDuration = { viewModel.setSplashDurationSeconds(it) },
                            onSetSplashTransitionDuration = { viewModel.setSplashTransitionDurationMs(it) },
                            onPreviewSplash = onPreviewSplash,
                            onResetSplashSettings = { viewModel.resetSplashSettings() },
                            onSetConfettiEnabled = { viewModel.setConfettiEnabled(it) },
                            onSetConfettiIntensity = { viewModel.setConfettiIntensity(it) },
                            onOpenBackupRestore = { navController.navigate(KosKuRoutes.BACKUP_RESTORE) },
                            onOpenWallets = { navController.navigate(KosKuRoutes.BALANCE_DETAILS) },
                            onOpenBudgets = { navController.navigate(KosKuRoutes.BUDGETS) },
                            onOpenSavings = { navController.navigate(KosKuRoutes.SAVINGS) },
                            onCreateCategory = { name, type -> viewModel.createCategory(name, type) },
                            onDeleteCategory = { cat -> viewModel.deleteCategory(cat) },
                            onSetPin = { pin -> viewModel.setPin(pin) },
                            onRemovePin = { viewModel.removePin() },
                            onActivateDemoMode = { viewModel.activateDemoMode() },
                            onClearAllData = { viewModel.clearAllFinancialData() },
                        )
                    }

                    composable(KosKuRoutes.BALANCE_DETAILS) {
                        BalanceDetailsScreen(
                            summary = dashboardSummary,
                            onBack = { navController.popBackStack() },
                            onCreateWallet = { name, type, subType, bal ->
                                viewModel.createWallet(name, type, subType, bal)
                            },
                            onUpdateWallet = { wallet -> viewModel.updateWallet(wallet) },
                            onDeleteWallet = { wallet -> viewModel.deleteWalletSafely(wallet) },
                            onQuickTransfer = {
                                editingTransaction = null
                                sheetInitialDateMillis = null
                                sheetInitialType = TransactionType.TRANSFER
                                showTransactionSheet = true
                            },
                        )
                    }

                    composable(KosKuRoutes.BUDGETS) {
                        BudgetsScreen(
                            budgetProgressList = budgetProgress,
                            categories = categories,
                            onBack = { navController.popBackStack() },
                            onSaveBudget = { id, name, catId, limit, ym, n80, n100 ->
                                viewModel.saveBudget(id, name, catId, limit, ym, n80, n100)
                            },
                            onDeleteBudget = { viewModel.deleteBudget(it) },
                        )
                    }

                    composable(KosKuRoutes.SAVINGS) {
                        SavingsGoalsScreen(
                            goals = savingsGoals,
                            wallets = wallets,
                            onBack = { navController.popBackStack() },
                            onSaveGoal = { id, name, target, saved, date, imgPath, prevImgPath ->
                                viewModel.saveSavingsGoal(id, name, target, saved, date, imgPath, prevImgPath)
                            },
                            onContribute = { goal, amount, walletId ->
                                viewModel.contributeToSavingsGoal(goal, amount, walletId)
                            },
                            onDeleteGoal = { viewModel.deleteSavingsGoal(it) },
                        )
                    }

                    composable(KosKuRoutes.APPEARANCE) {
                        AppearanceSettingsScreen(
                            appearance = appearance,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSetAnimationsEnabled = { viewModel.setAnimationsEnabled(it) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(KosKuRoutes.LIQUID_GLASS) {
                        LiquidGlassSettingsScreen(
                            appearance = appearance,
                            onUpdateButtonGlass = { viewModel.updateButtonGlass(it) },
                            onUpdateSurfaceGlass = { viewModel.updateSurfaceGlass(it) },
                            onUpdateIndicatorGlass = { viewModel.updateIndicatorGlass(it) },
                            onResetButtonGlass = { viewModel.resetButtonGlass() },
                            onResetSurfaceGlass = { viewModel.resetSurfaceGlass() },
                            onResetIndicatorGlass = { viewModel.resetIndicatorGlass() },
                            onResetAllGlass = { viewModel.resetAllGlass() },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(KosKuRoutes.BACKUP_RESTORE) {
                        BackupRestoreScreen(
                            backupPrefs = backupPrefs,
                            history = backupHistory,
                            isBusy = isBackupBusy,
                            pendingRestorePreview = pendingRestorePreview,
                            onBack = { navController.popBackStack() },
                            onDirectorySelected = { uri, label -> viewModel.setBackupDirectory(uri, label) },
                            onToggleAutoBackup = { viewModel.setAutoBackupEnabled(it) },
                            onSetRetention = { viewModel.setBackupRetention(it) },
                            onSetScheduleHours = { viewModel.setBackupScheduleHours(it) },
                            onBackupNow = { viewModel.backupNowToSelectedDirectory() },
                            onExportBackupUri = { viewModel.exportBackupToUri(it) },
                            onSelectRestoreUri = { viewModel.inspectRestoreFile(it) },
                            onConfirmRestore = { viewModel.confirmRestore() },
                            onDismissRestore = { viewModel.dismissRestorePreview() },
                        )
                    }
                }
            }

            AnimatedGlassModalHost(targetState = inspectingTransaction) { tx, visible, onExitFinished ->
                val walletMap = wallets.associateBy { it.id }
                val categoryMap = categories.associateBy { it.id }
                TransactionDetailDialog(
                    transaction = tx,
                    category = tx.categoryId?.let { categoryMap[it] },
                    wallet = walletMap[tx.walletId],
                    toWallet = tx.toWalletId?.let { walletMap[it] },
                    onDismiss = { inspectingTransaction = null },
                    onEdit = {
                        editingTransaction = tx
                        sheetInitialType = tx.type
                        sheetInitialDateMillis = null
                        inspectingTransaction = null
                        showTransactionSheet = true
                    },
                    onDelete = {
                        viewModel.deleteTransaction(tx)
                        inspectingTransaction = null
                    },
                    visible = visible,
                    onExitFinished = onExitFinished,
                )
            }

            val sheetRequest = if (showTransactionSheet) {
                Triple(sheetInitialType, sheetInitialDateMillis, editingTransaction)
            } else {
                null
            }
            AnimatedGlassModalHost(targetState = sheetRequest) { (type, dateMillis, editTx), visible, onExitFinished ->
                TransactionFormSheet(
                    initialType = type,
                    initialDateMillis = dateMillis,
                    existingTransaction = editTx,
                    wallets = wallets,
                    categories = categories,
                    onDismiss = {
                        showTransactionSheet = false
                        editingTransaction = null
                    },
                    onAddCustomCategory = { name, catType -> viewModel.createCategory(name, catType) },
                    onSave = { existingId, saveType, amount, desc, notes, catId, walletId, toWalletId, saveDateMillis ->
                        viewModel.saveTransaction(
                            existingId = existingId,
                            type = saveType,
                            amount = amount,
                            description = desc,
                            notes = notes,
                            categoryId = catId,
                            walletId = walletId,
                            toWalletId = toWalletId,
                            dateMillis = saveDateMillis,
                            onSuccess = {
                                showTransactionSheet = false
                                editingTransaction = null
                            },
                        )
                    },
                    visible = visible,
                    onExitFinished = onExitFinished,
                )
            }

            AnimatedGlassModalHost(targetState = celebrationQueue.firstOrNull()) { activeCelebration, visible, onExitFinished ->
                CelebrationOverlay(
                    event = activeCelebration,
                    confettiEnabled = appearance.confettiEnabled,
                    confettiIntensity = appearance.confettiIntensity,
                    animationsEnabled = appearance.animationsEnabled,
                    onDismiss = {
                        if (celebrationQueue.isNotEmpty()) {
                            celebrationQueue.removeAt(0)
                        }
                    },
                    visible = visible,
                    onExitFinished = onExitFinished,
                )
            }
        }
    }
}

@Composable
private fun PinLockOverlay(
    onUnlock: (String, (Boolean) -> Unit) -> Unit,
) {
    val colors = LocalKosKuColors.current
    val strings = LocalAppStrings.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(modifier = Modifier.widthIn(max = 380.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = strings.unlockButton, tint = colors.primaryText, modifier = Modifier.size(36.dp))
                Text(strings.appName, style = MaterialTheme.typography.titleLarge)
                GlassInputField(
                    value = pin,
                    onValueChange = {
                        pin = it.filter { c -> c.isDigit() }.take(6)
                        error = null
                    },
                    label = "PIN",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    testTag = "unlock_pin_input",
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodyMedium, color = colors.expense)
                }
                Spacer(modifier = Modifier.height(4.dp))
                GlassButton(
                    onClick = {
                        onUnlock(pin) { ok ->
                            if (!ok) error = strings.pinInvalidError
                        }
                    },
                    isPrimary = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "unlock_button",
                ) {
                    Text(strings.unlockButton)
                }
            }
        }
    }
}
