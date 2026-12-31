package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val isoFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormat get() = SimpleDateFormat("yyyy-MM", Locale.US)
    private val displayDateFormat get() = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ar"))
    private val displayShortFormat get() = SimpleDateFormat("d MMM", Locale.forLanguageTag("ar"))
    private val displayMonthFormat get() = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("ar"))

    fun todayIso(): String = isoFormat.format(Date())

    fun currentMonthIso(): String = monthFormat.format(Date())

    fun formatArabicDate(iso: String): String {
        val date = runCatching { isoFormat.parse(iso) }.getOrNull() ?: return iso
        return displayDateFormat.format(date)
    }

    fun formatArabicShort(iso: String): String {
        val date = runCatching { isoFormat.parse(iso) }.getOrNull() ?: return iso
        return displayShortFormat.format(date)
    }

    fun formatArabicMonth(monthIso: String): String {
        val date = runCatching { monthFormat.parse(monthIso) }.getOrNull() ?: return monthIso
        return displayMonthFormat.format(date)
    }

    fun shiftDays(iso: String, deltaDays: Int): String {
        val cal = Calendar.getInstance()
        cal.time = runCatching { isoFormat.parse(iso) }.getOrNull() ?: Date()
        cal.add(Calendar.DAY_OF_YEAR, deltaDays)
        return isoFormat.format(cal.time)
    }

    fun shiftMonths(monthIso: String, deltaMonths: Int): String {
        val cal = Calendar.getInstance()
        cal.time = runCatching { monthFormat.parse(monthIso) }.getOrNull() ?: Date()
        cal.add(Calendar.MONTH, deltaMonths)
        return monthFormat.format(cal.time)
    }

    fun weekStartIso(today: String = todayIso()): String = shiftDays(today, -6)

    fun toIsoFromMillis(millis: Long): String = isoFormat.format(Date(millis))
}
