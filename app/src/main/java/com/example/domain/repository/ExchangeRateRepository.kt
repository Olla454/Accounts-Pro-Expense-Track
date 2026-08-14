package com.example.domain.repository

import com.example.domain.currency.ExchangeRateSnapshot
import com.example.domain.currency.ExchangeRateState
import kotlinx.coroutines.flow.StateFlow

interface ExchangeRateRepository {
    val rateState: StateFlow<ExchangeRateState>
    suspend fun refreshRates(force: Boolean = false)
    fun getLatestSnapshot(): ExchangeRateSnapshot?
}
