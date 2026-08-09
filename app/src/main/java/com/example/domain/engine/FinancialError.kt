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
