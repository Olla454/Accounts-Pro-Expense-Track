package com.example.domain.repository

import com.example.domain.model.Wallet
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun observeActiveWallets(): Flow<List<Wallet>>
    fun observeAllWallets(): Flow<List<Wallet>>
    fun observeWallet(walletId: String): Flow<Wallet?>
    suspend fun createWallet(wallet: Wallet): Result<Unit>
    suspend fun updateWallet(wallet: Wallet): Result<Unit>
    suspend fun archiveWallet(walletId: String, timestamp: Long): Result<Unit>
}
