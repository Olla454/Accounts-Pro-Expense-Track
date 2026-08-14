package com.example.domain.engine

import com.example.domain.model.TransactionType

sealed class FinancialCommand {
    data class AddExpense(
        val amount: Long,
        val walletId: String,
        val categoryId: String,
        val title: String?,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class AddIncome(
        val amount: Long,
        val walletId: String,
        val categoryId: String,
        val title: String?,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class AddBalance(
        val amount: Long,
        val walletId: String,
        val title: String?,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class SendMoney(
        val amount: Long,
        val walletId: String,
        val recipient: String,
        val title: String? = null,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class RecordLost(
        val amount: Long,
        val walletId: String,
        val how: String?,
        val where: String?,
        val title: String?,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class TransferMoney(
        val amount: Long,
        val fromWalletId: String,
        val toWalletId: String,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class TransferToSavings(
        val amount: Long,
        val fromWalletId: String,
        val toSavingsWalletId: String,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()

    data class EditTransaction(
        val transactionId: String,
        val type: TransactionType,
        val amount: Long,
        val fromWalletId: String?,
        val toWalletId: String?,
        val categoryId: String?,
        val title: String?,
        val recipient: String?,
        val note: String?,
        val timestamp: Long
    ) : FinancialCommand()
}
