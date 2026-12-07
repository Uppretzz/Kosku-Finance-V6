package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.ui.theme.AppLanguage

@Immutable
interface AppStrings {
    val language: AppLanguage
    // App & Nav
    val appName: String
    val navHome: String
    val navTransactions: String
    val navCalendar: String
    val navReports: String
    val navProfile: String
    // Splash & Onboarding
    val welcomeTagline: String
    val welcomeSubtitle: String
    val startButton: String
    val stepProgressLabel: (Int, Int) -> String
    val backButton: String
    val personalInfoTitle: String
    val personalInfoSubtitle: String
    val userNameLabel: String
    val userNamePlaceholder: String
    val userAgeLabel: String
    val userAgePlaceholder: String
    val initialBalanceTitle: String
    val initialBalanceSubtitle: String
    val cashBalanceInputLabel: String
    val cashCardSubtitle: String
    val bankBalanceInputLabel: String
    val bankCardSubtitle: String
    val onboardingSummaryTitle: String
    val onboardingTotalBalanceLabel: String
    val confirmButton: String
    val nameRequiredError: String
    val validAgeError: String
    val validBalanceError: String
    // Dashboard / Home
    val totalBalanceLabel: String
    val cashLabel: String
    val digitalLabel: String
    val incomeMonthLabel: String
    val expenseMonthLabel: String
    val seeAllDetails: String
    val quickActions: String
    val addIncome: String
    val addExpense: String
    val transfer: String
    val viewCalendar: String
    val recentTransactions: String
    val seeAll: String
    val emptyLedgerTitle: String
    val emptyLedgerSubtitle: String
    val recordTransaction: String
    val tryDemoMode: String
    val clearDemoData: String
    val demoModeSubtitle: String
    val offlineLedgerSubtitle: String
    val budgetsTitle: String
    val noBudgetsSet: String
    val activePlans: (Int) -> String
    val savingsGoalsTitle: String
    val createAGoal: String
    val savedSuffix: String
    val budgetAlertSummaryTitle: (Int) -> String
    // Wallets
    val balanceAndWallets: String
    val cashAndDigitalBreakdown: String
    val totalCombinedBalance: String
    val cashBalanceSection: String
    val digitalBalanceSection: String
    val addWallet: String
    val editWallet: String
    val walletNameLabel: String
    val accountTypeLabel: String
    val balanceLabel: String
    val noDigitalWallets: String
    val walletTypeCash: String
    val walletTypeDigital: String
    val defaultTag: String
    // Transactions
    val transactionsTitle: String
    val recordsCount: (Int) -> String
    val searchTransactions: String
    val searchPlaceholder: String
    val filterAll: String
    val filterIncome: String
    val filterExpense: String
    val filterTransfer: String
    val monthFilter: String
    val clearFilters: String
    val filteredIncome: String
    val filteredExpense: String
    val noTransactionsYet: String
    val noMatchingTransactions: String
    val sortNewest: String
    val sortOldest: String
    val sortHighest: String
    val sortLowest: String
    val newTransaction: String
    val editTransaction: String
    val transactionDetails: String
    val amountLabel: String
    val descriptionMandatoryLabel: String
    val transferNoteOptionalLabel: String
    val fromWalletLabel: String
    val toWalletLabel: String
    val walletLabel: String
    val categoryLabel: String
    val customButton: String
    val dateLabel: String
    val notesOptionalLabel: String
    val notesPlaceholder: String
    val saveTransaction: String
    val updateTransaction: String
    val deleteButton: String
    val editButton: String
    val cancelButton: String
    val saveButton: String
    val addButton: String
    val selectButton: String
    val clearButton: String
    val needTwoWalletsTransfer: String
    val amountError: String
    val descriptionRequiredError: String
    val differentWalletTransferError: String
    val newIncomeCategory: String
    val newExpenseCategory: String
    val categoryNameLabel: String
    val uncategorized: String
    val internalTransferLabel: String
    // Calendar
    val financialCalendarTitle: String
    val calendarSubtitle: String
    val weekdayHeaders: List<String>
    val dailyIncome: String
    val dailyExpense: String
    val netChange: String
    val noTransactionsOnDate: String
    val holdFiveSecHint: String
    val calendarActivityTitle: (String) -> String
    val incomePlusHeader: String
    val expenseMinusHeader: String
    val summaryHeader: String
    val totalIncomeLabel: String
    val totalExpenseLabel: String
    val differenceLabel: String
    val noActivityOnDate: String
    val closeButton: String
    // Budgets
    val budgetManagementTitle: String
    val monthlyAndCategoryLimits: String
    val allowNotificationsTitle: String
    val allowNotificationsSubtitle: String
    val allowButton: String
    val noBudgetsConfigured: String
    val noBudgetsDescription: String
    val createBudget: String
    val usedLabel: String
    val statusLabel: String
    val remainingLabel: String
    val newBudgetTitle: String
    val editBudgetTitle: String
    val budgetNameLabel: String
    val limitAmountLabel: String
    val scopeLabel: String
    val monthlyTotalScope: String
    val alert80Label: String
    val alert100Label: String
    val above100Status: (Int) -> String
    val reached100Status: String
    val warning80Status: (Int) -> String
    val usedPercentStatus: (Int) -> String
    // Savings / Wishlist
    val wishlistTitle: String
    val wishlistSubtitle: String
    val noGoalsYet: String
    val noGoalsDescription: String
    val createGoalButton: String
    val newGoalTitle: String
    val editGoalTitle: String
    val itemNameLabel: String
    val itemNamePlaceholder: String
    val targetPriceLabel: String
    val currentSavedLabel: String
    val targetDateOptional: String
    val notSet: String
    val itemPhotoLabel: String
    val chooseFromGallery: String
    val takeCameraPhoto: String
    val changePhoto: String
    val removePhoto: String
    val cameraPermissionDenied: String
    val addSavingsProgress: String
    val addToGoalTitle: (String) -> String
    val recordAsWalletTx: String
    val subtractWalletHint: String
    val progressOnlyHint: String
    // Reports
    val reportsTitle: String
    val transfersExcludedSubtitle: String
    val periodDaily: String
    val periodWeekly: String
    val periodMonthly: String
    val netCashFlow: String
    val vsLastMonth: String
    val cashFlowChart: String
    val noChartData: String
    val categoryBreakdownExpenses: String
    val noExpensesInPeriod: String
    val walletBreakdown: String
    val todayLabel: String
    // Profile
    val profileTitle: String
    val profileSubtitle: String
    val yearsOldSuffix: String
    val editProfile: String
    val editProfileTitle: String
    val financialOverview: String
    val activeWalletsCount: String
    val recordedTransactionsCount: String
    val activeWishlistCount: String
    val shortcutsHeader: String
    val openSettingsLabel: String
    // Settings & Customization
    val settingsTitle: String
    val settingsSubtitle: String
    val designAndExperienceSection: String
    val liquidGlassCustomization: String
    val appearanceAndTheme: String
    val languageSettingTitle: String
    val languageIndonesianName: String
    val languageEnglishName: String
    val animationsAndNavSection: String
    val pageTransitionSpeedLabel: String
    val indicatorTransitionSpeedLabel: String
    val bottomNavRadiusLabel: String
    val indicatorRadiusLabel: String
    val splashScreenSectionTitle: String
    val showSplashScreenTitle: String
    val showSplashScreenDesc: String
    val splashDurationLabel: String
    val splashTransitionDurationLabel: String
    val previewSplashButton: String
    val resetSplashButton: String
    val resetSplashConfirmTitle: String
    val resetSplashConfirmBody: String
    val splashSpeedVeryFast: String
    val splashSpeedFast: String
    val splashSpeedNormal: String
    val splashSpeedSlow: String
    val splashSpeedVerySlow: String
    val splashSpeedExtraSlow: String
    val celebrationSectionTitle: String
    val enableConfettiTitle: String
    val enableConfettiDesc: String
    val confettiIntensityLabel: String
    val slowLabel: String
    val fastLabel: String
    val secondsSuffix: String
    val wishlistCelebrationTitle: String
    val wishlistCelebrationBody: (String, String) -> String
    val milestoneCelebrationTitle: String
    val milestoneCelebrationBody: (String) -> String
    val achievedMilestoneLabel: String
    val currentTotalBalanceLabel: String
    val celebrationAckButton: String
    val financialModulesSection: String
    val customCategoriesTitle: String
    val backupSecuritySection: String
    val backupAndRestoreTitle: String
    val appLockPinTitle: String
    val loadDemoDataTitle: String
    val resetLedgerTitle: String
    val resetLedgerConfirmTitle: String
    val resetLedgerConfirmBody: String
    val resetButton: String
    val doneButton: String
    // Liquid Glass Customizer
    val buttonGlassTitle: String
    val buttonGlassSubtitle: String
    val surfaceGlassTitle: String
    val surfaceGlassSubtitle: String
    val indicatorGlassTitle: String
    val indicatorGlassSubtitle: String
    val indicatorPreviewTitle: String
    val indicatorPreviewHint: String
    val livePreviewTitle: String
    val surfaceGlassPreviewTitle: String
    val surfaceGlassPreviewDesc: String
    val primaryButtonGlassLabel: String
    val blurIntensityLabel: String
    val backgroundBlurLabel: String
    val transparencyLabel: String
    val refractionLabel: String
    val reflectionLabel: String
    val glassDepthLabel: String
    val borderBrightnessLabel: String
    val resetButtonGlass: String
    val resetSurfaceGlass: String
    val resetIndicatorGlass: String
    val resetAllGlass: String
    // Appearance
    val themeModeTitle: String
    val themePreservesGlassHint: String
    val themeFollowSystem: String
    val themeDarkMode: String
    val themeLightMode: String
    val motionAndAnimations: String
    val enableAnimations: String
    val animationsOnDesc: String
    val animationsReducedDesc: String
    // Backup & Restore
    val backupTitle: String
    val backupSubtitle: String
    val automaticBackup: String
    val autoBackupDesc: String
    val backupDirectoryLabel: String
    val lastBackupLabel: String
    val chooseBackupLocation: String
    val retainVersionsLabel: String
    val periodicScheduleLabel: String
    val manualBackupExport: String
    val manualBackupDesc: String
    val backupNow: String
    val exportFile: String
    val restoreFromBackup: String
    val restoreDesc: String
    val selectBackupFile: String
    val backupActivityLog: String
    val confirmRestoreTitle: String
    val restoreNowButton: String
    val retryButton: String
    val reselectFolderButton: String
    val pinInvalidError: String
    val unlockButton: String

