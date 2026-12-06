package com.example.edutask.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Semua konversi waktu memakai zona waktu perangkat. Nilai yang disimpan di
 * database selalu epoch millis.
 */
object DateTimeUtils {
    private fun dateFormatter() =
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())

    private fun timeFormatter() =
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

    fun now(): Long = System.currentTimeMillis()

    fun formatDeadline(millis: Long): String {
        val dateTime = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        return "${dateFormatter().format(dateTime)} • ${timeFormatter().format(dateTime)}"
    }

    fun formatDate(millis: Long): String =
        dateFormatter().format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

    fun formatTime(millis: Long): String =
        timeFormatter().format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

    fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    fun toLocalTime(millis: Long): LocalTime =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalTime()


    fun localDateToUtcMillis(millis: Long): Long =
        toLocalDate(millis)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    fun withDate(millis: Long, year: Int, month: Int, dayOfMonth: Int): Long {
        val time = toLocalTime(millis)
        return LocalDate.of(year, month, dayOfMonth)
            .atTime(time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun withTime(millis: Long, hour: Int, minute: Int): Long {
        val date = toLocalDate(millis)
        return date.atTime(hour, minute)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    fun nowPlusDays(days: Long): Long =
        LocalDate.now()
            .plusDays(days)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun startOfToday(): Long =
        LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

    fun endOfToday(): Long =
        LocalDate.now()
            .plusDays(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
}
