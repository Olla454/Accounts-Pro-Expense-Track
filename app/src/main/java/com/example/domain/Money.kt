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
    }
}
