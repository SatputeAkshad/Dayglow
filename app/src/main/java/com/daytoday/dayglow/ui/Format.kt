package com.daytoday.dayglow.ui

import androidx.compose.ui.graphics.Color
import com.daytoday.dayglow.data.Priority
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormat = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())
private val headerFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())

fun epochDayOf(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

/** "Today", "Tomorrow", "Yesterday" or e.g. "Fri, 19 Dec". */
fun dayLabel(day: Long, today: Long): String = when (day - today) {
    0L -> "Today"
    1L -> "Tomorrow"
    -1L -> "Yesterday"
    else -> LocalDate.ofEpochDay(day).format(dayFormat)
}

fun headerDate(day: Long): String = LocalDate.ofEpochDay(day).format(headerFormat)

fun greeting(): String {
    val hour = java.time.LocalTime.now().hour
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

fun priorityLabel(p: Int): String = when (p) {
    Priority.HIGH -> "High"
    Priority.MEDIUM -> "Medium"
    Priority.LOW -> "Low"
    else -> "None"
}

fun priorityColor(p: Int): Color? = when (p) {
    Priority.HIGH -> Color(0xFFD9534F)
    Priority.MEDIUM -> Color(0xFFE8A33D)
    Priority.LOW -> Color(0xFF6B8FAE)
    else -> null
}
