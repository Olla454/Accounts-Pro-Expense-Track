package com.example.domain.repository

import com.example.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeRecentTransactions(limit: Int = 50): Flow<List<Transaction>>
    fun observeAllTransactions(): Flow<List<Transaction>>
    fun observeTransaction(transactionId: String): Flow<Transaction?>
    fun observeTransactionsByDateRange(startTimestamp: Long, endTimestamp: Long): Flow<List<Transaction>>
    fun observeTransactionsByWallet(walletId: String): Flow<List<Transaction>>
    
    suspend fun addTransaction(transaction: Transaction): Result<Unit>
    suspend fun updateTransaction(transaction: Transaction): Result<Unit>
    suspend fun deleteTransaction(transactionId: String): Result<Unit>
}
