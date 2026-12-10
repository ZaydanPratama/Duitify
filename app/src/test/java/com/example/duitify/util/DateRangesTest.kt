package com.example.duitify.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DateRangesTest {
    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun leapFebruaryIncludesFebruary29AndExcludesMarch() {
        val timestamp = instant(2024, Calendar.FEBRUARY, 29, 12)

        val range = currentMonthRangeAt(timestamp, utc)

        assertEquals(instant(2024, Calendar.FEBRUARY, 1, 0), range.startMillis)
        assertEquals(
            instant(2024, Calendar.MARCH, 1, 0) - 1L,
            range.endMillis
        )
        assertTrue(timestamp in range.startMillis..range.endMillis)
    }

    @Test
    fun decemberRangeAndNextMonthCrossIntoNextYear() {
        val timestamp = instant(2024, Calendar.DECEMBER, 31, 23)

        val range = currentMonthRangeAt(timestamp, utc)

        assertEquals(instant(2024, Calendar.DECEMBER, 1, 0), range.startMillis)
        assertEquals(
            instant(2025, Calendar.JANUARY, 1, 0) - 1L,
            range.endMillis
        )
        assertTrue(timestamp in range.startMillis..range.endMillis)
    }

    private fun instant(
        year: Int,
        month: Int,
        day: Int,
        hour: Int
    ): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month, day, hour, 0, 0)
        }.timeInMillis
    }
}
