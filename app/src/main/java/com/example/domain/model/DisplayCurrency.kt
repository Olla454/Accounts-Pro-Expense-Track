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
        val SUPPORTED_CURRENCIES = listOf(
            DisplayCurrency("BDT", "Bangladeshi Taka", "৳", 1.0, 2, "1 BDT = 1.0 BDT"),
            DisplayCurrency("USD", "US Dollar", "$", 1.0 / 120.0, 2, "1 USD = 120.0 BDT"),
            DisplayCurrency("EUR", "Euro", "€", 1.0 / 130.0, 2, "1 EUR = 130.0 BDT"),
            DisplayCurrency("GBP", "British Pound", "£", 1.0 / 150.0, 2, "1 GBP = 150.0 BDT"),
            DisplayCurrency("INR", "Indian Rupee", "₹", 1.0 / 1.4, 2, "1 INR = 1.4 BDT"),
            DisplayCurrency("PKR", "Pakistani Rupee", "₨", 2.4, 2, "1 PKR = 0.42 BDT"),
            DisplayCurrency("CNY", "Chinese Yuan", "¥", 1.0 / 16.0, 2, "1 CNY = 16.0 BDT"),
            DisplayCurrency("JPY", "Japanese Yen", "¥", 1.3, 0, "1 JPY = 0.77 BDT")
        )

        val DEFAULT = SUPPORTED_CURRENCIES.first()

        fun fromCode(code: String): DisplayCurrency {
            return SUPPORTED_CURRENCIES.find { it.code.equals(code, ignoreCase = true) } ?: DEFAULT
        }
    }
}
