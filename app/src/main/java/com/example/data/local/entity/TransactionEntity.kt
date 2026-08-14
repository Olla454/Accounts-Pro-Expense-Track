package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["fromWalletId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = WalletEntity::class,
            parentColumns = ["id"],
            childColumns = ["toWalletId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["type"]),
        Index(value = ["fromWalletId"]),
        Index(value = ["toWalletId"]),
        Index(value = ["categoryId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val type: TransactionType,
    val amount: Long, // Positive minor units
    val fromWalletId: String?,
    val toWalletId: String?,
    val categoryId: String?,
    val title: String?,
    val recipient: String?,
    val note: String?,
    val timestamp: Long,
    val createdAt: Long,
    val updatedAt: Long
)

enum class TransactionType {
    EXPENSE,
    INCOME,
    BALANCE_ADDITION,
    SENT_MONEY,
    TRANSFER,
    SAVINGS_TRANSFER,
    LOST
}