    fun localizeCategoryName(rawName: String): String {
        if (language == AppLanguage.ENGLISH) {
            return when (rawName) {
                "Uang bulanan" -> "Monthly Allowance"
                "Gaji" -> "Salary"
                "Hadiah" -> "Gift"
                "Bisnis" -> "Business"
                else -> rawName
            }
        }
        return when (rawName) {
            "Other income" -> "Pemasukan lainnya"
            "Food and drinks" -> "Makanan & Minuman"
            "Transportation" -> "Transportasi"
            "Boarding-house needs" -> "Kebutuhan Kos"
            "Education" -> "Pendidikan"
            "Shopping" -> "Belanja"
            "Entertainment" -> "Hiburan"
            "Health" -> "Kesehatan"
            "Bills" -> "Tagihan"
            "Savings" -> "Tabungan"
            "Other expenses" -> "Pengeluaran lainnya"
            else -> rawName
        }
    }
}

object IndonesianStrings : AppStrings {
    override val language = AppLanguage.INDONESIAN
    override val appName = "KosKu Finance"
    override val navHome = "Home"
    override val navTransactions = "Transaksi"
    override val navCalendar = "Kalender"
    override val navReports = "Laporan"
    override val navProfile = "Profil"
    override val welcomeTagline = "Rajinlah Menabung"
    override val welcomeSubtitle = "Catat pemasukan, pengeluaran, dan capai target tabungan kosmu dengan tenang."
    override val startButton = "START"
    override val stepProgressLabel: (Int, Int) -> String = { step, total -> "Langkah $step dari $total" }
    override val backButton = "Kembali"
    override val personalInfoTitle = "Data Diri"
    override val personalInfoSubtitle = "Lengkapi profil singkat Anda untuk memulai pencatatan keuangan."
    override val userNameLabel = "Nama pengguna"
    override val userNamePlaceholder = "Contoh: Rizky"
    override val userAgeLabel = "Usia pengguna"
    override val userAgePlaceholder = "Contoh: 20"
    override val initialBalanceTitle = "Saldo Awal"
    override val initialBalanceSubtitle = "Masukkan saldo tunai dan rekening yang Anda miliki saat ini."
    override val cashBalanceInputLabel = "Saldo Cash"
    override val cashCardSubtitle = "Uang tunai yang dipegang saat ini"
    override val bankBalanceInputLabel = "Saldo Rekening"
    override val bankCardSubtitle = "Saldo rekening bank atau dompet digital"
    override val onboardingSummaryTitle = "Ringkasan Profil & Saldo Awal"
    override val onboardingTotalBalanceLabel = "Total Saldo Awal"
    override val confirmButton = "KONFIRMASI"
    override val nameRequiredError = "Nama pengguna wajib diisi"
    override val validAgeError = "Masukkan usia dalam angka yang valid (1–120)"
    override val validBalanceError = "Masukkan nominal saldo yang valid"
    override val totalBalanceLabel = "TOTAL SALDO"
    override val cashLabel = "Cash"
    override val digitalLabel = "Rekening/Digital"
    override val incomeMonthLabel = "Pemasukan (Bulan)"
    override val expenseMonthLabel = "Pengeluaran (Bulan)"
    override val seeAllDetails = "Lihat Selengkapnya"
    override val quickActions = "Aksi Cepat"
    override val addIncome = "Pemasukan"
    override val addExpense = "Pengeluaran"
    override val transfer = "Transfer"
    override val viewCalendar = "Kalender"
    override val recentTransactions = "Transaksi Terbaru"
    override val seeAll = "Lihat Semua"
    override val emptyLedgerTitle = "Catatan Keuangan Masih Kosong"
    override val emptyLedgerSubtitle = "Tekan Pemasukan atau Pengeluaran untuk mencatat transaksi pertama Anda."
    override val recordTransaction = "Catat Transaksi"
    override val tryDemoMode = "Mode Demo"
    override val clearDemoData = "Hapus Data Demo & Mulai Baru"
    override val demoModeSubtitle = "Mode Demo Aktif • Penyimpanan Lokal"
    override val offlineLedgerSubtitle = "Catatan Keuangan Offline"
    override val budgetsTitle = "Anggaran"
    override val noBudgetsSet = "Belum ada anggaran"
    override val activePlans: (Int) -> String = { count -> "$count anggaran aktif" }
    override val savingsGoalsTitle = "Wishlist & Tabungan"
    override val createAGoal = "Buat target barang"
    override val savedSuffix = "terkumpul"
    override val budgetAlertSummaryTitle: (Int) -> String = { count -> "$count Peringatan Batas Anggaran" }
    override val balanceAndWallets = "Saldo & Dompet"
    override val cashAndDigitalBreakdown = "Rincian Cash & Rekening Digital"
    override val totalCombinedBalance = "TOTAL GABUNGAN SALDO"
    override val cashBalanceSection = "Saldo Cash"
    override val digitalBalanceSection = "Saldo Digital / Rekening"
    override val addWallet = "Tambah Dompet"
    override val editWallet = "Edit Dompet"
    override val walletNameLabel = "Nama Dompet"
    override val accountTypeLabel = "Jenis Akun"
    override val balanceLabel = "Saldo (IDR)"
    override val noDigitalWallets = "Belum ada dompet digital. Tambahkan Bank, DANA, GoPay, OVO, atau lainnya."
    override val walletTypeCash = "Cash"
    override val walletTypeDigital = "Digital"
    override val defaultTag = "Utama"
    override val transactionsTitle = "Transaksi"
    override val recordsCount: (Int) -> String = { count -> "$count catatan" }
    override val searchTransactions = "Cari transaksi"
    override val searchPlaceholder = "Cari keterangan, catatan, atau nominal..."
    override val filterAll = "Semua"
    override val filterIncome = "Pemasukan"
    override val filterExpense = "Pengeluaran"
    override val filterTransfer = "Transfer"
    override val monthFilter = "Filter Bulan"
    override val clearFilters = "Hapus Filter"
    override val filteredIncome = "Total Pemasukan"
    override val filteredExpense = "Total Pengeluaran"
    override val noTransactionsYet = "Belum ada transaksi tercatat."
    override val noMatchingTransactions = "Tidak ada transaksi yang cocok dengan filter."
    override val sortNewest = "Terbaru"
    override val sortOldest = "Terlama"
    override val sortHighest = "Nominal Tertinggi"
    override val sortLowest = "Nominal Terendah"
    override val newTransaction = "Transaksi Baru"
    override val editTransaction = "Edit Transaksi"
    override val transactionDetails = "Detail Transaksi"
    override val amountLabel = "Nominal (IDR)"
    override val descriptionMandatoryLabel = "Keterangan / Deskripsi *"
    override val transferNoteOptionalLabel = "Catatan Transfer (Opsional)"
    override val fromWalletLabel = "Dari Dompet"
    override val toWalletLabel = "Ke Dompet"
    override val walletLabel = "Dompet"
    override val categoryLabel = "Kategori"
    override val customButton = "Kustom"
    override val dateLabel = "Tanggal"
    override val notesOptionalLabel = "Catatan (Opsional)"
    override val notesPlaceholder = "Detail tambahan..."
    override val saveTransaction = "Simpan Transaksi"
    override val updateTransaction = "Perbarui Transaksi"
    override val deleteButton = "Hapus"
    override val editButton = "Edit"
    override val cancelButton = "Batal"
    override val saveButton = "Simpan"
    override val addButton = "Tambah"
    override val selectButton = "Pilih"
    override val clearButton = "Hapus"
    override val needTwoWalletsTransfer = "Tambahkan minimal satu dompet lagi untuk melakukan transfer."
    override val amountError = "Masukkan nominal lebih dari Rp0"
    override val descriptionRequiredError = "Keterangan wajib diisi"
    override val differentWalletTransferError = "Pilih dua dompet yang berbeda untuk transfer"
    override val newIncomeCategory = "Kategori Pemasukan Baru"
    override val newExpenseCategory = "Kategori Pengeluaran Baru"
    override val categoryNameLabel = "Nama Kategori"
    override val uncategorized = "Tanpa Kategori"
    override val internalTransferLabel = "Transfer Internal"
    override val financialCalendarTitle = "Kalender Keuangan"
    override val calendarSubtitle = "Tahan tanggal 5 detik untuk ringkasan detail"
    override val weekdayHeaders = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    override val dailyIncome = "Pemasukan"
    override val dailyExpense = "Pengeluaran"
    override val netChange = "Selisih"
    override val noTransactionsOnDate = "Tidak ada transaksi pada tanggal ini."
    override val holdFiveSecHint = "Tekan & tahan tanggal 5 detik untuk melihat daftar pemasukan/pengeluaran."
    override val calendarActivityTitle: (String) -> String = { date -> "Aktivitas Keuangan Tanggal $date" }
    override val incomePlusHeader = "Pemasukan (+)"
    override val expenseMinusHeader = "Pengeluaran (-)"
    override val summaryHeader = "Ringkasan"
    override val totalIncomeLabel = "Total Pemasukan"
    override val totalExpenseLabel = "Total Pengeluaran"
    override val differenceLabel = "Selisih"
    override val noActivityOnDate = "Belum ada aktivitas keuangan pada tanggal ini."
    override val closeButton = "Tutup"
    override val budgetManagementTitle = "Kelola Anggaran"
    override val monthlyAndCategoryLimits = "Batas Bulanan & Kategori"
    override val allowNotificationsTitle = "Aktifkan Notifikasi Anggaran"
    override val allowNotificationsSubtitle = "Terima pengingat saat pengeluaran mencapai 80% dan 100%."
    override val allowButton = "Izinkan"
    override val noBudgetsConfigured = "Belum Ada Anggaran"
    override val noBudgetsDescription = "Atur batas anggaran bulanan atau per kategori (mis. Makanan, Laundry). Anggaran tidak mengubah saldo dompet."
    override val createBudget = "Buat Anggaran"
    override val usedLabel = "Terpakai"
    override val statusLabel = "Status"
    override val remainingLabel = "Sisa"
    override val newBudgetTitle = "Anggaran Baru"
    override val editBudgetTitle = "Edit Anggaran"
    override val budgetNameLabel = "Nama Anggaran"
    override val limitAmountLabel = "Batas Nominal (IDR)"
    override val scopeLabel = "Cakupan"
    override val monthlyTotalScope = "Total Bulanan"
    override val alert80Label = "Peringatan saat mencapai 80%"
    override val alert100Label = "Peringatan saat mencapai 100%+"
    override val above100Status: (Int) -> String = { pct -> "Melebihi 100% ($pct%)" }
    override val reached100Status = "Mencapai 100%"
    override val warning80Status: (Int) -> String = { pct -> "Peringatan $pct%" }
    override val usedPercentStatus: (Int) -> String = { pct -> "$pct% Terpakai" }
    override val wishlistTitle = "Wishlist & Target Barang"
    override val wishlistSubtitle = "Terpisah dari saldo dompet utama"
    override val noGoalsYet = "Belum Ada Target Barang"
    override val noGoalsDescription = "Simpan target seperti HP, Laptop, Sepeda, atau Dana Darurat lengkap dengan foto."
    override val createGoalButton = "Buat Target Barang"
    override val newGoalTitle = "Target Barang Baru"
    override val editGoalTitle = "Edit Target Barang"
    override val itemNameLabel = "Nama Barang / Target"
    override val itemNamePlaceholder = "Contoh: Laptop, HP, Sepeda"
    override val targetPriceLabel = "Harga Target (IDR)"
    override val currentSavedLabel = "Dana Terkumpul Saat Ini (IDR)"
    override val targetDateOptional = "Tanggal Target (Opsional)"
    override val notSet = "Belum diatur"
    override val itemPhotoLabel = "Foto Barang"
    override val chooseFromGallery = "Galeri"
    override val takeCameraPhoto = "Kamera"
    override val changePhoto = "Ganti Foto"
    override val removePhoto = "Hapus Foto"
    override val cameraPermissionDenied = "Izin kamera ditolak. Anda tetap dapat memilih foto dari galeri."
    override val addSavingsProgress = "Tambah Tabungan Target"
    override val addToGoalTitle: (String) -> String = { name -> "Tabung ke $name" }
    override val recordAsWalletTx = "Catat sebagai transaksi dompet"
    override val subtractWalletHint = "Mengurangi saldo dompet terpilih"
    override val progressOnlyHint = "Hanya menambah progres target"
    override val reportsTitle = "Laporan Keuangan"
    override val transfersExcludedSubtitle = "Transfer internal tidak dihitung sebagai pemasukan/pengeluaran"
    override val periodDaily = "Harian"
    override val periodWeekly = "Mingguan"
    override val periodMonthly = "Bulanan"
    override val netCashFlow = "Arus Kas Bersih"
    override val vsLastMonth = "vs Bulan Lalu"
    override val cashFlowChart = "Grafik Arus Kas"
    override val noChartData = "Belum ada data pemasukan atau pengeluaran pada periode ini."
    override val categoryBreakdownExpenses = "Rincian Pengeluaran per Kategori"
    override val noExpensesInPeriod = "Belum ada pengeluaran pada periode ini."
    override val walletBreakdown = "Rincian Dompet"
    override val todayLabel = "Hari Ini"
    override val profileTitle = "Profil"
    override val profileSubtitle = "Informasi akun kos & pintasan"
    override val yearsOldSuffix = "tahun"
    override val editProfile = "Edit Profil"
    override val editProfileTitle = "Edit Data Diri"
    override val financialOverview = "Ringkasan Profil Keuangan"
    override val activeWalletsCount = "Dompet Aktif"
    override val recordedTransactionsCount = "Total Transaksi"
    override val activeWishlistCount = "Target Barang"
    override val shortcutsHeader = "Menu Keuangan"
    override val openSettingsLabel = "Pengaturan"
    override val settingsTitle = "Pengaturan"
    override val settingsSubtitle = "Liquid Glass, bahasa, animasi, tema & cadangan"
    override val designAndExperienceSection = "Tampilan & Pengalaman"
    override val liquidGlassCustomization = "Kustomisasi Liquid Glass"
    override val appearanceAndTheme = "Tema & Tampilan"
    override val languageSettingTitle = "Bahasa"
    override val languageIndonesianName = "🇮🇩 Bahasa Indonesia"
    override val languageEnglishName = "🇬🇧 English"
    override val animationsAndNavSection = "Animasi & Navigasi"
    override val pageTransitionSpeedLabel = "Kecepatan Perpindahan Halaman"
    override val indicatorTransitionSpeedLabel = "Kecepatan Animasi Indikator"
    override val bottomNavRadiusLabel = "Radius Sudut Bottom Bar"
    override val indicatorRadiusLabel = "Radius Sudut Indikator"
    override val splashScreenSectionTitle = "Layar Pembuka"
    override val showSplashScreenTitle = "Tampilkan Splash Screen"
    override val showSplashScreenDesc = "Menampilkan animasi logo ketika aplikasi dibuka."
    override val splashDurationLabel = "Durasi Animasi Logo"
    override val splashTransitionDurationLabel = "Durasi Transisi Splash Screen"
    override val previewSplashButton = "Pratinjau Splash Screen"
    override val resetSplashButton = "Kembalikan ke Default"
    override val resetSplashConfirmTitle = "Kembalikan Pengaturan Splash Screen?"
    override val resetSplashConfirmBody = "Tampilkan Splash Screen: Aktif, Durasi Animasi Logo: 4 detik, dan Durasi Transisi Splash Screen: 1.200 ms."
    override val splashSpeedVeryFast = "Sangat Cepat"
    override val splashSpeedFast = "Cepat"
    override val splashSpeedNormal = "Normal"
    override val splashSpeedSlow = "Lambat"
    override val splashSpeedVerySlow = "Sangat Lambat"
    override val splashSpeedExtraSlow = "Ekstra Lambat"
    override val celebrationSectionTitle = "Perayaan & Confetti"
    override val enableConfettiTitle = "Aktifkan Efek Confetti"
    override val enableConfettiDesc = "Tampilkan animasi confetti saat target wishlist atau milestone saldo tercapai"
    override val confettiIntensityLabel = "Intensitas Animasi Confetti"
    override val slowLabel = "Lambat"
    override val fastLabel = "Cepat"
    override val secondsSuffix = "detik"
    override val wishlistCelebrationTitle = "SELAMAT! TARGET TERCAPAI!"
    override val wishlistCelebrationBody: (String, String) -> String = { goalName, amount ->
        "Target tabungan \"$goalName\" sebesar $amount berhasil terpenuhi."
    }
    override val milestoneCelebrationTitle = "MILESTONE SALDO TERCAPAI!"
    override val milestoneCelebrationBody: (String) -> String = { milestone ->
        "Luar biasa! Total tabunganmu berhasil menembus $milestone."
    }
    override val achievedMilestoneLabel = "Milestone Tercapai"
    override val currentTotalBalanceLabel = "Total Saldo Saat Ini"
    override val celebrationAckButton = "Lanjutkan"
    override val financialModulesSection = "Modul Keuangan"
    override val customCategoriesTitle = "Kategori Kustom"
    override val backupSecuritySection = "Cadangan, Keamanan & Data"
    override val backupAndRestoreTitle = "Cadangkan & Pulihkan"
    override val appLockPinTitle = "Kunci PIN Aplikasi"
    override val loadDemoDataTitle = "Muat Data Contoh (Demo)"
    override val resetLedgerTitle = "Reset Catatan Keuangan"
    override val resetLedgerConfirmTitle = "Reset Semua Catatan?"
    override val resetLedgerConfirmBody = "Seluruh transaksi, dompet, anggaran, dan wishlist akan dihapus dan direset ke kondisi awal."
    override val resetButton = "Reset"
    override val doneButton = "Selesai"
    override val buttonGlassTitle = "Button Liquid Glass"
    override val buttonGlassSubtitle = "Untuk seluruh tombol, FAB, dan kontrol interaktif"
    override val surfaceGlassTitle = "Surface Liquid Glass"
    override val surfaceGlassSubtitle = "Untuk kartu, navigation bar, kalender, dan dialog"
    override val indicatorGlassTitle = "Page Indicator Liquid Glass"
    override val indicatorGlassSubtitle = "Untuk indikator tab aktif di bottom navigation bar (independen)"
    override val indicatorPreviewTitle = "Pratinjau Live Page Indicator"
    override val indicatorPreviewHint = "Ketuk tab atau tekan-lama lalu geser untuk melihat efek kaca cair secara langsung."
    override val livePreviewTitle = "Pratinjau Langsung"
    override val surfaceGlassPreviewTitle = "Pratinjau Surface Glass"
    override val surfaceGlassPreviewDesc = "Transparansi, blur, refraksi & pantulan cahaya"
    override val primaryButtonGlassLabel = "Tombol Liquid Glass"
    override val blurIntensityLabel = "Background Blur"
    override val backgroundBlurLabel = "Background Blur"
    override val transparencyLabel = "Transparansi"
    override val refractionLabel = "Refraksi / Distorsi"
    override val reflectionLabel = "Pantulan / Highlight"
    override val glassDepthLabel = "Kedalaman Kaca"
    override val borderBrightnessLabel = "Kecerahan Tepi"
    override val resetButtonGlass = "Reset Button Glass"
    override val resetSurfaceGlass = "Reset Surface Glass"
    override val resetIndicatorGlass = "Reset Page Indicator Glass"
    override val resetAllGlass = "Reset Semua Pengaturan Glass"
    override val themeModeTitle = "Mode Tema"
    override val themePreservesGlassHint = "Pengaturan Liquid Glass tetap terjaga saat tema diganti."
    override val themeFollowSystem = "Ikuti Sistem (Default)"
    override val themeDarkMode = "Mode Gelap"
    override val themeLightMode = "Mode Terang"
    override val motionAndAnimations = "Gerakan & Animasi"
    override val enableAnimations = "Aktifkan Animasi"
    override val animationsOnDesc = "Animasi elastis & transisi halus aktif"
    override val animationsReducedDesc = "Mode animasi minim aktif"
    override val backupTitle = "Cadangkan & Pulihkan"
    override val backupSubtitle = "Penyimpanan Lokal Storage Access Framework"
    override val automaticBackup = "Cadangan Otomatis"
    override val autoBackupDesc = "Otomatis setelah perubahan & terjadwal via WorkManager"
    override val backupDirectoryLabel = "Folder Cadangan"
    override val lastBackupLabel = "Cadangan Terakhir"
    override val chooseBackupLocation = "Pilih Lokasi Cadangan"
    override val retainVersionsLabel = "Jumlah Versi Disimpan"
    override val periodicScheduleLabel = "Jadwal Berkala"
    override val manualBackupExport = "Cadangan Manual & Ekspor"
    override val manualBackupDesc = "File cadangan eksternal tetap aman meski aplikasi dihapus."
    override val backupNow = "Cadangkan Sekarang"
    override val exportFile = "Ekspor File"
    override val restoreFromBackup = "Pulihkan dari Cadangan"
    override val restoreDesc = "Validasi format, versi & checksum SHA-256 sebelum memulihkan data."
    override val selectBackupFile = "Pilih File Cadangan"
    override val backupActivityLog = "Riwayat Cadangan"
    override val confirmRestoreTitle = "Konfirmasi Pemulihan"
    override val restoreNowButton = "Pulihkan Sekarang"
    override val retryButton = "Coba Lagi"
    override val reselectFolderButton = "Pilih Ulang Folder"
    override val pinInvalidError = "PIN tidak valid"
    override val unlockButton = "Buka Kunci"
}

