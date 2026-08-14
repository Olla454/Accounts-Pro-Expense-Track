package com.example.data.repository

import com.example.data.remote.ExchangeRateApiService
import com.example.domain.currency.ExchangeRateProvider
import com.example.domain.currency.ExchangeRateSnapshot

class RetrofitExchangeRateProvider(
    private val apiService: ExchangeRateApiService
) : ExchangeRateProvider {

    override suspend fun fetchRates(baseCurrency: String): Result<ExchangeRateSnapshot> {
        return runCatching {
            val response = apiService.getLatestRates(baseCurrency)
            val rates = response.rates
            if (response.result == "success" && !rates.isNullOrEmpty()) {
                val lastUpdate = (response.timeLastUpdateUnix ?: 0L) * 1000L
                val nextUpdate = (response.timeNextUpdateUnix ?: 0L) * 1000L
                val now = System.currentTimeMillis()
                ExchangeRateSnapshot(
                    baseCurrency = response.baseCode ?: baseCurrency,
                    rates = rates,
                    provider = response.provider ?: "ExchangeRate-API",
                    fetchedAtMillis = now,
                    rateDateMillis = if (lastUpdate > 0) lastUpdate else now,
                    nextRefreshMillis = if (nextUpdate > now) nextUpdate else (now + 60_000L)
                )
            } else {
                throw IllegalStateException("Failed to fetch exchange rates: ${response.result}")
            }
        }
    }
}
