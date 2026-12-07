package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.data.backup.BackupManager
import com.example.data.local.KosKuDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.FinanceRepository
import com.example.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KosKuApplication : Application() {

    lateinit var database: KosKuDatabase
        private set

    lateinit var preferencesRepository: PreferencesRepository
        private set

    lateinit var financeRepository: FinanceRepository
        private set

    lateinit var backupManager: BackupManager
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = KosKuDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        financeRepository = FinanceRepository(database, preferencesRepository)
        backupManager = BackupManager(this, database, preferencesRepository)

        runCatching { createNotificationChannel() }
            .onFailure { android.util.Log.w("KosKuApplication", "Notification channel creation failed", it) }

        financeRepository.setAutoBackupCallback {
            runCatching {
                val prefs = preferencesRepository.getBackupPreferencesOnce()
                if (prefs.autoBackupEnabled) {
                    backupManager.performBackupToDirectory(isAutoBackup = true)
                }
            }.onFailure { android.util.Log.w("KosKuApplication", "Auto-backup callback failed", it) }
        }

        appScope.launch {
            runCatching {
                financeRepository.ensureDefaultsSeeded()
                val backupPrefs = preferencesRepository.getBackupPreferencesOnce()
                backupManager.schedulePeriodicAutoBackup(
                    enabled = backupPrefs.autoBackupEnabled,
                    intervalHours = backupPrefs.scheduleIntervalHours,
                )
            }.onFailure { android.util.Log.e("KosKuApplication", "Startup initialization failed", it) }
        }

        appScope.launch {
            runCatching {
                financeRepository.budgetAlerts.collect { alert ->
                    postBudgetNotification(
                        title = if (alert.percentage > 100) {
                            "Budget Exceeded: ${alert.budgetName}"
                        } else {
                            "Budget Alert (${alert.percentage}%): ${alert.budgetName}"
                        },
                        body = "Spent ${Formatters.formatRupiah(alert.spent)} of ${Formatters.formatRupiah(alert.limit)}",
                    )
                }
            }.onFailure { android.util.Log.w("KosKuApplication", "Budget alert collector stopped", it) }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_BUDGET_ALERTS,
                "Budget Alerts",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Notifications when spending reaches configured budget thresholds"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun postBudgetNotification(title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        runCatching {
            val notification = NotificationCompat.Builder(this, CHANNEL_BUDGET_ALERTS)
                .setSmallIcon(R.mipmap.ic_launcher_round)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(this).notify(title.hashCode(), notification)
        }.onFailure { android.util.Log.w("KosKuApplication", "Failed posting budget notification", it) }
    }

    companion object {
        const val CHANNEL_BUDGET_ALERTS = "kosku_budget_alerts"
    }
}
