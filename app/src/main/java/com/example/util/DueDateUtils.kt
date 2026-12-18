package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date status categories for visual due date badges.
 */
enum class DueDateStatus {
    OVERDUE,
    TODAY,
    UPCOMING,
}

/**
 * Timezone-safe helpers for task due dates compatible with minSdk 24.
 */
object DueDateUtils {

    fun startOfDayMillis(
        dayOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Converts a UTC midnight timestamp returned by Material 3 DatePicker
     * into the equivalent local midnight timestamp so the selected day never shifts.
     */
    fun utcDatePickerMillisToLocalStartOfDay(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val localCal = Calendar.getInstance().apply {
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0,
            )
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    /**
     * Converts a local midnight timestamp to UTC midnight for initializing Material 3 DatePicker.
     */
    fun localStartOfDayToUtcDatePickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply {
            timeInMillis = localMillis
        }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0,
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utcCal.timeInMillis
    }

    fun isSameLocalDay(millisA: Long, millisB: Long): Boolean {
        val a = Calendar.getInstance().apply { timeInMillis = millisA }
        val b = Calendar.getInstance().apply { timeInMillis = millisB }
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    fun statusFor(
        dueDateMillis: Long,
        isCompleted: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ): DueDateStatus {
        val todayStart = startOfDayMillis(dayOffset = 0, nowMillis = nowMillis)
        return when {
            isSameLocalDay(dueDateMillis, todayStart) -> DueDateStatus.TODAY
            !isCompleted && dueDateMillis < todayStart -> DueDateStatus.OVERDUE
            else -> DueDateStatus.UPCOMING
        }
    }

    fun formatShort(
        dueDateMillis: Long,
        todayLabel: String,
        tomorrowLabel: String,
        yesterdayLabel: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): String {
        val todayStart = startOfDayMillis(dayOffset = 0, nowMillis = nowMillis)
        val tomorrowStart = startOfDayMillis(dayOffset = 1, nowMillis = nowMillis)
        val yesterdayStart = startOfDayMillis(dayOffset = -1, nowMillis = nowMillis)

        return when {
            isSameLocalDay(dueDateMillis, todayStart) -> todayLabel
            isSameLocalDay(dueDateMillis, tomorrowStart) -> tomorrowLabel
            isSameLocalDay(dueDateMillis, yesterdayStart) -> yesterdayLabel
            else -> {
                val nowYear = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.YEAR)
                val dueYear = Calendar.getInstance().apply { timeInMillis = dueDateMillis }.get(Calendar.YEAR)
                val pattern = if (dueYear == nowYear) "MMM d" else "MMM d, yyyy"
                SimpleDateFormat(pattern, Locale.getDefault()).format(Date(dueDateMillis))
            }
        }
    }
}
