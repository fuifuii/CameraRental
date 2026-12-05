package com.example.camerarental

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Dates are stored as "yyyy-MM-dd" so they can be compared as plain text.
object DateUtils {

    private const val DB_FORMAT = "yyyy-MM-dd"
    private const val DISPLAY_FORMAT = "dd MMM yyyy"

    fun toDbFormat(year: Int, monthZeroBased: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day)

    fun todayDb(): String = SimpleDateFormat(DB_FORMAT, Locale.US).format(Date())

    // Timestamp text used for notifications, e.g. "20 Dec 2026, 14:30"
    fun nowText(): String =
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.ENGLISH).format(Date())

    // "2026-12-20" -> "20 Dec 2026"
    fun toDisplay(dbDate: String): String {
        return try {
            val d = SimpleDateFormat(DB_FORMAT, Locale.US).parse(dbDate)
            if (d == null) dbDate
            else SimpleDateFormat(DISPLAY_FORMAT, Locale.ENGLISH).format(d)
        } catch (e: ParseException) {
            dbDate
        }
    }

    fun addDays(dbDate: String, daysToAdd: Int): String {
        return try {
            val f = SimpleDateFormat(DB_FORMAT, Locale.US)
            val d = f.parse(dbDate) ?: return dbDate
            val c = Calendar.getInstance()
            c.time = d
            c.add(Calendar.DAY_OF_MONTH, daysToAdd)
            f.format(c.time)
        } catch (e: ParseException) {
            dbDate
        }
    }

    // Number of days from start to end. Example: 20 Dec -> 23 Dec = 3 days.
    // Returns 0 if a date is invalid.
    fun daysBetween(startDb: String, endDb: String): Int {
        return try {
            val f = SimpleDateFormat(DB_FORMAT, Locale.US)
            val s = f.parse(startDb) ?: return 0
            val e = f.parse(endDb) ?: return 0
            val diff = e.time - s.time
            Math.round(diff / (24.0 * 60 * 60 * 1000)).toInt()
        } catch (ex: ParseException) {
            0
        }
    }

    // Before start = Confirmed, start..end = Ongoing, after end = Completed
    fun computeStatus(startDb: String, endDb: String): String {
        val today = todayDb()
        return when {
            today < startDb -> Rental.STATUS_CONFIRMED
            today <= endDb -> Rental.STATUS_ONGOING
            else -> Rental.STATUS_COMPLETED
        }
    }
}