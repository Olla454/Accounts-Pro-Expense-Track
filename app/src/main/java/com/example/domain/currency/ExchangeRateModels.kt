package com.example.domain.currency

data class ExchangeRateSnapshot(
    val baseCurrency: String = "BDT",
    val rates: Map<String, Double>,
    val provider: String = "ExchangeRate-API",
    val fetchedAtMillis: Long = System.currentTimeMillis(),
    val rateDateMillis: Long = System.currentTimeMillis(),
    val nextRefreshMillis: Long = System.currentTimeMillis() + 60_000L
)

enum class ExchangeRateStaleness {
    FRESH,
    STALE,
    UNAVAILABLE
}

data class ExchangeRateState(
    val snapshot: ExchangeRateSnapshot?,
    val staleness: ExchangeRateStaleness = ExchangeRateStaleness.UNAVAILABLE,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
