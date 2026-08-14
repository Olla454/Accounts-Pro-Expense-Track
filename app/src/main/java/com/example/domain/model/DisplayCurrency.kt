package com.example.domain.model

data class DisplayCurrency(
    val code: String,
    val name: String,
    val symbol: String,
    val rateToBdt: Double,
    val decimalDigits: Int,
    val rateDescription: String = ""
) {
    companion object {
        private data class CurrencyMeta(
            val code: String,
            val name: String,
            val symbol: String,
            val decimalDigits: Int,
            val defaultRate: Double
        )

        private val METADATA = listOf(
            CurrencyMeta("BDT", "Bangladeshi Taka", "৳", 2, 1.0),
            CurrencyMeta("USD", "US Dollar", "$", 2, 1.0 / 120.0),
            CurrencyMeta("EUR", "Euro", "€", 2, 1.0 / 130.0),
            CurrencyMeta("GBP", "British Pound", "£", 2, 1.0 / 150.0),
            CurrencyMeta("INR", "Indian Rupee", "₹", 2, 1.0 / 1.4),
            CurrencyMeta("PKR", "Pakistani Rupee", "₨", 2, 2.4),
            CurrencyMeta("CNY", "Chinese Yuan", "¥", 2, 1.0 / 16.0),
            CurrencyMeta("JPY", "Japanese Yen", "¥", 0, 1.3)
        )

        val SUPPORTED_CURRENCIES: List<DisplayCurrency> = buildCurrencies(emptyMap())

        val DEFAULT = SUPPORTED_CURRENCIES.first()

        fun buildCurrencies(liveRates: Map<String, Double>): List<DisplayCurrency> {
            return METADATA.map { meta ->
                val rate = liveRates[meta.code] ?: meta.defaultRate
                val desc = if (meta.code == "BDT") {
                    "1 BDT = 1.0 BDT"
                } else {
                    if (rate > 0) {
                        val bdtValue = 1.0 / rate
                        val numStr = String.format(java.util.Locale.US, "%.2f", bdtValue)
                        val parts = numStr.split(".")
                        val whole = com.example.domain.MoneyFormatter.formatThousands(parts[0])
                        val dec = if (parts.size > 1) "." + parts[1] else ""
                        val formattedBdt = "$whole$dec"
                        "1 ${meta.code} = $formattedBdt BDT"
                    } else {
                        ""
                    }
                }
                DisplayCurrency(
                    code = meta.code,
                    name = meta.name,
                    symbol = meta.symbol,
                    rateToBdt = rate,
                    decimalDigits = meta.decimalDigits,
                    rateDescription = desc
                )
            }
        }

        fun fromCode(code: String, liveRates: Map<String, Double> = emptyMap()): DisplayCurrency {
            val list = buildCurrencies(liveRates)
            return list.find { it.code.equals(code, ignoreCase = true) } ?: list.first()
        }
    }
}
