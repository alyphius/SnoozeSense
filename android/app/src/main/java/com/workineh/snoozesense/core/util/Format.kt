package com.workineh.snoozesense.core.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatDuration(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    return when {
        h > 0 -> "${h}h ${m}m"
        m > 0 -> "${m}m"
        else -> "${s}s"
    }
}

fun formatClock(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
}

private val dateTimeFmt = DateTimeFormatter.ofPattern("EEE, d MMM · HH:mm")
private val timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss")
private val dateFmt = DateTimeFormatter.ofPattern("EEEE, d MMMM")

fun formatDateTime(millis: Long): String =
    dateTimeFmt.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

fun formatTimeOfDay(millis: Long): String =
    timeFmt.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

fun formatDate(millis: Long): String =
    dateFmt.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
