package com.example.duitify.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.TimeZone

data class MonthDateRange(
    val startMillis: Long,
    val endMillis: Long
)

fun currentMonthRangeAt(
    timestamp: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): MonthDateRange {
    val calendar = Calendar.getInstance(timeZone).apply {
        timeInMillis = timestamp
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val startMillis = calendar.timeInMillis
    calendar.add(Calendar.MONTH, 1)
    calendar.add(Calendar.MILLISECOND, -1)

    return MonthDateRange(
        startMillis = startMillis,
        endMillis = calendar.timeInMillis
    )
}

fun localDayStartAt(
    timestamp: Long,
    timeZone: TimeZone = TimeZone.getDefault()
): Long {
    return Calendar.getInstance(timeZone).apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private fun nextLocalDayStartAt(
    timestamp: Long,
    timeZone: TimeZone
): Long {
    return Calendar.getInstance(timeZone).apply {
        timeInMillis = timestamp
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun localDayStartFlow(): Flow<Long> = flow {
    while (true) {
        val now = System.currentTimeMillis()
        val timeZone = TimeZone.getDefault()
        emit(localDayStartAt(now, timeZone))
        delay((nextLocalDayStartAt(now, timeZone) - now).coerceAtLeast(1L))
    }
}.distinctUntilChanged()

fun currentMonthRangeFlow(): Flow<MonthDateRange> =
    localDayStartFlow()
        .map { dayStart -> currentMonthRangeAt(dayStart) }
        .distinctUntilChanged()
