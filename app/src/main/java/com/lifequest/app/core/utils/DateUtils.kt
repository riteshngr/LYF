package com.lifequest.app.core.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object DateUtils {
    private val zone: ZoneId get() = ZoneId.systemDefault()

    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d")
    private val fullDateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, h:mm a")
    private val dayOfWeekShortFormatter = DateTimeFormatter.ofPattern("EEE")

    fun today(): LocalDate = LocalDate.now(zone)

    fun todayEpochDay(): Long = today().toEpochDay()

    fun nowMillis(): Long = System.currentTimeMillis()

    fun epochMillisToLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun localDateToEpochMillis(date: LocalDate): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun startOfDayMillis(date: LocalDate = today()): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDayMillis(date: LocalDate = today()): Long =
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L

    fun isSameDay(millisA: Long, millisB: Long): Boolean =
        epochMillisToLocalDate(millisA) == epochMillisToLocalDate(millisB)

    fun isToday(millis: Long): Boolean =
        epochMillisToLocalDate(millis) == today()

    fun isOverdue(dueDateMillis: Long?): Boolean {
        if (dueDateMillis == null) return false
        return epochMillisToLocalDate(dueDateMillis).isBefore(today())
    }

    fun formatShortDate(millis: Long): String =
        epochMillisToLocalDate(millis).format(shortDateFormatter)

    fun formatShortDate(date: LocalDate): String =
        date.format(shortDateFormatter)

    fun formatFullDate(date: LocalDate): String =
        date.format(fullDateFormatter)

    fun formatDateTime(millis: Long): String =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone).format(dateTimeFormatter)

    fun formatDayOfWeekShort(date: LocalDate): String =
        date.format(dayOfWeekShortFormatter)

    fun daysBetween(start: LocalDate, end: LocalDate): Long =
        ChronoUnit.DAYS.between(start, end)

    fun lastNDays(n: Int): List<LocalDate> {
        val t = today()
        return (n - 1 downTo 0).map { t.minusDays(it.toLong()) }
    }
}
