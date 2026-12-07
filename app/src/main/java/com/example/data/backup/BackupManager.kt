package com.example.data.backup

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.room.withTransaction
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.KosKuApplication
import com.example.data.local.KosKuDatabase
import com.example.data.local.entity.BackupMetadataEntity
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.WalletEntity
import com.example.data.preferences.PreferencesRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class BackupPreview(
    val format: String,
    val schemaVersion: Int,
    val createdAtMillis: Long,
    val walletCount: Int,
    val transactionCount: Int,
    val categoryCount: Int,
    val budgetCount: Int,
    val goalCount: Int,
    val rawPayload: String,
)

class BackupManager(
    private val context: Context,
    private val database: KosKuDatabase,
    private val preferencesRepository: PreferencesRepository,
) {
    companion object {
        const val BACKUP_FORMAT = "KOSKU_FINANCE_BACKUP"
        const val SCHEMA_VERSION = 1
        const val AUTO_WORK_NAME = "kosku_periodic_auto_backup"
        private const val SAFETY_DIR_NAME = "safety_backups"
    }

    suspend fun createBackupPayload(): Pair<String, Int> {
        val wallets = database.walletDao().getAllOnce()
        val categories = database.categoryDao().getAllOnce()
        val transactions = database.transactionDao().getAllOnce()
        val budgets = database.budgetDao().getAllOnce()
        val goals = database.savingsGoalDao().getAllOnce()

        val dataObj = JSONObject().apply {
            put("wallets", JSONArray().apply {
                wallets.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.id)
                        put("name", w.name)
                        put("type", w.type)
                        put("subType", w.subType)
                        put("balance", w.balance)
                        put("isDefault", w.isDefault)
                        put("createdAt", w.createdAt)
                        put("updatedAt", w.updatedAt)
                    })
                }
            })
            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("type", c.type)
                        put("iconKey", c.iconKey)
                        put("isCustom", c.isCustom)
                    })
                }
            })
            put("transactions", JSONArray().apply {
                transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("type", t.type)
                        put("amount", t.amount)
                        put("description", t.description)
                        put("notes", t.notes)
                        put("categoryId", t.categoryId ?: JSONObject.NULL)
                        put("walletId", t.walletId)
                        put("toWalletId", t.toWalletId ?: JSONObject.NULL)
                        put("dateMillis", t.dateMillis)
                        put("createdAt", t.createdAt)
                        put("updatedAt", t.updatedAt)
                    })
                }
            })
            put("budgets", JSONArray().apply {
                budgets.forEach { b ->
                    put(JSONObject().apply {
                        put("id", b.id)
                        put("name", b.name)
                        put("categoryId", b.categoryId ?: JSONObject.NULL)
                        put("limitAmount", b.limitAmount)
                        put("yearMonth", b.yearMonth)
                        put("notifyAt80", b.notifyAt80)
                        put("notifyAt100", b.notifyAt100)
                        put("createdAt", b.createdAt)
                    })
                }
            })
            put("savingsGoals", JSONArray().apply {
                goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("name", g.name)
                        put("targetAmount", g.targetAmount)
                        put("savedAmount", g.savedAmount)
                        put("targetDateMillis", g.targetDateMillis ?: JSONObject.NULL)
                        put("imagePath", g.imagePath ?: JSONObject.NULL)
                        put("celebratedTargetAmount", g.celebratedTargetAmount ?: JSONObject.NULL)
                        put("createdAt", g.createdAt)
                        put("updatedAt", g.updatedAt)
                    })
                }
            })
        }

        val canonicalData = dataObj.toString()
        val checksum = sha256(canonicalData)

        val root = JSONObject().apply {
            put("format", BACKUP_FORMAT)
            put("version", SCHEMA_VERSION)
            put("createdAtMillis", System.currentTimeMillis())
            put("checksum", checksum)
            put("data", dataObj)
        }

        val totalRecords = wallets.size + categories.size + transactions.size + budgets.size + goals.size
        return root.toString(2) to totalRecords
    }

    suspend fun performBackupToDirectory(isAutoBackup: Boolean): Result<String> {
        val prefs = preferencesRepository.getBackupPreferencesOnce()
        val uriString = prefs.backupDirectoryUri
            ?: return recordFailure(
                isAutoBackup = isAutoBackup,
                locationLabel = "None",
                message = "No backup folder selected. Choose a folder via Storage Access Framework.",
            )

        val treeUri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return recordFailure(isAutoBackup, prefs.backupDirectoryLabel, "Invalid backup folder URI")

        val dir = DocumentFile.fromTreeUri(context, treeUri)
        if (dir == null || !dir.exists() || !dir.canWrite()) {
            return recordFailure(
                isAutoBackup = isAutoBackup,
                locationLabel = prefs.backupDirectoryLabel,
                message = "Backup folder permission unavailable or revoked. Please re-select the backup directory.",
            )
        }

        return runCatching {
            val (payload, recordCount) = createBackupPayload()
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val prefix = if (isAutoBackup) "kosku_auto_" else "kosku_manual_"
            val fileName = "${prefix}${stamp}.json"
            val docFile = dir.createFile("application/json", fileName)
                ?: throw IllegalStateException("Could not create backup file in selected directory")

            context.contentResolver.openOutputStream(docFile.uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Unable to open output stream for backup file")

            // Save local app-private safety copy too (clearly marked internal)
            writeAppPrivateSafetyCopy(payload, "latest_safety_backup.json")

            // Enforce retention on auto-backup files
            enforceRetention(dir, prefs.retentionCount)

            val now = System.currentTimeMillis()
            database.backupMetadataDao().insert(
                BackupMetadataEntity(
                    fileName = fileName,
                    locationLabel = prefs.backupDirectoryLabel,
                    timestampMillis = now,
                    isAutoBackup = isAutoBackup,
                    status = "SUCCESS",
                    message = "Saved $recordCount records",
                    recordCount = recordCount,
                ),
            )
            preferencesRepository.recordBackupOutcome(now, "Success ($fileName)", null)
            fileName
        }.onFailure { err ->
            recordFailure(isAutoBackup, prefs.backupDirectoryLabel, err.message ?: "Backup write failed")
        }
    }

    suspend fun exportBackupToUri(targetUri: Uri): Result<String> {
        return runCatching {
            val (payload, recordCount) = createBackupPayload()
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Failed to write exported backup file")

            val now = System.currentTimeMillis()
            val fileName = DocumentFile.fromSingleUri(context, targetUri)?.name ?: "kosku_export.json"
            database.backupMetadataDao().insert(
                BackupMetadataEntity(
                    fileName = fileName,
                    locationLabel = "Manual Export",
                    timestampMillis = now,
                    isAutoBackup = false,
                    status = "SUCCESS",
                    message = "Exported $recordCount records",
                    recordCount = recordCount,
                ),
            )
            preferencesRepository.recordBackupOutcome(now, "Exported ($fileName)", null)
            fileName
        }
    }

    suspend fun exportTransactionsCsvToUri(targetUri: Uri): Result<Int> {
        return runCatching {
            val wallets = database.walletDao().getAllOnce().associateBy { it.id }
            val categories = database.categoryDao().getAllOnce().associateBy { it.id }
            val txs = database.transactionDao().getAllOnce()

            val sb = StringBuilder()
            sb.appendLine("ID,Date,Type,Amount_IDR,Description,Category,Wallet,To_Wallet,Notes")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            txs.forEach { t ->
                val catName = t.categoryId?.let { categories[it]?.name } ?: ""
                val walletName = wallets[t.walletId]?.name ?: ""
                val toWalletName = t.toWalletId?.let { wallets[it]?.name } ?: ""
                sb.appendLine(
                    listOf(
                        t.id.toString(),
                        csvEscape(sdf.format(Date(t.dateMillis))),
                        csvEscape(t.type),
                        t.amount.toString(),
                        csvEscape(t.description),
                        csvEscape(catName),
                        csvEscape(walletName),
                        csvEscape(toWalletName),
                        csvEscape(t.notes),
                    ).joinToString(","),
                )
            }

            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Cannot write CSV file")
            txs.size
        }
    }

    fun validateBackupFromUri(uri: Uri): Result<BackupPreview> {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: throw IllegalStateException("Unable to read selected backup file")

            validateBackupJson(raw)
        }
    }

    fun validateBackupJson(raw: String): BackupPreview {
        val root = JSONObject(raw)
        val format = root.optString("format", "")
        if (format != BACKUP_FORMAT) {
            throw IllegalArgumentException("Invalid backup format. Expected KosKu Finance backup file.")
        }
        val version = root.optInt("version", -1)
        if (version !in 1..SCHEMA_VERSION) {
            throw IllegalArgumentException("Unsupported backup version: $version")
        }
        val expectedChecksum = root.optString("checksum", "")
        val dataObj = root.optJSONObject("data")
            ?: throw IllegalArgumentException("Backup file is missing financial data payload")

        val actualChecksum = sha256(dataObj.toString())
        if (expectedChecksum.isNotEmpty() && expectedChecksum != actualChecksum) {
            throw IllegalArgumentException("Backup integrity check failed (file may be corrupted or modified)")
        }

        val wallets = dataObj.optJSONArray("wallets") ?: JSONArray()
        val categories = dataObj.optJSONArray("categories") ?: JSONArray()
        val transactions = dataObj.optJSONArray("transactions") ?: JSONArray()
        val budgets = dataObj.optJSONArray("budgets") ?: JSONArray()
        val goals = dataObj.optJSONArray("savingsGoals") ?: JSONArray()

        return BackupPreview(
            format = format,
            schemaVersion = version,
            createdAtMillis = root.optLong("createdAtMillis", 0L),
            walletCount = wallets.length(),
            transactionCount = transactions.length(),
            categoryCount = categories.length(),
            budgetCount = budgets.length(),
            goalCount = goals.length(),
            rawPayload = raw,
        )
    }

    suspend fun restoreFromValidatedPreview(preview: BackupPreview): Result<Unit> {
        return runCatching {
            // Create an app-private pre-restore safety backup first
            val (safetyPayload, _) = createBackupPayload()
            val safetyName = "pre_restore_safety_${System.currentTimeMillis()}.json"
            writeAppPrivateSafetyCopy(safetyPayload, safetyName)

            val root = JSONObject(preview.rawPayload)
            val dataObj = root.getJSONObject("data")

            val wallets = parseWallets(dataObj.optJSONArray("wallets") ?: JSONArray())
            val categories = parseCategories(dataObj.optJSONArray("categories") ?: JSONArray())
            val transactions = parseTransactions(dataObj.optJSONArray("transactions") ?: JSONArray())
            val budgets = parseBudgets(dataObj.optJSONArray("budgets") ?: JSONArray())
            val goals = parseGoals(dataObj.optJSONArray("savingsGoals") ?: JSONArray())

            database.withTransaction {
                database.transactionDao().deleteAll()
                database.budgetDao().deleteAll()
                database.savingsGoalDao().deleteAll()
                database.walletDao().deleteAll()
                database.categoryDao().deleteAll()

                database.walletDao().insertAll(wallets)
                database.categoryDao().insertAll(categories)
                database.transactionDao().insertAll(transactions)
                database.budgetDao().insertAll(budgets)
                database.savingsGoalDao().insertAll(goals)

                KosKuDatabase.seedDefaultsIfEmpty(database)
            }
            preferencesRepository.setDemoModeActive(false)
        }
    }

    fun schedulePeriodicAutoBackup(enabled: Boolean, intervalHours: Int) {
        runCatching {
            val workManager = WorkManager.getInstance(context)
            if (!enabled) {
                workManager.cancelUniqueWork(AUTO_WORK_NAME)
                return
            }
            val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(
                intervalHours.toLong().coerceAtLeast(15L),
                TimeUnit.HOURS,
            ).build()
            workManager.enqueueUniquePeriodicWork(
                AUTO_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }.onFailure { err ->
            android.util.Log.w("BackupManager", "Could not schedule periodic auto-backup", err)
        }
    }

    private suspend fun recordFailure(
        isAutoBackup: Boolean,
        locationLabel: String,
        message: String,
    ): Result<String> {
        val now = System.currentTimeMillis()
        database.backupMetadataDao().insert(
            BackupMetadataEntity(
                fileName = "-",
                locationLabel = locationLabel,
                timestampMillis = now,
                isAutoBackup = isAutoBackup,
                status = "FAILED",
                message = message,
                recordCount = 0,
            ),
        )
        preferencesRepository.recordBackupOutcome(now, "Failed", message)
        return Result.failure(IllegalStateException(message))
    }

    private fun writeAppPrivateSafetyCopy(payload: String, name: String) {
        val dir = File(context.filesDir, SAFETY_DIR_NAME).apply { mkdirs() }
        File(dir, name).writeText(payload, Charsets.UTF_8)
        val oldFiles = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: return
        oldFiles.drop(5).forEach { it.delete() }
    }

    private fun enforceRetention(dir: DocumentFile, keepCount: Int) {
        val autoFiles = dir.listFiles()
            .filter { it.isFile && (it.name?.startsWith("kosku_auto_") == true) }
            .sortedByDescending { it.lastModified() }
        autoFiles.drop(keepCount.coerceAtLeast(1)).forEach { it.delete() }
    }

    private fun parseWallets(arr: JSONArray): List<WalletEntity> = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        WalletEntity(
            id = o.getLong("id"),
            name = o.getString("name"),
            type = o.getString("type"),
            subType = o.optString("subType", "Other"),
            balance = o.getLong("balance"),
            isDefault = o.optBoolean("isDefault", false),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )
    }

    private fun parseCategories(arr: JSONArray): List<CategoryEntity> = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        CategoryEntity(
            id = o.getLong("id"),
            name = o.getString("name"),
            type = o.getString("type"),
            iconKey = o.optString("iconKey", "custom"),
            isCustom = o.optBoolean("isCustom", false),
        )
    }

    private fun parseTransactions(arr: JSONArray): List<TransactionEntity> = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        TransactionEntity(
            id = o.getLong("id"),
            type = o.getString("type"),
            amount = o.getLong("amount"),
            description = o.getString("description"),
            notes = o.optString("notes", ""),
            categoryId = if (o.isNull("categoryId")) null else o.getLong("categoryId"),
            walletId = o.getLong("walletId"),
            toWalletId = if (o.isNull("toWalletId")) null else o.getLong("toWalletId"),
            dateMillis = o.getLong("dateMillis"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )
    }

    private fun parseBudgets(arr: JSONArray): List<BudgetEntity> = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        BudgetEntity(
            id = o.getLong("id"),
            name = o.getString("name"),
            categoryId = if (o.isNull("categoryId")) null else o.getLong("categoryId"),
            limitAmount = o.getLong("limitAmount"),
            yearMonth = o.getString("yearMonth"),
            notifyAt80 = o.optBoolean("notifyAt80", true),
            notifyAt100 = o.optBoolean("notifyAt100", true),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
        )
    }

    private fun parseGoals(arr: JSONArray): List<SavingsGoalEntity> = (0 until arr.length()).map { i ->
        val o = arr.getJSONObject(i)
        SavingsGoalEntity(
            id = o.getLong("id"),
            name = o.getString("name"),
            targetAmount = o.getLong("targetAmount"),
            savedAmount = o.getLong("savedAmount"),
            targetDateMillis = if (o.isNull("targetDateMillis")) null else o.getLong("targetDateMillis"),
            imagePath = if (o.isNull("imagePath")) null else o.optString("imagePath").ifBlank { null },
            celebratedTargetAmount = if (!o.has("celebratedTargetAmount") || o.isNull("celebratedTargetAmount")) {
                null
            } else {
                o.optLong("celebratedTargetAmount")
            },
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
        )
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

class AutoBackupWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? KosKuApplication ?: return Result.failure()
        val prefs = app.preferencesRepository.getBackupPreferencesOnce()
        if (!prefs.autoBackupEnabled || prefs.backupDirectoryUri == null) {
            return Result.success()
        }
        val outcome = app.backupManager.performBackupToDirectory(isAutoBackup = true)
        return if (outcome.isSuccess) Result.success() else Result.retry()
    }
}
