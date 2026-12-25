package com.planificateur.app.ui

import com.planificateur.app.data.Status
import com.planificateur.app.data.StudyTask
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val shortFmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRANCE)
private val fullFmt = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE)

fun LocalDate.short(): String = format(shortFmt).replaceFirstChar { it.uppercase() }
fun LocalDate.full(): String = format(fullFmt).replaceFirstChar { it.uppercase() }

fun StudyTask.isOverdue(today: LocalDate = LocalDate.now()): Boolean =
    status != Status.DONE && dueDate.isBefore(today)

fun Int.asDuration(): String = when {
    this < 60 -> "$this min"
    this % 60 == 0 -> "${this / 60} h"
    else -> "${this / 60} h ${this % 60}"
}

fun LocalDate.toPickerMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
fun Long.fromPickerMillis(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
