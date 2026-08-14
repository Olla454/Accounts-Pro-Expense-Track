package com.example.domain

import com.example.domain.model.DisplayCurrency

object MoneyFormatter {

    /**
     * Formats an integer string with standard thousands commas (e.g., 125000 -> 125,000).
     */
    fun formatThousands(numberStr: String): String {
        if (numberStr.isEmpty()) return "0"
        val isNegative = numberStr.startsWith("-")
        val cleanStr = if (isNegative) numberStr.substring(1) else numberStr
        val reversed = cleanStr.reversed()
        val chunked = reversed.chunked(3)
        val formatted = chunked.joinToString(",").reversed()
        return if (isNegative) "-$formatted" else formatted
    }

    /**
     * Formats the given amount in minor units as a standard BDT string (e.g. ৳2,400.00).
     */
    fun formatBdt(money: Money, includeSymbol: Boolean = true): String {
        return formatMinorUnits(money.minorUnits, includeSymbol, "৳")
    }

    fun formatMinorUnits(amount: Long, includeSymbol: Boolean = true, symbol: String = "৳"): String {
        val isNegative = amount < 0
        val absAmount = Math.abs(amount)
        val majorPart = absAmount / 100
        val minorPart = absAmount % 100

        val majorString = formatThousands(majorPart.toString())
        val minorString = minorPart.toString().padStart(2, '0')

        val sign = if (isNegative) "-" else ""
        val prefix = if (includeSymbol) symbol else ""

        return "$sign$prefix$majorString.$minorString"
    }

    /**
     * Centralized currency conversion and formatting path from raw BDT minor units.
     * Every financial UI component observes the selected display currency.
     */
    fun formatDisplay(bdtAmountMinor: Long, currency: DisplayCurrency, includeSymbol: Boolean = true): String {
        if (currency.code == "BDT") {
            return formatMinorUnits(bdtAmountMinor, includeSymbol, "৳")
        }

        val bdtMajor = bdtAmountMinor / 100.0
        val converted = bdtMajor * currency.rateToBdt
        
        return formatConvertedAmount(converted, currency, includeSymbol)
    }

    /**
     * Formats an already-converted decimal amount for a given display currency.
     */
    fun formatConvertedAmount(
        convertedAmount: Double,
        currency: DisplayCurrency,
        includeSymbol: Boolean = true
    ): String {
        val isNegative = convertedAmount < 0
        val absConverted = Math.abs(convertedAmount)
        
        val formattedNumber = if (currency.decimalDigits == 0) {
            String.format(java.util.Locale.US, "%.0f", absConverted)
        } else {
            String.format(java.util.Locale.US, "%.${currency.decimalDigits}f", absConverted)
        }
        
        val parts = formattedNumber.split(".")
        val wholePart = parts[0]
        val decimalPart = if (parts.size > 1) "." + parts[1] else ""
        
        val formattedWhole = formatThousands(wholePart)
        val sign = if (isNegative) "-" else ""
        val symbolPrefix = if (includeSymbol) currency.symbol else ""
        
        return "$sign$symbolPrefix$formattedWhole$decimalPart"
    }

    /**
     * Formats an already-converted amount stored in minor units of the target currency.
     */
    fun formatConvertedMinorUnits(
        convertedMinorUnits: Long,
        currency: DisplayCurrency,
        includeSymbol: Boolean = true
    ): String {
        val major = convertedMinorUnits / 100.0
        return formatConvertedAmount(major, currency, includeSymbol)
    }

    /**
     * Approximates display conversion. 
     * Returns a formatted string representing the approximate converted value.
     */
    fun formatDisplayConversion(
        bdtAmount: Money,
        exchangeRate: Double,
        currencySymbol: String,
        decimalDigits: Int = 2
    ): String {
        val bdtMajor = bdtAmount.minorUnits / 100.0
        val converted = bdtMajor * exchangeRate
        val isNegative = converted < 0
        val absConverted = Math.abs(converted)
        
        val formatted = if (decimalDigits == 0) {
            val whole = formatThousands(String.format(java.util.Locale.US, "%.0f", absConverted))
            "${if (isNegative) "-" else ""}$currencySymbol$whole"
        } else {
            val numStr = String.format(java.util.Locale.US, "%.${decimalDigits}f", absConverted)
            val parts = numStr.split(".")
            val whole = formatThousands(parts[0])
            val dec = if (parts.size > 1) "." + parts[1] else ""
            "${if (isNegative) "-" else ""}$currencySymbol$whole$dec"
        }
        return "≈ $formatted"
    }
}


