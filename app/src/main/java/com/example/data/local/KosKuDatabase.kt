package com.example.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.BackupMetadataDao
import com.example.data.local.dao.BudgetDao
import com.example.data.local.dao.CategoryDao
import com.example.data.local.dao.SavingsGoalDao
import com.example.data.local.dao.TransactionDao
import com.example.data.local.dao.WalletDao
import com.example.data.local.entity.BackupMetadataEntity
import com.example.data.local.entity.BudgetEntity
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.SavingsGoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.TransactionType
import com.example.data.local.entity.WalletEntity
import com.example.data.local.entity.WalletType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        WalletEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
        SavingsGoalEntity::class,
        BackupMetadataEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class KosKuDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun backupMetadataDao(): BackupMetadataDao

    companion object {
        const val DATABASE_NAME = "kosku_finance.db"

        @Volatile
        private var INSTANCE: KosKuDatabase? = null

        fun getInstance(context: Context): KosKuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE savings_goals ADD COLUMN imagePath TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE savings_goals ADD COLUMN celebratedTargetAmount INTEGER")
            }
        }

        private fun buildDatabase(context: Context): KosKuDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                KosKuDatabase::class.java,
                DATABASE_NAME,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            runCatching {
                                INSTANCE?.let { seedDefaultsIfEmpty(it) }
                            }.onFailure { err ->
                                Log.e("KosKuDatabase", "Failed seeding defaults onCreate", err)
                            }
                        }
                    }
                })
                .build()
        }

        suspend fun seedDefaultsIfEmpty(database: KosKuDatabase) {
            database.withTransaction {
                val walletDao = database.walletDao()
                if (walletDao.count() == 0) {
                    walletDao.insert(
                        WalletEntity(
                            name = "Cash",
                            type = WalletType.CASH,
                            subType = "Cash",
                            balance = 0L,
                            isDefault = true,
                        ),
                    )
                }

                val categoryDao = database.categoryDao()
                if (categoryDao.count() == 0) {
                    categoryDao.insertAll(defaultCategories())
                }
            }
        }

        fun defaultCategories(): List<CategoryEntity> = listOf(
            // Income
            CategoryEntity(name = "Uang bulanan", type = TransactionType.INCOME, iconKey = "allowance"),
            CategoryEntity(name = "Gaji", type = TransactionType.INCOME, iconKey = "salary"),
            CategoryEntity(name = "Bonus", type = TransactionType.INCOME, iconKey = "bonus"),
            CategoryEntity(name = "Hadiah", type = TransactionType.INCOME, iconKey = "gift"),
            CategoryEntity(name = "Bisnis", type = TransactionType.INCOME, iconKey = "business"),
            CategoryEntity(name = "Other income", type = TransactionType.INCOME, iconKey = "other_income"),
            // Expense
            CategoryEntity(name = "Food and drinks", type = TransactionType.EXPENSE, iconKey = "food"),
            CategoryEntity(name = "Transportation", type = TransactionType.EXPENSE, iconKey = "transport"),
            CategoryEntity(name = "Boarding-house needs", type = TransactionType.EXPENSE, iconKey = "home"),
            CategoryEntity(name = "Laundry", type = TransactionType.EXPENSE, iconKey = "laundry"),
            CategoryEntity(name = "Education", type = TransactionType.EXPENSE, iconKey = "education"),
            CategoryEntity(name = "Shopping", type = TransactionType.EXPENSE, iconKey = "shopping"),
            CategoryEntity(name = "Entertainment", type = TransactionType.EXPENSE, iconKey = "entertainment"),
            CategoryEntity(name = "Health", type = TransactionType.EXPENSE, iconKey = "health"),
            CategoryEntity(name = "Bills", type = TransactionType.EXPENSE, iconKey = "bills"),
            CategoryEntity(name = "Savings", type = TransactionType.EXPENSE, iconKey = "savings"),
            CategoryEntity(name = "Other expenses", type = TransactionType.EXPENSE, iconKey = "other_expense"),
        )
    }
}
