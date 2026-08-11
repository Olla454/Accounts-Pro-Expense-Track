package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.repository.CategoryRepositoryImpl
import com.example.data.repository.FinancialRepositoryImpl
import com.example.data.repository.TransactionRepositoryImpl
import com.example.data.repository.WalletRepositoryImpl
import com.example.data.repository.SavingsGoalRepositoryImpl
import com.example.data.repository.SettingsRepositoryImpl
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import com.example.domain.repository.SavingsGoalRepository
import com.example.domain.repository.SettingsRepository

interface AppContainer {
    val categoryRepository: CategoryRepository
    val walletRepository: WalletRepository
    val transactionRepository: TransactionRepository
    val financialRepository: FinancialRepository
    val savingsGoalRepository: SavingsGoalRepository
    val settingsRepository: SettingsRepository
    val financialEngine: FinancialEngineImpl
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    
    override val categoryRepository: CategoryRepository by lazy {
        CategoryRepositoryImpl(database.categoryDao())
    }
    
    override val walletRepository: WalletRepository by lazy {
        WalletRepositoryImpl(database.walletDao())
    }
    
    override val transactionRepository: TransactionRepository by lazy {
        TransactionRepositoryImpl(database.transactionDao())
    }
    
    override val financialRepository: FinancialRepository by lazy {
        FinancialRepositoryImpl(database.transactionDao())
    }

    override val savingsGoalRepository: SavingsGoalRepository by lazy {
        SavingsGoalRepositoryImpl(database.savingsGoalDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(database.settingsDao())
    }
    
    override val financialEngine: FinancialEngineImpl by lazy {
        FinancialEngineImpl(walletRepository, categoryRepository, transactionRepository, financialRepository)
    }
}
