package com.example.domain.currency

import com.example.data.remote.ErApiResponse
import com.example.data.remote.ExchangeRateApiService
import com.example.data.repository.RetrofitExchangeRateProvider
import com.example.domain.MoneyFormatter
import com.example.domain.model.DisplayCurrency
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExchangeRateIntegrationTest {

    @Test
    fun `DisplayCurrency buildCurrencies uses live rates and calculates rate description`() {
        val liveRates = mapOf(
            "BDT" to 1.0,
            "USD" to 0.008115,
            "EUR" to 0.007036,
            "GBP" to 0.006008,
            "INR" to 0.773758,
            "PKR" to 2.254753,
            "CNY" to 0.054842,
            "JPY" to 1.292531
        )

        val currencies = DisplayCurrency.buildCurrencies(liveRates)
        val usd = currencies.find { it.code == "USD" }!!
        val eur = currencies.find { it.code == "EUR" }!!
        val bdt = currencies.find { it.code == "BDT" }!!

        assertEquals(0.008115, usd.rateToBdt, 0.000001)
        assertEquals("1 USD = 123.23 BDT", usd.rateDescription)
        assertEquals("1 BDT = 1.0 BDT", bdt.rateDescription)
        assertEquals(0.007036, eur.rateToBdt, 0.000001)
        assertEquals("1 EUR = 142.13 BDT", eur.rateDescription)
    }

    @Test
    fun `RetrofitExchangeRateProvider parses success API response`() = runTest {
        val fakeApiService = object : ExchangeRateApiService {
            override suspend fun getLatestRates(base: String): ErApiResponse {
                return ErApiResponse(
                    result = "success",
                    provider = "https://www.exchangerate-api.com",
                    timeLastUpdateUnix = 1786579351L,
                    timeNextUpdateUnix = 1786667181L,
                    baseCode = "BDT",
                    rates = mapOf("BDT" to 1.0, "USD" to 0.008115)
                )
            }
        }

        val provider = RetrofitExchangeRateProvider(fakeApiService)
        val result = provider.fetchRates("BDT")

        assertTrue(result.isSuccess)
        val snapshot = result.getOrNull()!!
        assertEquals("BDT", snapshot.baseCurrency)
        assertEquals("https://www.exchangerate-api.com", snapshot.provider)
        assertEquals(0.008115, snapshot.rates["USD"]!!, 0.000001)
    }

    @Test
    fun `MoneyFormatter formatDisplay correctly converts BDT minor units to target currencies`() {
        val bdtAmountMinor = 1232300L // 12,323 BDT
        val usdCurrency = DisplayCurrency("USD", "US Dollar", "$", 0.008115, 2, "1 USD = 123.23 BDT")

        val formattedUsd = MoneyFormatter.formatDisplay(bdtAmountMinor, usdCurrency, includeSymbol = true)
        // 12323 * 0.008115 = 100.001155 => $100.00
        assertEquals("$100.00", formattedUsd)

        val jpyCurrency = DisplayCurrency("JPY", "Japanese Yen", "¥", 1.292531, 0, "1 JPY = 0.77 BDT")
        val formattedJpy = MoneyFormatter.formatDisplay(bdtAmountMinor, jpyCurrency, includeSymbol = true)
        // 12323 * 1.292531 = 15927.86 => ¥15,928
        assertEquals("¥15,928", formattedJpy)
    }
}
