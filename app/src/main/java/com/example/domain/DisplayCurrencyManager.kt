package com.example.domain

import com.example.domain.model.DisplayCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object DisplayCurrencyManager {
    private val _displayCurrency = MutableStateFlow("BDT")
    val displayCurrency: StateFlow<String> = _displayCurrency.asStateFlow()

    private val _currentCurrency = MutableStateFlow(DisplayCurrency.DEFAULT)
    val currentCurrency: StateFlow<DisplayCurrency> = _currentCurrency.asStateFlow()

    fun setDisplayCurrency(currency: String) {
        _displayCurrency.value = currency
        _currentCurrency.value = DisplayCurrency.fromCode(currency)
    }

    fun getExchangeRate(targetCurrency: String): Double {
        return DisplayCurrency.fromCode(targetCurrency).rateToBdt
    }

    fun getCurrencySymbol(targetCurrency: String): String {
        return DisplayCurrency.fromCode(targetCurrency).symbol
    }
}

