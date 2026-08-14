package com.example.domain.repository

import kotlinx.coroutines.flow.Flow

data class CategoryExpense(
    val categoryId: String?,
    val totalAmount: Long
)

interface FinancialRepository {
    fun observeWalletBalance(walletId: String): Flow<Long>
    fun observeSavingsBalance(): Flow<Long>
    fun observeTotalAssets(): Flow<Long>
    fun observeExpenseTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long>
    fun observeIncomeTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long>
    fun observeSentTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long>
    fun observeLostTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long>
    fun observeBalanceAdditionTotal(startTimestamp: Long, endTimestamp: Long): Flow<Long>
    fun observeExpenseByCategory(startTimestamp: Long, endTimestamp: Long): Flow<List<CategoryExpense>>
    fun observeIncomeByCategory(startTimestamp: Long, endTimestamp: Long): Flow<List<CategoryExpense>>
}
