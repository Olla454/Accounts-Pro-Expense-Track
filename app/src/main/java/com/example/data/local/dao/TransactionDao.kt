package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

data class CategoryAggregation(
    val categoryId: String?,
    val totalAmount: Long
)

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :transactionId")
    suspend fun deleteTransactionById(transactionId: String)

    @Query("SELECT * FROM transactions WHERE id = :transactionId")
    fun observeTransactionById(transactionId: String): Flow<TransactionEntity?>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, createdAt DESC LIMIT :limit")
    fun observeRecentTransactions(limit: Int): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC, createdAt DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :startTimestamp AND timestamp < :endTimestamp ORDER BY timestamp DESC, createdAt DESC")
    fun observeTransactionsWithinRange(startTimestamp: Long, endTimestamp: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE fromWalletId = :walletId OR toWalletId = :walletId ORDER BY timestamp DESC, createdAt DESC")
    fun observeTransactionsForWallet(walletId: String): Flow<List<TransactionEntity>>

    @Query("SELECT COUNT(*) FROM transactions")
    fun countTransactions(): Flow<Int>

    @Query("""
        SELECT 
            (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE toWalletId = :walletId) -
            (SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE fromWalletId = :walletId)
    """)
    fun observeWalletBalance(walletId: String): Flow<Long>

    @Query("""
        SELECT 
            (SELECT COALESCE(SUM(amount), 0) FROM transactions INNER JOIN wallets ON transactions.toWalletId = wallets.id WHERE wallets.isActive = 1) -
            (SELECT COALESCE(SUM(amount), 0) FROM transactions INNER JOIN wallets ON transactions.fromWalletId = wallets.id WHERE wallets.isActive = 1)
    """)
    fun observeTotalAssets(): Flow<Long>

    
    @Query("""
        SELECT 
            (SELECT COALESCE(SUM(amount), 0) FROM transactions INNER JOIN wallets ON transactions.toWalletId = wallets.id WHERE wallets.isActive = 1 AND wallets.type = 'SAVINGS') -
            (SELECT COALESCE(SUM(amount), 0) FROM transactions INNER JOIN wallets ON transactions.fromWalletId = wallets.id WHERE wallets.isActive = 1 AND wallets.type = 'SAVINGS')
    """)
    fun observeSavingsBalance(): Flow<Long>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND timestamp >= :startTimestamp AND timestamp < :endTimestamp")
    fun observeAggregationByType(type: String, startTimestamp: Long, endTimestamp: Long): Flow<Long>

    @Query("SELECT categoryId, SUM(amount) as totalAmount FROM transactions WHERE type = :type AND timestamp >= :startTimestamp AND timestamp < :endTimestamp GROUP BY categoryId")
    fun observeCategoryAggregation(type: String, startTimestamp: Long, endTimestamp: Long): Flow<List<CategoryAggregation>>
}
