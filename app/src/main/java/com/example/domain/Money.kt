package com.example.domain

@JvmInline
value class Money(val minorUnits: Long) : Comparable<Money> {
    
    operator fun plus(other: Money): Money = Money(this.minorUnits + other.minorUnits)
    operator fun minus(other: Money): Money = Money(this.minorUnits - other.minorUnits)
    operator fun unaryMinus(): Money = Money(-this.minorUnits)

    val isZero: Boolean get() = minorUnits == 0L
    val isPositive: Boolean get() = minorUnits > 0L
    val isNegative: Boolean get() = minorUnits < 0L

    val absoluteValue: Money get() = if (isNegative) Money(-minorUnits) else this

    override fun compareTo(other: Money): Int = this.minorUnits.compareTo(other.minorUnits)

    companion object {
        val ZERO = Money(0L)
        fun fromMinorUnits(amount: Long): Money = Money(amount)
        fun fromMajorUnits(amount: Long): Money = Money(amount * 100L)

        fun parseFromInput(input: String): Long? {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return null
            
            val hasOnlyDigitsAndDot = trimmed.all { it.isDigit() || it == '.' }
            if (!hasOnlyDigitsAndDot) return null
            
            val parts = trimmed.split(".")
            if (parts.size > 2) return null
            
            val majorStr = parts[0]
            if (majorStr.isEmpty()) return null
            val major = majorStr.toLongOrNull() ?: return null
            
            val minor = if (parts.size == 1) {
                0L
            } else {
                val minorStr = parts[1]
                when (minorStr.length) {
                    0 -> 0L
                    1 -> (minorStr + "0").toLongOrNull() ?: return null
                    2 -> minorStr.toLongOrNull() ?: return null
                    else -> return null // reject more than two decimal digits
                }
            }
            
            val totalMinor = major * 100L + minor
            if (totalMinor <= 0L) return null // reject zero and negative values
            return totalMinor
        }
    }
}
