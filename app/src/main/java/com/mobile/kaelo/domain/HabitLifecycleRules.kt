package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import java.time.LocalDate

fun HabitEntity.wasActiveOn(date: LocalDate): Boolean {
    val creationDate = runCatching { LocalDate.parse(createdAt) }.getOrNull() ?: return false
    if (date.isBefore(creationDate)) return false

    val archiveDate = archivedAt?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    return when {
        archivedAt == null -> isActive
        archiveDate == null -> false
        else -> !date.isAfter(archiveDate)
    }
}

fun HabitEntity.isScheduledOn(date: LocalDate): Boolean =
    frequencyDays.split(',').mapNotNull(String::toIntOrNull).contains(date.dayOfWeek.value)
