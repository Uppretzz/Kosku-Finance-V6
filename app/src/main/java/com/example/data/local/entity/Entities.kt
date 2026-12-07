package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object WalletType {
    const val CASH = "CASH"
    const val DIGITAL = "DIGITAL"
}

object TransactionType {
    const val INCOME = "INCOME"
    const val EXPENSE = "EXPENSE"
    const val TRANSFER = "TRANSFER"
}

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: String,      // CASH or DIGITAL
    val subType: String,   // Cash, Bank, DANA, GoPay, OVO, Other
    val balance: Long,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: String,      // INCOME or EXPENSE
    val iconKey: String,
    val isCustom: Boolean = false,
)

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["toWalletId"],
            onDelete = ForeignKey.RESTRICT,
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["walletId"]),
        Index(value = ["toWalletId"]),
        Index(value = ["categoryId"]),
        Index(value = ["dateMillis"]),
        Index(value = ["type"]),
    ],
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,          // INCOME, EXPENSE, TRANSFER
    val amount: Long,          // Positive integer Rupiah
    val description: String,
    val notes: String = "",
    val categoryId: Long? = null,
    val walletId: Long,
    val toWalletId: Long? = null,
    val dateMillis: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["yearMonth"]),
    ],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryId: Long? = null, // null = overall monthly budget
    val limitAmount: Long,
    val yearMonth: String,        // YYYY-MM
    val notifyAt80: Boolean = true,
    val notifyAt100: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long,
    val targetDateMillis: Long? = null,
    val imagePath: String? = null,
    val celebratedTargetAmount: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "backup_metadata")
data class BackupMetadataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fileName: String,
    val locationLabel: String,
    val timestampMillis: Long,
    val isAutoBackup: Boolean,
    val status: String, // SUCCESS or FAILED
    val message: String,
    val recordCount: Int,
)
