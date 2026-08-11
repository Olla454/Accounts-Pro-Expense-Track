package com.example.ui.screens.statistics

import org.junit.Assert.assertEquals
import org.junit.Test

class ChartUtilsTest {
    @Test
    fun testChartAxisScale() {
        val scale1 = calculateYAxisScale(63800) // Minor units, so 638.00
        assertEquals(80000L, scale1.max)
        assertEquals(20000L, scale1.tickInterval)
        assertEquals(listOf(0L, 20000L, 40000L, 60000L, 80000L), scale1.ticks)
        
        val scale2 = calculateYAxisScale(0) // Empty state
        assertEquals(500L, scale2.max)
        assertEquals(100L, scale2.tickInterval)
        
        val scale3 = calculateYAxisScale(4750000) // 47500.00
        assertEquals(5000000L, scale3.max)
        assertEquals(1000000L, scale3.tickInterval)
    }
}
