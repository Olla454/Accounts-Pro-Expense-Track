package com.example.domain.currency

interface ExchangeRateProvider {
    suspend fun fetchRates(baseCurrency: String = "BDT"): Result<ExchangeRateSnapshot>
}
