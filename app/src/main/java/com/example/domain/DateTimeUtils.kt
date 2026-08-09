package com.example.domain

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object DateTimeUtils {
    private const val ZONE_DHAKA = "Asia/Dhaka"
    private val DHAKA_ZONE_ID = ZoneId.of(ZONE_DHAKA)
    
    // Allows overriding for tests
    var clockOverride: Instant? = null

    fun now(): Instant = clockOverride ?: Instant.now()
    
    fun currentDhakaTime(): ZonedDateTime = now().atZone(DHAKA_ZONE_ID)
    
    fun startOfDay(instant: Instant = now()): Instant {
        return instant.atZone(DHAKA_ZONE_ID).truncatedTo(ChronoUnit.DAYS).toInstant()
    }
    
    fun endOfDay(instant: Instant = now()): Instant {
        val startOfNextDay = startOfDay(instant).atZone(DHAKA_ZONE_ID).plusDays(1)
        return startOfNextDay.toInstant().minusMillis(1)
    }

    fun startOfWeek(instant: Instant = now()): Instant {
        val zdt = instant.atZone(DHAKA_ZONE_ID)
        val dayOfWeek = zdt.dayOfWeek.value // 1 (Monday) to 7 (Sunday)
        // If today is Sunday (7), we subtract 0 days.
        val daysToSubtract = if (dayOfWeek == 7) 0 else dayOfWeek
        return zdt.minusDays(daysToSubtract.toLong()).truncatedTo(ChronoUnit.DAYS).toInstant()
    }

    fun endOfWeek(instant: Instant = now()): Instant {
        val startOfNextWeek = startOfWeek(instant).atZone(DHAKA_ZONE_ID).plusWeeks(1)
        return startOfNextWeek.toInstant().minusMillis(1)
    }

    fun startOfMonth(instant: Instant = now()): Instant {
        val zdt = instant.atZone(DHAKA_ZONE_ID)
        return zdt.withDayOfMonth(1).truncatedTo(ChronoUnit.DAYS).toInstant()
    }

    fun endOfMonth(instant: Instant = now()): Instant {
        val startOfNextMonth = startOfMonth(instant).atZone(DHAKA_ZONE_ID).plusMonths(1)
        return startOfNextMonth.toInstant().minusMillis(1)
    }

    fun startOfYear(instant: Instant = now()): Instant {
        val zdt = instant.atZone(DHAKA_ZONE_ID)
        return zdt.withDayOfYear(1).truncatedTo(ChronoUnit.DAYS).toInstant()
    }

    fun endOfYear(instant: Instant = now()): Instant {
        val startOfNextYear = startOfYear(instant).atZone(DHAKA_ZONE_ID).plusYears(1)
        return startOfNextYear.toInstant().minusMillis(1)
    }

    fun getRelativeDateGroup(timestamp: Long): String {
        val instant = Instant.ofEpochMilli(timestamp)
        val todayStart = startOfDay()
        if (!instant.isBefore(todayStart)) return "Today"

        val yesterdayStart = todayStart.atZone(DHAKA_ZONE_ID).minusDays(1).toInstant()
        if (!instant.isBefore(yesterdayStart)) return "Yesterday"

        val weekStart = startOfWeek()
        if (!instant.isBefore(weekStart)) return "Earlier this week"

        return "Older"
    }

    fun formatDateTime(timestamp: Long): String {
        val zdt = Instant.ofEpochMilli(timestamp).atZone(DHAKA_ZONE_ID)
        val formatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
        return zdt.format(formatter)
    }
}
