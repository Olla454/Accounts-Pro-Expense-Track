package com.example.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyTest {
    @Test
    fun testMoneyCreationAndEquality() {
        val m1 = Money(100)
        val m2 = Money.fromMinorUnits(100)
        assertEquals(m1, m2)
    }

    @Test
    fun testMoneyArithmetic() {
        val m1 = Money(1000)
        val m2 = Money(500)
        
        assertEquals(Money(1500), m1 + m2)
        assertEquals(Money(500), m1 - m2)
        assertEquals(Money(-1000), -m1)
    }
    
    @Test
    fun testMoneyProperties() {
        val positive = Money(100)
        val negative = Money(-100)
        val zero = Money.ZERO
        
        assertTrue(positive.isPositive)
        assertFalse(positive.isNegative)
        assertFalse(positive.isZero)
        
        assertTrue(negative.isNegative)
        assertFalse(negative.isPositive)
        assertFalse(negative.isZero)
        
        assertTrue(zero.isZero)
        assertFalse(zero.isPositive)
        assertFalse(zero.isNegative)
        
        assertEquals(Money(100), negative.absoluteValue)
    }

    @Test
    fun testMoneyComparison() {
        val m1 = Money(100)
        val m2 = Money(200)
        
        assertTrue(m1 < m2)
        assertTrue(m2 > m1)
    }

    @Test
    fun testMoneyFormatting() {
        // Zero
        assertEquals("৳0.00", MoneyFormatter.formatBdt(Money.ZERO))
        assertEquals("0.00", MoneyFormatter.formatMinorUnits(0, includeSymbol = false))
        
        // Small amounts
        assertEquals("৳1.00", MoneyFormatter.formatBdt(Money(100)))
        assertEquals("৳10.50", MoneyFormatter.formatBdt(Money(1050)))
        
        // Specific requirement checks
        assertEquals("৳100.00", MoneyFormatter.formatBdt(Money(10000L)))
        assertEquals("৳100.50", MoneyFormatter.formatBdt(Money(10050L)))
        assertEquals("৳1,234.56", MoneyFormatter.formatBdt(Money(123456L)))

        // Large amounts (Indian grouping)
        assertEquals("৳30,000.00", MoneyFormatter.formatBdt(Money(3000000)))
        assertEquals("৳1,00,000.00", MoneyFormatter.formatBdt(Money(10000000))) // 1 Lakh
        assertEquals("৳1,23,45,678.90", MoneyFormatter.formatBdt(Money(1234567890))) // 1 Crore 23 Lakh...
        
        // Negative
        assertEquals("-৳1,250.50", MoneyFormatter.formatBdt(Money(-125050)))
    }

    @Test
    fun testMoneyParsingMatrix() {
        assertEquals(10000L, Money.parseFromInput("100"))
        assertEquals(10050L, Money.parseFromInput("100.5"))
        assertEquals(10050L, Money.parseFromInput("100.50"))
        assertEquals(1L, Money.parseFromInput("0.01"))
        assertEquals(123456L, Money.parseFromInput("1234.56"))
        
        assertEquals(null, Money.parseFromInput("0"))
        assertEquals(null, Money.parseFromInput("0.00"))
        assertEquals(null, Money.parseFromInput("-100"))
        assertEquals(null, Money.parseFromInput("abc"))
        assertEquals(null, Money.parseFromInput("100.123"))
    }

    @Test
    fun testDisplayConversion() {
        // 30,000 BDT
        val bdt = Money(3000000)
        // 1 BDT = 0.0085 USD
        val display = MoneyFormatter.formatDisplayConversion(bdt, 0.0085, "$")
        assertEquals("≈ $255.00", display)
    }

    @Test
    fun testUniversalDisplayCurrencyFormatting() {
        val bdtAmount = 12000L // 120.00 BDT
        
        // BDT formatting should preserve BDT style
        val bdtCurrency = com.example.domain.model.DisplayCurrency.fromCode("BDT")
        assertEquals("৳120.00", MoneyFormatter.formatDisplay(bdtAmount, bdtCurrency, includeSymbol = true))
        
        // USD formatting with rate 1/120.0 should be exactly $1.00
        val usdCurrency = com.example.domain.model.DisplayCurrency.fromCode("USD")
        assertEquals("$1.00", MoneyFormatter.formatDisplay(bdtAmount, usdCurrency, includeSymbol = true))
        
        // JPY formatting with rate 1.3 should be ¥156 (0 decimal digits)
        val jpyCurrency = com.example.domain.model.DisplayCurrency.fromCode("JPY")
        assertEquals("¥156", MoneyFormatter.formatDisplay(bdtAmount, jpyCurrency, includeSymbol = true))
    }
}
