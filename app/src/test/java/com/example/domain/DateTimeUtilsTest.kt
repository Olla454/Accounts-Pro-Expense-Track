package com.example.domain

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DateTimeUtilsTest {

    private val LOCAL_ZONE = ZoneId.systemDefault()

    @Before
    fun setUp() {
        // Set fixed clock: 2024-01-15T12:30:00 Local Time
        // Which is Monday, Jan 15, 2024.
        val zdt = ZonedDateTime.of(2024, 1, 15, 12, 30, 0, 0, LOCAL_ZONE)
        DateTimeUtils.clockOverride = zdt.toInstant()
    }

    @After
    fun tearDown() {
        DateTimeUtils.clockOverride = null
    }

    @Test
    fun testStartOfDay() {
        val start = DateTimeUtils.startOfDay()
        val zdt = start.atZone(LOCAL_ZONE)
        
        assertEquals(2024, zdt.year)
        assertEquals(1, zdt.monthValue)
        assertEquals(15, zdt.dayOfMonth)
        assertEquals(0, zdt.hour)
        assertEquals(0, zdt.minute)
        assertEquals(0, zdt.second)
    }

    @Test
    fun testEndOfDay() {
        val end = DateTimeUtils.endOfDay()
        val zdt = end.atZone(LOCAL_ZONE)
        
        assertEquals(2024, zdt.year)
        assertEquals(1, zdt.monthValue)
        assertEquals(15, zdt.dayOfMonth)
        assertEquals(23, zdt.hour)
        assertEquals(59, zdt.minute)
        assertEquals(59, zdt.second)
        assertEquals(999, zdt.get(java.time.temporal.ChronoField.MILLI_OF_SECOND))
    }

    @Test
    fun testStartOfWeek() {
        // 2024-01-15 is a Monday. Monday start of week is Jan 15.
        val start = DateTimeUtils.startOfWeek()
        val zdt = start.atZone(LOCAL_ZONE)
        
        assertEquals(15, zdt.dayOfMonth)
        assertEquals(0, zdt.hour)
    }

    @Test
    fun testStartOfWeekSunday() {
        // Set clock to Sunday Jan 14. Start of ISO-8601 week is Monday Jan 8.
        val zdt = ZonedDateTime.of(2024, 1, 14, 12, 30, 0, 0, LOCAL_ZONE)
        DateTimeUtils.clockOverride = zdt.toInstant()
        
        val start = DateTimeUtils.startOfWeek()
        val startZdt = start.atZone(LOCAL_ZONE)
        
        assertEquals(8, startZdt.dayOfMonth)
        assertEquals(0, startZdt.hour)
    }

    @Test
    fun testEndOfWeek() {
        // 2024-01-15 is a Monday. End of week is Sunday Jan 21.
        val end = DateTimeUtils.endOfWeek()
        val zdt = end.atZone(LOCAL_ZONE)
        
        assertEquals(21, zdt.dayOfMonth)
        assertEquals(23, zdt.hour)
        assertEquals(59, zdt.minute)
    }

    @Test
    fun testStartOfMonth() {
        val start = DateTimeUtils.startOfMonth()
        val zdt = start.atZone(LOCAL_ZONE)
        
        assertEquals(1, zdt.dayOfMonth)
        assertEquals(0, zdt.hour)
    }

    @Test
    fun testEndOfMonth() {
        val end = DateTimeUtils.endOfMonth()
        val zdt = end.atZone(LOCAL_ZONE)
        
        assertEquals(31, zdt.dayOfMonth) // Jan has 31 days
        assertEquals(23, zdt.hour)
    }

    @Test
    fun testStartOfYear() {
        val start = DateTimeUtils.startOfYear()
        val zdt = start.atZone(LOCAL_ZONE)
        
        assertEquals(1, zdt.monthValue)
        assertEquals(1, zdt.dayOfMonth)
        assertEquals(0, zdt.hour)
    }

    @Test
    fun testEndOfYear() {
        val end = DateTimeUtils.endOfYear()
        val zdt = end.atZone(LOCAL_ZONE)
        
        assertEquals(12, zdt.monthValue)
        assertEquals(31, zdt.dayOfMonth)
        assertEquals(23, zdt.hour)
    }
}
