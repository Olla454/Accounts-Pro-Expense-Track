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
        
        // Large amounts (Indian grouping)
        assertEquals("৳30,000.00", MoneyFormatter.formatBdt(Money(3000000)))
        assertEquals("৳1,00,000.00", MoneyFormatter.formatBdt(Money(10000000))) // 1 Lakh
        assertEquals("৳1,23,45,678.90", MoneyFormatter.formatBdt(Money(1234567890))) // 1 Crore 23 Lakh...
        
        // Negative
        assertEquals("-৳1,250.50", MoneyFormatter.formatBdt(Money(-125050)))
    }

    @Test
    fun testDisplayConversion() {
        // 30,000 BDT
        val bdt = Money(3000000)
        // 1 BDT = 0.0085 USD
        val display = MoneyFormatter.formatDisplayConversion(bdt, 0.0085, "$")
        assertEquals("≈ $255.00", display)
    }
}
