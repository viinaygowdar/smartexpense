package com.smartexpense.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Small collection of date helpers used across the app.
 */
object DateUtils {

    private val fullFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val csvFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val monthLabels = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun formatDate(millis: Long): String = fullFormat.format(Date(millis))

    fun formatCsvDate(millis: Long): String = csvFormat.format(Date(millis))

    fun shortMonthLabel(monthIndex: Int): String =
        monthLabels.getOrElse(monthIndex) { "" }

    /** Inclusive start/end millis for the given calendar month. */
    fun monthRange(year: Int, month: Int): Pair<Long, Long> {
        val start = Calendar.getInstance().apply {
            clear()
            set(year, month, 1, 0, 0, 0)
        }
        val end = (start.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
            add(Calendar.MILLISECOND, -1)
        }
        return start.timeInMillis to end.timeInMillis
    }

    fun currentMonthRange(): Pair<Long, Long> {
        val now = Calendar.getInstance()
        return monthRange(now.get(Calendar.YEAR), now.get(Calendar.MONTH))
    }
}
