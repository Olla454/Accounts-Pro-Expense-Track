package com.example.data.repository

import android.database.sqlite.SQLiteException
import com.example.data.local.dao.WalletDao
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.Wallet
import com.example.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WalletRepositoryImpl(
    private val walletDao: WalletDao
) : WalletRepository {

    override fun observeActiveWallets(): Flow<List<Wallet>> {
        return walletDao.observeActiveWallets().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeAllWallets(): Flow<List<Wallet>> {
        return walletDao.observeAllWallets().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeWallet(walletId: String): Flow<Wallet?> {
        return walletDao.observeWalletById(walletId).map { it?.toDomain() }
    }

    override suspend fun createWallet(wallet: Wallet): Result<Unit> {
        return try {
            walletDao.insertWallet(wallet.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateWallet(wallet: Wallet): Result<Unit> {
        return try {
            walletDao.updateWallet(wallet.toEntity())
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun archiveWallet(walletId: String, timestamp: Long): Result<Unit> {
        return try {
            walletDao.archiveWallet(walletId, timestamp)
            Result.success(Unit)
        } catch (e: SQLiteException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
