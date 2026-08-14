package com.example.data.repository

import android.content.Context
import com.example.domain.currency.ExchangeRateProvider
import com.example.domain.currency.ExchangeRateSnapshot
import com.example.domain.currency.ExchangeRateStaleness
import com.example.domain.currency.ExchangeRateState
import com.example.domain.repository.ExchangeRateRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ExchangeRateRepositoryImpl(
    context: Context,
    private val provider: ExchangeRateProvider
) : ExchangeRateRepository {

    private val prefs = context.getSharedPreferences("exchange_rate_prefs", Context.MODE_PRIVATE)

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Double::class.javaObjectType)
    private val jsonAdapter = moshi.adapter<Map<String, Double>>(mapType)

    private val fallbackSnapshot = ExchangeRateSnapshot(
        baseCurrency = "BDT",
        rates = mapOf(
            "BDT" to 1.0,
            "USD" to 1.0 / 120.0,
            "EUR" to 1.0 / 130.0,
            "GBP" to 1.0 / 150.0,
            "INR" to 1.0 / 1.4,
            "PKR" to 2.4,
            "CNY" to 1.0 / 16.0,
            "JPY" to 1.3
        ),
        provider = "Configured Defaults",
        fetchedAtMillis = 0L,
        rateDateMillis = 0L,
        nextRefreshMillis = 0L
    )

    private val _rateState = MutableStateFlow(loadInitialState())
    override val rateState: StateFlow<ExchangeRateState> = _rateState.asStateFlow()

    private fun loadInitialState(): ExchangeRateState {
        val cached = loadFromPrefs()
        return if (cached != null) {
            val isFresh = (System.currentTimeMillis() - cached.fetchedAtMillis) < STALE_THRESHOLD_MS
            val staleness = if (isFresh) ExchangeRateStaleness.FRESH else ExchangeRateStaleness.STALE
            ExchangeRateState(snapshot = cached, staleness = staleness)
        } else {
            ExchangeRateState(snapshot = fallbackSnapshot, staleness = ExchangeRateStaleness.UNAVAILABLE)
        }
    }

    override fun getLatestSnapshot(): ExchangeRateSnapshot? {
        return _rateState.value.snapshot
    }

    override suspend fun refreshRates(force: Boolean) {
        val currentState = _rateState.value
        val now = System.currentTimeMillis()

        // If not forcing, check if current snapshot is fresh
        if (!force && currentState.staleness == ExchangeRateStaleness.FRESH) {
            val snapshot = currentState.snapshot
            if (snapshot != null && (now - snapshot.fetchedAtMillis) < REFRESH_COOLDOWN_MS) {
                return
            }
        }

        _rateState.value = _rateState.value.copy(isLoading = true, errorMessage = null)

        val result = provider.fetchRates("BDT")
        result.onSuccess { newSnapshot ->
            saveToPrefs(newSnapshot)
            _rateState.value = ExchangeRateState(
                snapshot = newSnapshot,
                staleness = ExchangeRateStaleness.FRESH,
                isLoading = false,
                errorMessage = null
            )
        }.onFailure { error ->
            val cached = loadFromPrefs()
            if (cached != null) {
                _rateState.value = ExchangeRateState(
                    snapshot = cached,
                    staleness = ExchangeRateStaleness.STALE,
                    isLoading = false,
                    errorMessage = error.message ?: "Failed to update rates"
                )
            } else {
                _rateState.value = ExchangeRateState(
                    snapshot = fallbackSnapshot,
                    staleness = ExchangeRateStaleness.UNAVAILABLE,
                    isLoading = false,
                    errorMessage = error.message ?: "Failed to update rates"
                )
            }
        }
    }

    private fun saveToPrefs(snapshot: ExchangeRateSnapshot) {
        try {
            val jsonRates = jsonAdapter.toJson(snapshot.rates)
            prefs.edit()
                .putString("base_currency", snapshot.baseCurrency)
                .putString("rates_json", jsonRates)
                .putString("provider", snapshot.provider)
                .putLong("fetched_at", snapshot.fetchedAtMillis)
                .putLong("rate_date", snapshot.rateDateMillis)
                .putLong("next_refresh", snapshot.nextRefreshMillis)
                .apply()
        } catch (_: Exception) {
            // Ignore serialization errors
        }
    }

    private fun loadFromPrefs(): ExchangeRateSnapshot? {
        val jsonRates = prefs.getString("rates_json", null) ?: return null
        return try {
            val ratesMap = jsonAdapter.fromJson(jsonRates) ?: return null
            val base = prefs.getString("base_currency", "BDT") ?: "BDT"
            val providerName = prefs.getString("provider", "ExchangeRate-API") ?: "ExchangeRate-API"
            val fetchedAt = prefs.getLong("fetched_at", 0L)
            val rateDate = prefs.getLong("rate_date", 0L)
            val nextRefresh = prefs.getLong("next_refresh", 0L)

            ExchangeRateSnapshot(
                baseCurrency = base,
                rates = ratesMap,
                provider = providerName,
                fetchedAtMillis = fetchedAt,
                rateDateMillis = rateDate,
                nextRefreshMillis = nextRefresh
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val STALE_THRESHOLD_MS = 3_600_000L // 1 hour
        private const val REFRESH_COOLDOWN_MS = 60_000L // 1 minute
    }
}
