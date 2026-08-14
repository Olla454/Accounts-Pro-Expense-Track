package com.example.domain.model

data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: Long,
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
