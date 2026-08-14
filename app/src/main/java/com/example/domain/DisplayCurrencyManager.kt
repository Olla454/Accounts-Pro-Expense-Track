package com.example.domain

import com.example.domain.currency.ExchangeRateState
import com.example.domain.model.DisplayCurrency
import com.example.domain.repository.ExchangeRateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object DisplayCurrencyManager {
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _displayCurrency = MutableStateFlow("BDT")
    val displayCurrency: StateFlow<String> = _displayCurrency.asStateFlow()

    private val _repositoryState = MutableStateFlow<ExchangeRateRepository?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val rateState: StateFlow<ExchangeRateState> = _repositoryState.flatMapLatest { repo ->
        repo?.rateState ?: flowOf(ExchangeRateState(snapshot = null))
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = ExchangeRateState(snapshot = null)
    )

    val activeCurrencies: StateFlow<List<DisplayCurrency>> = rateState.combine(_displayCurrency) { state, _ ->
        val rates = state.snapshot?.rates ?: emptyMap()
        DisplayCurrency.buildCurrencies(rates)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = DisplayCurrency.SUPPORTED_CURRENCIES
    )

    val currentCurrency: StateFlow<DisplayCurrency> = combine(_displayCurrency, activeCurrencies) { code, currencies ->
        currencies.find { it.code.equals(code, ignoreCase = true) }
            ?: DisplayCurrency.fromCode(code)
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = DisplayCurrency.DEFAULT
    )

    private var repository: ExchangeRateRepository? = null

    fun attachRepository(repo: ExchangeRateRepository) {
        this.repository = repo
        _repositoryState.value = repo
    }

    fun setDisplayCurrency(currency: String) {
        _displayCurrency.value = currency
    }

    fun getCurrency(targetCurrency: String): DisplayCurrency {
        return activeCurrencies.value.find { it.code.equals(targetCurrency, ignoreCase = true) }
            ?: currentCurrency.value.takeIf { it.code.equals(targetCurrency, ignoreCase = true) }
            ?: DisplayCurrency.fromCode(targetCurrency, rateState.value.snapshot?.rates ?: emptyMap())
    }

    fun getExchangeRate(targetCurrency: String): Double {
        val curr = activeCurrencies.value.find { it.code.equals(targetCurrency, ignoreCase = true) }
        return curr?.rateToBdt ?: DisplayCurrency.fromCode(targetCurrency).rateToBdt
    }

    fun getCurrencySymbol(targetCurrency: String): String {
        val curr = activeCurrencies.value.find { it.code.equals(targetCurrency, ignoreCase = true) }
        return curr?.symbol ?: DisplayCurrency.fromCode(targetCurrency).symbol
    }

    suspend fun refreshRates(force: Boolean = false) {
        repository?.refreshRates(force)
    }

    fun refreshRatesAsync(force: Boolean = false) {
        scope.launch {
            repository?.refreshRates(force)
        }
    }
}
