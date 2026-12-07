package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupManager
import com.example.data.local.KosKuDatabase
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletType
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.BalanceMilestones
import com.example.data.repository.CelebrationEvent
import com.example.data.repository.FinanceRepository
import com.example.ui.theme.AppLanguage
import com.example.ui.theme.GlassLayerConfig
import com.example.util.Formatters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KosKuFinanceTest {

    private lateinit var context: Context
    private lateinit var db: KosKuDatabase
    private lateinit var prefs: PreferencesRepository
    private lateinit var repo: FinanceRepository
    private lateinit var backupManager: BackupManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, KosKuDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = PreferencesRepository(context)
        repo = FinanceRepository(db, prefs)
        backupManager = BackupManager(context, db, prefs)
        runBlocking {
            prefs.setOnboardingCompleted(false)
            prefs.setLanguage(AppLanguage.INDONESIAN)
            prefs.resetAllGlass()
            prefs.clearPin()
            prefs.clearCelebratedMilestones()
            prefs.setConfettiEnabled(true)
            prefs.setConfettiIntensity(0.75f)
            repo.ensureDefaultsSeeded()
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `rupiah formatter formats integer amounts cleanly`() {
        assertEquals("Rp1.500.000", Formatters.formatRupiah(1_500_000L))
        assertEquals("-Rp25.000", Formatters.formatRupiah(-25_000L))
        assertEquals("+Rp650.000", Formatters.formatRupiah(650_000L, showSign = true))
        assertEquals("Rp0", Formatters.formatRupiah(0L))
    }

    @Test
    fun `income expense transfer and edit keep wallet balances consistent`() = runBlocking {
        val cashWallet = repo.wallets.first().first()
        assertEquals(0L, cashWallet.balance)

        val danaId = repo.createWallet("DANA", WalletType.DIGITAL, "DANA", 100_000L).getOrThrow()
        val incomeCatId = repo.categories.first().first { it.type == TransactionType.INCOME }.id
        val expenseCatId = repo.categories.first().first { it.type == TransactionType.EXPENSE }.id

        // Blank description must fail
        val invalid = repo.saveTransaction(
            type = TransactionType.EXPENSE,
            amount = 20_000L,
            description = "   ",
            notes = "",
            categoryId = expenseCatId,
            walletId = cashWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        )
        assertTrue(invalid.isFailure)

        // Add Income Rp500.000 to Cash
        val txIncId = repo.saveTransaction(
            type = TransactionType.INCOME,
            amount = 500_000L,
            description = "Uang bulanan dari orang tua",
            notes = "",
            categoryId = incomeCatId,
            walletId = cashWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()

        // Transfer Rp150.000 from Cash to DANA
        repo.saveTransaction(
            type = TransactionType.TRANSFER,
            amount = 150_000L,
            description = "Top up DANA",
            notes = "",
            categoryId = null,
            walletId = cashWallet.id,
            toWalletId = danaId,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()

        // Expense Rp30.000 from DANA
        val txExpId = repo.saveTransaction(
            type = TransactionType.EXPENSE,
            amount = 30_000L,
            description = "Makan siang di warteg",
            notes = "",
            categoryId = expenseCatId,
            walletId = danaId,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()

        val walletsAfter = repo.wallets.first().associateBy { it.id }
        assertEquals(350_000L, walletsAfter[cashWallet.id]?.balance)
        assertEquals(220_000L, walletsAfter[danaId]?.balance)
        assertEquals(570_000L, walletsAfter.values.sumOf { it.balance })

        // Safe delete must reject DANA while it has transactions
        assertTrue(repo.deleteWalletSafely(walletsAfter.getValue(danaId)).isFailure)

        // Edit expense from 30k to 50k -> DANA becomes 200k
        val existingExp = db.transactionDao().getById(txExpId)!!
        repo.saveTransaction(
            existingId = existingExp.id,
            type = TransactionType.EXPENSE,
            amount = 50_000L,
            description = existingExp.description,
            notes = "",
            categoryId = expenseCatId,
            walletId = danaId,
            toWalletId = null,
            dateMillis = existingExp.dateMillis,
        ).getOrThrow()

        assertEquals(200_000L, db.walletDao().getById(danaId)?.balance)

        // Delete income transaction -> Cash drops by 500k
        val existingInc = db.transactionDao().getById(txIncId)!!
        repo.deleteTransaction(existingInc).getOrThrow()
        assertEquals(-150_000L, db.walletDao().getById(cashWallet.id)?.balance)
    }

    @Test
    fun `backup payload validates checksum and restores cleanly`() = runBlocking {
        val cash = repo.wallets.first().first()
        val catId = repo.categories.first().first { it.type == TransactionType.INCOME }.id
        repo.saveTransaction(
            type = TransactionType.INCOME,
            amount = 1_200_000L,
            description = "Gaji kerja sampingan",
            notes = "",
            categoryId = catId,
            walletId = cash.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()

        val photoPath = "/data/user/0/com.example/files/wishlist_photos/laptop_test.jpg"
        repo.saveSavingsGoal(
            name = "MacBook Air",
            targetAmount = 15_000_000L,
            savedAmount = 2_500_000L,
            targetDateMillis = null,
            imagePath = photoPath,
        ).getOrThrow()

        val (payload, count) = backupManager.createBackupPayload()
        assertTrue(count > 0)
        val preview = backupManager.validateBackupJson(payload)
        assertEquals(1, preview.transactionCount)
        assertEquals(1, preview.goalCount)

        // Clear all data, then restore from validated preview
        repo.clearAllAndResetToClean()
        assertEquals(0, repo.transactions.first().size)
        assertEquals(0, repo.savingsGoals.first().size)

        backupManager.restoreFromValidatedPreview(preview).getOrThrow()
        val restoredTxs = repo.transactions.first()
        assertEquals(1, restoredTxs.size)
        assertEquals("Gaji kerja sampingan", restoredTxs.first().description)
        assertEquals(1_200_000L, repo.wallets.first().first().balance)

        val restoredGoals = repo.savingsGoals.first()
        assertEquals(1, restoredGoals.size)
        assertEquals(photoPath, restoredGoals.first().imagePath)
    }

    @Test
    fun `button glass and surface glass update independently including refraction`() = runBlocking {
        val customBtn = GlassLayerConfig.DefaultButton.copy(
            blurIntensity = 0.92f,
            transparency = 0.35f,
            refractionIntensity = 0.88f,
        )
        prefs.updateButtonGlass(customBtn)

        val state1 = prefs.appearanceFlow.first()
        assertEquals(0.92f, state1.buttonGlass.blurIntensity, 0.001f)
        assertEquals(0.88f, state1.buttonGlass.refractionIntensity, 0.001f)
        assertEquals(GlassLayerConfig.DefaultSurface.blurIntensity, state1.surfaceGlass.blurIntensity, 0.001f)
        assertEquals(GlassLayerConfig.DefaultSurface.refractionIntensity, state1.surfaceGlass.refractionIntensity, 0.001f)

        val customSurf = GlassLayerConfig.DefaultSurface.copy(
            blurIntensity = 0.12f,
            refractionIntensity = 0.25f,
            borderBrightness = 0.60f,
        )
        prefs.updateSurfaceGlass(customSurf)

        val state2 = prefs.appearanceFlow.first()
        assertEquals(0.92f, state2.buttonGlass.blurIntensity, 0.001f)
        assertEquals(0.88f, state2.buttonGlass.refractionIntensity, 0.001f)
        assertEquals(0.12f, state2.surfaceGlass.blurIntensity, 0.001f)
        assertEquals(0.25f, state2.surfaceGlass.refractionIntensity, 0.001f)
    }

    @Test
    fun `page indicator liquid glass persists all 6 properties and resets independently`() = runBlocking {
        val customIndicator = GlassLayerConfig(
            enabled = true,
            blurIntensity = 0.85f,
            transparency = 0.62f,
            refractionIntensity = 0.91f,
            reflectionIntensity = 0.48f,
            borderBrightness = 0.83f,
            depthIntensity = 0.94f,
        )
        prefs.updateIndicatorGlass(customIndicator)

        val stateAfterInd = prefs.appearanceFlow.first()
        assertEquals(customIndicator.enabled, stateAfterInd.indicatorGlass.enabled)
        assertEquals(0.85f, stateAfterInd.indicatorGlass.blurIntensity, 0.001f)
        assertEquals(0.62f, stateAfterInd.indicatorGlass.transparency, 0.001f)
        assertEquals(0.91f, stateAfterInd.indicatorGlass.refractionIntensity, 0.001f)
        assertEquals(0.48f, stateAfterInd.indicatorGlass.reflectionIntensity, 0.001f)
        assertEquals(0.83f, stateAfterInd.indicatorGlass.borderBrightness, 0.001f)
        assertEquals(0.94f, stateAfterInd.indicatorGlass.depthIntensity, 0.001f)
        assertEquals(GlassLayerConfig.DefaultButton, stateAfterInd.buttonGlass)
        assertEquals(GlassLayerConfig.DefaultSurface, stateAfterInd.surfaceGlass)

        // Updating Button & Surface must not disturb custom Indicator settings
        val customBtn = GlassLayerConfig.DefaultButton.copy(blurIntensity = 0.15f)
        val customSurf = GlassLayerConfig.DefaultSurface.copy(transparency = 0.44f)
        prefs.updateButtonGlass(customBtn)
        prefs.updateSurfaceGlass(customSurf)

        val stateBoth = prefs.appearanceFlow.first()
        assertEquals(0.94f, stateBoth.indicatorGlass.depthIntensity, 0.001f)
        assertEquals(0.15f, stateBoth.buttonGlass.blurIntensity, 0.001f)
        assertEquals(0.44f, stateBoth.surfaceGlass.transparency, 0.001f)

        // Resetting Indicator must leave Button & Surface customizations intact
        prefs.resetIndicatorGlass()
        val stateAfterReset = prefs.appearanceFlow.first()
        assertEquals(GlassLayerConfig.DefaultIndicator, stateAfterReset.indicatorGlass)
        assertEquals(0.15f, stateAfterReset.buttonGlass.blurIntensity, 0.001f)
        assertEquals(0.44f, stateAfterReset.surfaceGlass.transparency, 0.001f)
    }

    @Test
    fun `language animation nav radius and splash settings persist properly`() = runBlocking {
        prefs.resetSplashSettings()
        val initial = prefs.appearanceFlow.first()
        assertEquals(AppLanguage.INDONESIAN, initial.language)
        assertTrue(initial.showSplashScreen)
        assertEquals(4.0f, initial.splashDurationSeconds, 0.001f)
        assertEquals(1200, initial.splashTransitionDurationMs)

        prefs.setLanguage(AppLanguage.ENGLISH)
        prefs.setPageTransitionSpeed(0.95f)
        prefs.setIndicatorTransitionSpeed(0.25f)
        prefs.setBottomNavRadius(34f)
        prefs.setIndicatorRadius(14f)
        prefs.setShowSplashScreen(false)
        prefs.setSplashDurationSeconds(5.5f)
        prefs.setSplashTransitionDurationMs(1800)

        val updated = prefs.appearanceFlow.first()
        assertEquals(AppLanguage.ENGLISH, updated.language)
        assertEquals(0.95f, updated.pageTransitionSpeed, 0.001f)
        assertEquals(0.25f, updated.indicatorTransitionSpeed, 0.001f)
        assertEquals(34f, updated.bottomNavRadiusDp, 0.001f)
        assertEquals(14f, updated.indicatorRadiusDp, 0.001f)
        assertFalse(updated.showSplashScreen)
        assertEquals(5.5f, updated.splashDurationSeconds, 0.001f)
        assertEquals(1800, updated.splashTransitionDurationMs)

        // Verify range clamping and independent reset
        prefs.setSplashDurationSeconds(9.0f)
        prefs.setSplashTransitionDurationMs(50)
        val clamped = prefs.appearanceFlow.first()
        assertEquals(6.0f, clamped.splashDurationSeconds, 0.001f)
        assertEquals(300, clamped.splashTransitionDurationMs)

        prefs.resetSplashSettings()
        val afterReset = prefs.appearanceFlow.first()
        assertTrue(afterReset.showSplashScreen)
        assertEquals(4.0f, afterReset.splashDurationSeconds, 0.001f)
        assertEquals(1200, afterReset.splashTransitionDurationMs)
        // Language & other settings must stay untouched
        assertEquals(AppLanguage.ENGLISH, afterReset.language)
    }

    @Test
    fun `onboarding initial setup sets cash and bank wallets idempotently and saves profile`() = runBlocking {
        val beforeProfile = prefs.userProfileFlow.first()
        assertFalse(beforeProfile.onboardingCompleted)

        repo.completeOnboardingInitialSetup(cashBalance = 350_000L, bankBalance = 1_650_000L).getOrThrow()
        // Calling a second time must update, not duplicate wallets
        repo.completeOnboardingInitialSetup(cashBalance = 400_000L, bankBalance = 2_000_000L).getOrThrow()

        prefs.saveUserProfile(name = "Rizky", age = 21)
        prefs.setOnboardingCompleted(true)

        val wallets = repo.wallets.first()
        assertEquals(1, wallets.count { it.type == WalletType.CASH })
        assertEquals(1, wallets.count { it.type == WalletType.DIGITAL })
        assertEquals(400_000L, wallets.first { it.type == WalletType.CASH }.balance)
        assertEquals(2_000_000L, wallets.first { it.type == WalletType.DIGITAL }.balance)

        val afterProfile = prefs.userProfileFlow.first()
        assertTrue(afterProfile.onboardingCompleted)
        assertEquals("Rizky", afterProfile.name)
        assertEquals(21, afterProfile.age)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `wishlist goal celebrates once when target reached and resets only when target edited higher`() = runBlocking {
        val events = mutableListOf<CelebrationEvent>()
        val job = launch(UnconfinedTestDispatcher()) {
            repo.celebrationEvents.collect { events.add(it) }
        }

        val cashBefore = repo.wallets.first().sumOf { it.balance }
        val goalId = repo.saveSavingsGoal(
            name = "Headphones",
            targetAmount = 500_000L,
            savedAmount = 200_000L,
            targetDateMillis = null,
        ).getOrThrow()
        assertEquals(0, events.size)

        val goal1 = repo.savingsGoals.first().first { it.id == goalId }
        // Contribute +300k -> reaches 500k target -> must emit 1 WishlistAchieved
        repo.contributeToSavingsGoal(goal1, 300_000L, recordWalletExpenseId = null).getOrThrow()
        assertEquals(1, events.size)
        val firstEvent = events.first() as CelebrationEvent.WishlistAchieved
        assertEquals("Headphones", firstEvent.goalName)
        assertEquals(500_000L, firstEvent.targetAmount)
        // Wallet balances must NOT have been auto-altered
        assertEquals(cashBefore, repo.wallets.first().sumOf { it.balance })

        // Contributing further or re-saving with same target must NOT re-trigger
        val goalAfterHit = repo.savingsGoals.first().first { it.id == goalId }
        assertEquals(500_000L, goalAfterHit.celebratedTargetAmount)
        repo.contributeToSavingsGoal(goalAfterHit, 50_000L, recordWalletExpenseId = null).getOrThrow()
        assertEquals(1, events.size)

        // Raising target to 800k clears celebrated status until 800k is reached
        repo.saveSavingsGoal(
            existingId = goalId,
            name = "Headphones",
            targetAmount = 800_000L,
            savedAmount = 550_000L,
            targetDateMillis = null,
        ).getOrThrow()
        val editedGoal = repo.savingsGoals.first().first { it.id == goalId }
        assertNull(editedGoal.celebratedTargetAmount)
        assertEquals(1, events.size)

        repo.contributeToSavingsGoal(editedGoal, 250_000L, recordWalletExpenseId = null).getOrThrow()
        assertEquals(2, events.size)
        val secondEvent = events.last() as CelebrationEvent.WishlistAchieved
        assertEquals(800_000L, secondEvent.targetAmount)

        job.cancel()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `balance milestones celebrate highest crossed upward tier only once and ignore onboarding`() = runBlocking {
        val events = mutableListOf<CelebrationEvent>()
        val job = launch(UnconfinedTestDispatcher()) {
            repo.celebrationEvents.collect { events.add(it) }
        }

        // Initial onboarding with Rp50.000 must NOT emit celebration
        repo.completeOnboardingInitialSetup(cashBalance = 50_000L, bankBalance = 0L).getOrThrow()
        assertEquals(0, events.size)

        val cashWallet = repo.wallets.first().first { it.type == WalletType.CASH }
        val incCat = repo.categories.first().first { it.type == TransactionType.INCOME }.id
        val expCat = repo.categories.first().first { it.type == TransactionType.EXPENSE }.id

        // Income +200k takes total from 50k -> 250k (crosses 100k & 250k) -> ONE popup for 250k
        repo.saveTransaction(
            type = TransactionType.INCOME,
            amount = 200_000L,
            description = "Bonus kos",
            notes = "",
            categoryId = incCat,
            walletId = cashWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()

        assertEquals(1, events.size)
        val milestone1 = events.single() as CelebrationEvent.BalanceMilestone
        assertEquals(250_000L, milestone1.milestoneAmount)
        assertEquals(250_000L, milestone1.totalBalance)

        // Drop below 100k via expense (-170k -> 80k) -> no celebration
        repo.saveTransaction(
            type = TransactionType.EXPENSE,
            amount = 170_000L,
            description = "Bayar listrik",
            notes = "",
            categoryId = expCat,
            walletId = cashWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()
        assertEquals(1, events.size)

        // Recover +180k (80k -> 260k) -> crosses 100k & 250k again, MUST NOT re-celebrate
        repo.saveTransaction(
            type = TransactionType.INCOME,
            amount = 180_000L,
            description = "Refund",
            notes = "",
            categoryId = incCat,
            walletId = cashWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()
        assertEquals(1, events.size)

        // Reset ledger clears milestones so Rp10k can celebrate again on clean slate
        repo.clearAllAndResetToClean()
        val cleanWallet = repo.wallets.first().first { it.type == WalletType.CASH }
        val cleanIncCat = repo.categories.first().first { it.type == TransactionType.INCOME }.id
        repo.saveTransaction(
            type = TransactionType.INCOME,
            amount = 15_000L,
            description = "Tabungan awal bersih",
            notes = "",
            categoryId = cleanIncCat,
            walletId = cleanWallet.id,
            toWalletId = null,
            dateMillis = System.currentTimeMillis(),
        ).getOrThrow()
        assertEquals(2, events.size)
        assertEquals(10_000L, (events.last() as CelebrationEvent.BalanceMilestone).milestoneAmount)

        // Dynamic milestone check above 500M
        val crossedBillion = BalanceMilestones.findNewlyCrossedMilestones(
            previousBalance = 400_000_000L,
            newBalance = 1_200_000_000L,
            alreadyCelebrated = emptySet(),
        )
        assertTrue(1_000_000_000L in crossedBillion)

        job.cancel()
    }

    @Test
    fun `confetti preferences persist enable toggle and intensity`() = runBlocking {
        prefs.setConfettiEnabled(false)
        prefs.setConfettiIntensity(0.35f)

        val state = prefs.appearanceFlow.first()
        assertFalse(state.confettiEnabled)
        assertEquals(0.35f, state.confettiIntensity, 0.001f)
    }
}
