package com.example.presentation.dashboard

import com.example.presentation.model.TransactionUiItem
import com.example.domain.model.Wallet

data class DashboardUiState(
    val isLoading: Boolean = true,
    val primaryWallet: Wallet? = null,
    val primaryBalance: Long = 0L,
    val displayCurrency: String = "BDT",
    val todayIncome: Long = 0L,
    val todayExpense: Long = 0L,
    val todaySent: Long = 0L,
    val savingsBalance: Long = 0L,
    val recentTransactions: List<TransactionUiItem> = emptyList(),
    val hasMoreTransactions: Boolean = false,
    val error: String? = null
)