object EnglishStrings : AppStrings {
    override val language = AppLanguage.ENGLISH
    override val appName = "KosKu Finance"
    override val navHome = "Home"
    override val navTransactions = "Activity"
    override val navCalendar = "Calendar"
    override val navReports = "Reports"
    override val navProfile = "Profile"
    override val welcomeTagline = "Rajinlah Menabung"
    override val welcomeSubtitle = "Track income, expenses, and reach your personal savings targets calmly."
    override val startButton = "START"
    override val stepProgressLabel: (Int, Int) -> String = { step, total -> "Step $step of $total" }
    override val backButton = "Back"
    override val personalInfoTitle = "Personal Info"
    override val personalInfoSubtitle = "Enter your name and age to personalize your local finance space."
    override val userNameLabel = "Full Name"
    override val userNamePlaceholder = "e.g. Rizky"
    override val userAgeLabel = "Age"
    override val userAgePlaceholder = "e.g. 20"
    override val initialBalanceTitle = "Initial Balances"
    override val initialBalanceSubtitle = "Set your starting physical cash and bank/digital account balances."
    override val cashBalanceInputLabel = "Cash Balance"
    override val cashCardSubtitle = "Physical cash currently on hand"
    override val bankBalanceInputLabel = "Account / Digital Balance"
    override val bankCardSubtitle = "Bank account or e-wallet balance"
    override val onboardingSummaryTitle = "Profile & Initial Balance Summary"
    override val onboardingTotalBalanceLabel = "Total Starting Balance"
    override val confirmButton = "CONFIRM"
    override val nameRequiredError = "Please enter your name"
    override val validAgeError = "Please enter a valid age (1–120)"
    override val validBalanceError = "Please enter a valid balance amount"
    override val totalBalanceLabel = "TOTAL BALANCE"
    override val cashLabel = "Cash"
    override val digitalLabel = "Digital/Bank"
    override val incomeMonthLabel = "Income (Month)"
    override val expenseMonthLabel = "Expense (Month)"
    override val seeAllDetails = "See All Details"
    override val quickActions = "Quick Actions"
    override val addIncome = "Add Income"
    override val addExpense = "Add Expense"
    override val transfer = "Transfer"
    override val viewCalendar = "Calendar"
    override val recentTransactions = "Recent Transactions"
    override val seeAll = "See All"
    override val emptyLedgerTitle = "Your Ledger is Clean"
    override val emptyLedgerSubtitle = "Tap Add Income or Add Expense above to record your first real transaction."
    override val recordTransaction = "Record Transaction"
    override val tryDemoMode = "Try Demo Mode"
    override val clearDemoData = "Clear Demo Data & Start Fresh"
    override val demoModeSubtitle = "Demo Mode Active • Local Storage"
    override val offlineLedgerSubtitle = "Personal Offline Ledger"
    override val budgetsTitle = "Budgets"
    override val noBudgetsSet = "No budgets set"
    override val activePlans: (Int) -> String = { count -> "$count active plan(s)" }
    override val savingsGoalsTitle = "Wishlist & Savings"
    override val createAGoal = "Create an item goal"
    override val savedSuffix = "saved"
    override val budgetAlertSummaryTitle: (Int) -> String = { count -> "$count Budget Threshold Alert(s)" }
    override val balanceAndWallets = "Balance & Wallets"
    override val cashAndDigitalBreakdown = "Cash + Digital Breakdown"
    override val totalCombinedBalance = "TOTAL COMBINED BALANCE"
    override val cashBalanceSection = "Cash Balance"
    override val digitalBalanceSection = "Digital / Bank Balance"
    override val addWallet = "Add Wallet"
    override val editWallet = "Edit Wallet"
    override val walletNameLabel = "Wallet Name"
    override val accountTypeLabel = "Account Type"
    override val balanceLabel = "Balance (IDR)"
    override val noDigitalWallets = "No digital wallets yet. Add Bank, DANA, GoPay, OVO, or other e-wallets."
    override val walletTypeCash = "Cash"
    override val walletTypeDigital = "Digital"
    override val defaultTag = "Default"
    override val transactionsTitle = "Transactions"
    override val recordsCount: (Int) -> String = { count -> "$count record(s)" }
    override val searchTransactions = "Search transactions"
    override val searchPlaceholder = "Search description, notes, or amount..."
    override val filterAll = "All"
    override val filterIncome = "Income"
    override val filterExpense = "Expense"
    override val filterTransfer = "Transfer"
    override val monthFilter = "Month Filter"
    override val clearFilters = "Clear Filters"
    override val filteredIncome = "Filtered Income"
    override val filteredExpense = "Filtered Expense"
    override val noTransactionsYet = "No transactions recorded yet."
    override val noMatchingTransactions = "No transactions match your current filters."
    override val sortNewest = "Newest First"
    override val sortOldest = "Oldest First"
    override val sortHighest = "Highest Amount"
    override val sortLowest = "Lowest Amount"
    override val newTransaction = "New Transaction"
    override val editTransaction = "Edit Transaction"
    override val transactionDetails = "Transaction Details"
    override val amountLabel = "Amount (IDR)"
    override val descriptionMandatoryLabel = "Description / Keterangan *"
    override val transferNoteOptionalLabel = "Transfer Note (Optional)"
    override val fromWalletLabel = "From Wallet"
    override val toWalletLabel = "To Wallet"
    override val walletLabel = "Wallet"
    override val categoryLabel = "Category"
    override val customButton = "Custom"
    override val dateLabel = "Date"
    override val notesOptionalLabel = "Notes (Optional)"
    override val notesPlaceholder = "Extra details..."
    override val saveTransaction = "Save Transaction"
    override val updateTransaction = "Update Transaction"
    override val deleteButton = "Delete"
    override val editButton = "Edit"
    override val cancelButton = "Cancel"
    override val saveButton = "Save"
    override val addButton = "Add"
    override val selectButton = "Select"
    override val clearButton = "Clear"
    override val needTwoWalletsTransfer = "Add at least one more wallet to perform transfers."
    override val amountError = "Please enter an amount greater than Rp0"
    override val descriptionRequiredError = "Description is mandatory"
    override val differentWalletTransferError = "Please choose two different wallets for transfer"
    override val newIncomeCategory = "New Income Category"
    override val newExpenseCategory = "New Expense Category"
    override val categoryNameLabel = "Category Name"
    override val uncategorized = "Uncategorized"
    override val internalTransferLabel = "Internal Transfer"
    override val financialCalendarTitle = "Financial Calendar"
    override val calendarSubtitle = "Hold any date for 5 seconds for detailed popup"
    override val weekdayHeaders = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    override val dailyIncome = "Daily Income"
    override val dailyExpense = "Daily Expense"
    override val netChange = "Net Change"
    override val noTransactionsOnDate = "No transactions recorded on this date."
    override val holdFiveSecHint = "Press & hold any date for 5 seconds to inspect income/expense activity."
    override val calendarActivityTitle: (String) -> String = { date -> "Financial Activity on $date" }
    override val incomePlusHeader = "Income (+)"
    override val expenseMinusHeader = "Expense (-)"
    override val summaryHeader = "Summary"
    override val totalIncomeLabel = "Total Income"
    override val totalExpenseLabel = "Total Expense"
    override val differenceLabel = "Net Difference"
    override val noActivityOnDate = "No financial activity recorded on this date."
    override val closeButton = "Close"
    override val budgetManagementTitle = "Budget Management"
    override val monthlyAndCategoryLimits = "Monthly & Category Limits"
    override val allowNotificationsTitle = "Enable Budget Threshold Alerts"
    override val allowNotificationsSubtitle = "Receive notifications at 80% and 100% spending."
    override val allowButton = "Allow"
    override val noBudgetsConfigured = "No Budgets Configured"
    override val noBudgetsDescription = "Set a monthly overall budget or category spending limits. Budgets never alter wallet balances."
    override val createBudget = "Create Budget"
    override val usedLabel = "Used"
    override val statusLabel = "Status"
    override val remainingLabel = "Remaining"
    override val newBudgetTitle = "New Budget"
    override val editBudgetTitle = "Edit Budget"
    override val budgetNameLabel = "Budget Name"
    override val limitAmountLabel = "Limit Amount (IDR)"
    override val scopeLabel = "Scope"
    override val monthlyTotalScope = "Monthly Total"
    override val alert80Label = "Alert at 80% threshold"
    override val alert100Label = "Alert at 100%+ threshold"
    override val above100Status: (Int) -> String = { pct -> "Above 100% ($pct%)" }
    override val reached100Status = "100% Reached"
    override val warning80Status: (Int) -> String = { pct -> "80%+ Warning ($pct%)" }
    override val usedPercentStatus: (Int) -> String = { pct -> "$pct% Used" }
    override val wishlistTitle = "Wishlist & Savings Goals"
    override val wishlistSubtitle = "Tracked separately from wallet balances"
    override val noGoalsYet = "No Wishlist Targets Yet"
    override val noGoalsDescription = "Save for items like a Phone, Laptop, Bike, or Emergency Fund with item photos."
    override val createGoalButton = "Create Wishlist Target"
    override val newGoalTitle = "New Wishlist Target"
    override val editGoalTitle = "Edit Wishlist Target"
    override val itemNameLabel = "Item / Goal Name"
    override val itemNamePlaceholder = "e.g. Phone, Laptop, Bicycle"
    override val targetPriceLabel = "Target Price (IDR)"
    override val currentSavedLabel = "Current Saved Amount (IDR)"
    override val targetDateOptional = "Target Date (Optional)"
    override val notSet = "Not set"
    override val itemPhotoLabel = "Item Photo"
    override val chooseFromGallery = "Gallery"
    override val takeCameraPhoto = "Camera"
    override val changePhoto = "Change Photo"
    override val removePhoto = "Remove Photo"
    override val cameraPermissionDenied = "Camera permission denied. You can still choose a photo from your gallery."
    override val addSavingsProgress = "Add Savings Progress"
    override val addToGoalTitle: (String) -> String = { name -> "Add to $name" }
    override val recordAsWalletTx = "Record as wallet transaction"
    override val subtractWalletHint = "Subtracts from selected wallet"
    override val progressOnlyHint = "Goal progress only (wallets unchanged)"
    override val reportsTitle = "Financial Reports"
    override val transfersExcludedSubtitle = "Transfers excluded from income & expense"
    override val periodDaily = "Daily"
    override val periodWeekly = "Weekly"
    override val periodMonthly = "Monthly"
    override val netCashFlow = "Net Cash Flow"
    override val vsLastMonth = "vs Last Month"
    override val cashFlowChart = "Cash Flow Chart"
    override val noChartData = "No income or expense records in this period to chart."
    override val categoryBreakdownExpenses = "Category Breakdown (Expenses)"
    override val noExpensesInPeriod = "No expenses recorded in this period."
    override val walletBreakdown = "Wallet Breakdown"
    override val todayLabel = "Today"
    override val profileTitle = "Profile"
    override val profileSubtitle = "Personal info & finance shortcuts"
    override val yearsOldSuffix = "years old"
    override val editProfile = "Edit Profile"
    override val editProfileTitle = "Edit Personal Info"
    override val financialOverview = "Financial Overview"
    override val activeWalletsCount = "Active Wallets"
    override val recordedTransactionsCount = "Transactions"
    override val activeWishlistCount = "Wishlist Targets"
    override val shortcutsHeader = "Finance Modules"
    override val openSettingsLabel = "Settings"
    override val settingsTitle = "Settings"
    override val settingsSubtitle = "Liquid Glass, language, motion, theme & backups"
    override val designAndExperienceSection = "Design & Experience"
    override val liquidGlassCustomization = "Liquid Glass Customization"
    override val appearanceAndTheme = "Appearance & Theme"
    override val languageSettingTitle = "Language"
    override val languageIndonesianName = "🇮🇩 Bahasa Indonesia"
    override val languageEnglishName = "🇬🇧 English"
    override val animationsAndNavSection = "Animations & Navigation"
    override val pageTransitionSpeedLabel = "Page Transition Speed"
    override val indicatorTransitionSpeedLabel = "Indicator Transition Speed"
    override val bottomNavRadiusLabel = "Bottom Navigation Radius"
    override val indicatorRadiusLabel = "Indicator Radius"
    override val splashScreenSectionTitle = "Splash Screen"
    override val showSplashScreenTitle = "Show Splash Screen"
    override val showSplashScreenDesc = "Display the logo animation when the app opens."
    override val splashDurationLabel = "Logo Animation Duration"
    override val splashTransitionDurationLabel = "Splash Transition Duration"
    override val previewSplashButton = "Preview Splash Screen"
    override val resetSplashButton = "Reset to Default"
    override val resetSplashConfirmTitle = "Reset Splash Screen Settings?"
    override val resetSplashConfirmBody = "Restore Show Splash Screen: ON, Logo Animation Duration: 4 sec, and Splash Transition Duration: 1,200 ms."
    override val splashSpeedVeryFast = "Very Fast"
    override val splashSpeedFast = "Fast"
    override val splashSpeedNormal = "Normal"
    override val splashSpeedSlow = "Slow"
    override val splashSpeedVerySlow = "Very Slow"
    override val splashSpeedExtraSlow = "Extra Slow"
    override val celebrationSectionTitle = "Celebrations & Confetti"
    override val enableConfettiTitle = "Enable Confetti Effects"
    override val enableConfettiDesc = "Celebrate completed wishlist goals and balance milestones with confetti"
    override val confettiIntensityLabel = "Confetti Animation Intensity"
    override val slowLabel = "Slow"
    override val fastLabel = "Fast"
    override val secondsSuffix = "sec"
    override val wishlistCelebrationTitle = "CONGRATS! TARGET REACHED!"
    override val wishlistCelebrationBody: (String, String) -> String = { goalName, amount ->
        "Your savings goal \"$goalName\" of $amount is now complete."
    }
    override val milestoneCelebrationTitle = "BALANCE MILESTONE REACHED!"
    override val milestoneCelebrationBody: (String) -> String = { milestone ->
        "Awesome progress! Your total balance has crossed $milestone."
    }
    override val achievedMilestoneLabel = "Milestone Reached"
    override val currentTotalBalanceLabel = "Current Total Balance"
    override val celebrationAckButton = "Continue"
    override val financialModulesSection = "Financial Modules"
    override val customCategoriesTitle = "Custom Categories"
    override val backupSecuritySection = "Backup, Security & Data"
    override val backupAndRestoreTitle = "Backup & Restore"
    override val appLockPinTitle = "App Lock PIN"
    override val loadDemoDataTitle = "Load Sample Demo Data"
    override val resetLedgerTitle = "Reset Financial Ledger"
    override val resetLedgerConfirmTitle = "Reset Financial Ledger?"
    override val resetLedgerConfirmBody = "This removes all wallets, transactions, budgets, and wishlist targets and resets to clean Rp0."
    override val resetButton = "Reset"
    override val doneButton = "Done"
    override val buttonGlassTitle = "Button Liquid Glass"
    override val buttonGlassSubtitle = "Applied to buttons, FABs, and interactive controls"
    override val surfaceGlassTitle = "Surface Liquid Glass"
    override val surfaceGlassSubtitle = "Applied to cards, navigation bar, calendar & dialogs"
    override val indicatorGlassTitle = "Page Indicator Liquid Glass"
    override val indicatorGlassSubtitle = "Independent glass layer for the active navigation indicator"
    override val indicatorPreviewTitle = "Live Page Indicator Preview"
    override val indicatorPreviewHint = "Tap tabs or long-press and drag to see real-time liquid glass indicator updates."
    override val livePreviewTitle = "Live Preview"
    override val surfaceGlassPreviewTitle = "Surface Glass Preview"
    override val surfaceGlassPreviewDesc = "Transparency, blur, refraction & specular sheen"
    override val primaryButtonGlassLabel = "Liquid Glass Button"
    override val blurIntensityLabel = "Background Blur"
    override val backgroundBlurLabel = "Background Blur"
    override val transparencyLabel = "Transparency"
    override val refractionLabel = "Refraction / Distortion"
    override val reflectionLabel = "Reflection / Highlight"
    override val glassDepthLabel = "Glass Depth"
    override val borderBrightnessLabel = "Border Brightness"
    override val resetButtonGlass = "Reset Button Glass"
    override val resetSurfaceGlass = "Reset Surface Glass"
    override val resetIndicatorGlass = "Reset Page Indicator Glass"
    override val resetAllGlass = "Reset All Glass Settings"
    override val themeModeTitle = "Theme Mode"
    override val themePreservesGlassHint = "All Liquid Glass customizations are preserved when switching themes."
    override val themeFollowSystem = "Follow System (Default)"
    override val themeDarkMode = "Dark Mode"
    override val themeLightMode = "Light Mode"
    override val motionAndAnimations = "Motion & Animations"
    override val enableAnimations = "Enable Animations"
    override val animationsOnDesc = "Smooth spring physics & elastic interactions active"
    override val animationsReducedDesc = "Reduced motion mode active"
    override val backupTitle = "Backup & Restore"
    override val backupSubtitle = "Local Storage Access Framework"
    override val automaticBackup = "Automatic Backup"
    override val autoBackupDesc = "Debounced after changes & scheduled via WorkManager"
    override val backupDirectoryLabel = "Backup Directory"
    override val lastBackupLabel = "Last Backup"
    override val chooseBackupLocation = "Choose Backup Location"
    override val retainVersionsLabel = "Retain Backup Versions"
    override val periodicScheduleLabel = "Periodic Schedule"
    override val manualBackupExport = "Manual Backup & Export"
    override val manualBackupDesc = "External backups survive app uninstallation."
    override val backupNow = "Backup Now"
    override val exportFile = "Export File"
    override val restoreFromBackup = "Restore from Backup"
    override val restoreDesc = "Validates format, version, and SHA-256 checksum before restoring."
    override val selectBackupFile = "Select Backup File"
    override val backupActivityLog = "Backup Activity Log"
    override val confirmRestoreTitle = "Confirm Backup Restore"
    override val restoreNowButton = "Restore Now"
    override val retryButton = "Retry"
    override val reselectFolderButton = "Re-select Folder"
    override val pinInvalidError = "Invalid PIN"
    override val unlockButton = "Unlock"
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { IndonesianStrings }
