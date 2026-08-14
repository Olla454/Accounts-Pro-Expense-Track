package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.remote.ExchangeRateApiService
import com.example.data.repository.CategoryRepositoryImpl
import com.example.data.repository.ExchangeRateRepositoryImpl
import com.example.data.repository.FinancialRepositoryImpl
import com.example.data.repository.RetrofitExchangeRateProvider
import com.example.data.repository.SavingsGoalRepositoryImpl
import com.example.data.repository.SettingsRepositoryImpl
import com.example.data.repository.TransactionRepositoryImpl
import com.example.data.repository.WalletRepositoryImpl
import com.example.domain.DisplayCurrencyManager
import com.example.domain.engine.FinancialEngineImpl
import com.example.domain.repository.CategoryRepository
import com.example.domain.repository.ExchangeRateRepository
import com.example.domain.repository.FinancialRepository
import com.example.domain.repository.SavingsGoalRepository
import com.example.domain.repository.SettingsRepository
import com.example.domain.repository.TransactionRepository
import com.example.domain.repository.WalletRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val categoryRepository: CategoryRepository
    val walletRepository: WalletRepository
    val transactionRepository: TransactionRepository
    val financialRepository: FinancialRepository
    val savingsGoalRepository: SavingsGoalRepository
    val settingsRepository: SettingsRepository
    val exchangeRateRepository: ExchangeRateRepository
    val financialEngine: FinancialEngineImpl
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: AppDatabase by lazy { AppDatabase.getDatabase(context) }

    private val moshi: Moshi by lazy {
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    private val exchangeRateApiService: ExchangeRateApiService by lazy {
        retrofit.create(ExchangeRateApiService::class.java)
    }

    private val exchangeRateProvider: RetrofitExchangeRateProvider by lazy {
        RetrofitExchangeRateProvider(exchangeRateApiService)
    }

    override val exchangeRateRepository: ExchangeRateRepository by lazy {
        ExchangeRateRepositoryImpl(context, exchangeRateProvider).also { repo ->
            DisplayCurrencyManager.attachRepository(repo)
        }
    }
    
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
