package com.example.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object DisplayCurrencyManager {
    private val _displayCurrency = MutableStateFlow("BDT")
    val displayCurrency: StateFlow<String> = _displayCurrency.asStateFlow()

    fun setDisplayCurrency(currency: String) {
        _displayCurrency.value = currency
    }

    fun getExchangeRate(targetCurrency: String): Double {
        return when (targetCurrency) {
            "BDT" -> 1.0
            "USD" -> 1.0 / 120.0
            "EUR" -> 1.0 / 130.0
            "GBP" -> 1.0 / 150.0
            else -> 1.0
        }
    }

    fun getCurrencySymbol(currency: String): String {
        return when (currency) {
            "BDT" -> "৳"
            "USD" -> "$"
            "EUR" -> "€"
            "GBP" -> "£"
            else -> currency
        }
    }
}
