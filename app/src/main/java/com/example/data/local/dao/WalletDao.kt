package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {

    @Query("SELECT * FROM wallets WHERE isActive = 1 ORDER BY createdAt ASC")
    fun observeActiveWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets ORDER BY name ASC")
    fun observeAllWallets(): Flow<List<WalletEntity>>

    @Query("SELECT * FROM wallets WHERE id = :walletId")
    fun observeWalletById(walletId: String): Flow<WalletEntity?>

    @Query("SELECT COUNT(*) > 0 FROM wallets WHERE id = :walletId AND isActive = 1")
    fun observeWalletExistence(walletId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: WalletEntity)

    @Update
    suspend fun updateWallet(wallet: WalletEntity)

    @Query("UPDATE wallets SET isActive = 0, updatedAt = :timestamp WHERE id = :walletId")
    suspend fun archiveWallet(walletId: String, timestamp: Long)
}
