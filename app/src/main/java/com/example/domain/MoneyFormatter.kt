package com.example.domain

import com.example.domain.model.DisplayCurrency

object MoneyFormatter {

    /**
     * Formats the given amount in minor units as a standard BDT string.
     * Uses Indian numbering system (lakhs/crores) grouping, e.g. 12,34,567.89
     */
    fun formatBdt(money: Money, includeSymbol: Boolean = true): String {
        return formatMinorUnits(money.minorUnits, includeSymbol, "৳")
    }

    fun formatMinorUnits(amount: Long, includeSymbol: Boolean = true, symbol: String = "৳"): String {
        val isNegative = amount < 0
        val absAmount = Math.abs(amount)
        val majorPart = absAmount / 100
        val minorPart = absAmount % 100

        val majorString = formatMajorPart(majorPart)
        val minorString = minorPart.toString().padStart(2, '0')

        val sign = if (isNegative) "-" else ""
        val prefix = if (includeSymbol) "$symbol" else ""

        return "$sign$prefix$majorString.$minorString"
    }

    private fun formatMajorPart(major: Long): String {
        if (major == 0L) return "0"
        val str = major.toString()
        if (str.length <= 3) return str
        
        val lastThree = str.substring(str.length - 3)
        val remaining = str.substring(0, str.length - 3)
        
        val reversedRemaining = remaining.reversed()
        val chunkedRemaining = reversedRemaining.chunked(2)
        val formattedRemaining = chunkedRemaining.joinToString(",").reversed()
        
        return "$formattedRemaining,$lastThree"
    }
    
    private fun formatThousands(numberStr: String): String {
        val reversed = numberStr.reversed()
        val chunked = reversed.chunked(3)
        return chunked.joinToString(",").reversed()
    }

    /**
     * Centralized currency conversion and formatting path.
     * Every financial UI component observes the selected display currency.
     */
    fun formatDisplay(bdtAmountMinor: Long, currency: DisplayCurrency, includeSymbol: Boolean = true): String {
        if (currency.code == "BDT") {
            return formatMinorUnits(bdtAmountMinor, includeSymbol, "৳")
        }

        val bdtMajor = bdtAmountMinor / 100.0
        val converted = bdtMajor * currency.rateToBdt
        
        val isNegative = converted < 0
        val absConverted = Math.abs(converted)
        
        val formattedNumber = if (currency.decimalDigits == 0) {
            String.format("%.0f", absConverted)
        } else {
            String.format("%.${currency.decimalDigits}f", absConverted)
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
     * Approximates display conversion. 
     * Returns a formatted string representing the approximate converted value.
     */
    fun formatDisplayConversion(bdtAmount: Money, exchangeRate: Double, currencySymbol: String): String {
        val bdtMajor = bdtAmount.minorUnits / 100.0
        val converted = bdtMajor * exchangeRate
        return String.format("≈ $currencySymbol%.2f", converted)
    }
}

