package com.example.studymate.util

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import com.example.studymate.R
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Helper functions for dates and times.
 * Dates are stored in the database as text in the format yyyy-MM-dd,
 * which sorts correctly as plain text (e.g. "2026-12-01" < "2026-12-15").
 */
object DateUtils {

    private const val DB_FORMAT = "yyyy-MM-dd"
    private const val MILLIS_PER_DAY = 86_400_000.0

    val DAYS = arrayOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    private fun dbFormat() = SimpleDateFormat(DB_FORMAT, Locale.US)

    /** Today as yyyy-MM-dd. */
    fun today(): String = dbFormat().format(Date())

    /** Builds yyyy-MM-dd. Note: [month] is 0-based, as returned by DatePicker/CalendarView. */
    fun format(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)

    /** The date [offset] days from today (used for the sample data). */
    fun daysFromToday(offset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offset)
        return dbFormat().format(cal.time)
    }

    fun parse(date: String): Date? = try {
        dbFormat().parse(date)
    } catch (e: ParseException) {
        null
    }

    /** Number of days from today until [date]. Negative = in the past, 0 = today. */
    fun daysUntil(date: String): Int {
        val target = parse(date) ?: return 0
        val todayDate = parse(today()) ?: return 0
        return Math.round((target.time - todayDate.time) / MILLIS_PER_DAY).toInt()
    }

    /** Human readable text such as "3 days left" or "Overdue by 2 day(s)". */
    fun remainingText(context: Context, days: Int): String = when {
        days < 0 -> context.getString(R.string.overdue_by_days, -days)
        days == 0 -> context.getString(R.string.due_today)
        days == 1 -> context.getString(R.string.due_tomorrow)
        else -> context.getString(R.string.days_left, days)
    }

    /** "2026-12-01" -> "1 Dec 2026" (in the phone's language). */
    fun displayDate(date: String): String {
        val parsed = parse(date) ?: return date
        return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(parsed)
    }

    /** Long format for the dashboard header, e.g. "Tuesday, 24 November 2026". */
    fun todayLong(): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())

    /** Opens a date picker dialog and returns the chosen date as yyyy-MM-dd. */
    fun showDatePicker(context: Context, current: String?, onPicked: (String) -> Unit) {
        val cal = Calendar.getInstance()
        current?.let { parse(it) }?.let { cal.time = it }
        DatePickerDialog(
            context,
            { _, year, month, day -> onPicked(format(year, month, day)) },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** Opens a 24-hour time picker and returns the chosen time as HH:mm. */
    fun showTimePicker(context: Context, current: String?, onPicked: (String) -> Unit) {
        var hour = 9
        var minute = 0
        if (current != null && current.length == 5 && current[2] == ':') {
            hour = current.substring(0, 2).toIntOrNull() ?: 9
            minute = current.substring(3, 5).toIntOrNull() ?: 0
        }
        TimePickerDialog(
            context,
            { _, h, m -> onPicked(String.format(Locale.US, "%02d:%02d", h, m)) },
            hour,
            minute,
            true
        ).show()
    }
}
