package com.example.domain.engine

sealed class FinancialError {
    object InvalidAmount : FinancialError()
    object WalletNotFound : FinancialError()
    object WalletInactive : FinancialError()
    object CategoryNotFound : FinancialError()
    object CategoryTypeMismatch : FinancialError()
    object RecipientRequired : FinancialError()
    object SameWalletTransfer : FinancialError()
    object InvalidTransactionSemantics : FinancialError()
    object InsufficientBalance : FinancialError()
    object InvalidSavingsDestination : FinancialError()
    object TransactionNotFound : FinancialError()
    data class DatabaseFailure(val message: String?) : FinancialError()
}

fun FinancialError.toUserMessage(): String {
    return when (this) {
        FinancialError.InvalidAmount -> "Please enter a valid amount greater than zero."
        FinancialError.WalletNotFound -> "Selected wallet was not found."
        FinancialError.WalletInactive -> "Selected wallet is inactive."
        FinancialError.CategoryNotFound -> "Selected category was not found."
        FinancialError.CategoryTypeMismatch -> "Selected category type does not match the transaction."
        FinancialError.RecipientRequired -> "Please enter a recipient."
        FinancialError.SameWalletTransfer -> "Cannot transfer to the same wallet."
        FinancialError.InvalidTransactionSemantics -> "Invalid transaction details."
        FinancialError.InsufficientBalance -> "Insufficient balance in selected wallet."
        FinancialError.InvalidSavingsDestination -> "Selected wallet is not a savings wallet."
        FinancialError.TransactionNotFound -> "Transaction not found."
        is FinancialError.DatabaseFailure -> "A database error occurred: ${message ?: "Unknown error"}"
    }
}
