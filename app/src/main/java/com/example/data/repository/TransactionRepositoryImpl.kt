package com.example.data.repository

import android.database.sqlite.SQLiteException
import com.example.data.local.dao.TransactionDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.Transaction
import com.example.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun observeRecentTransactions(limit: Int): Flow<List<Transaction>> {
        return transactionDao.observeRecentTransactions(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeAllTransactions(): Flow<List<Transaction>> {
        return transactionDao.observeAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeTransaction(transactionId: String): Flow<Transaction?> {
        return transactionDao.observeTransactionById(transactionId).map { it?.toDomain() }
    }

    override fun observeTransactionsByDateRange(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<List<Transaction>> {
        return transactionDao.observeTransactionsWithinRange(startTimestamp, endTimestamp).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeTransactionsByWallet(walletId: String): Flow<List<Transaction>> {
        return transactionDao.observeTransactionsForWallet(walletId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addTransaction(transaction: Transaction): Result<Unit> {
        return try {
            transactionDao.insertTransaction(transaction.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTransaction(transaction: Transaction): Result<Unit> {
        return try {
            transactionDao.updateTransaction(transaction.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(transactionId: String): Result<Unit> {
        return try {
            transactionDao.deleteTransactionById(transactionId)
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
