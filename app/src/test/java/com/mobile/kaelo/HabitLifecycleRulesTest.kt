package com.mobile.kaelo

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.domain.wasActiveOn
import com.mobile.kaelo.domain.isScheduledOn
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HabitLifecycleRulesTest {
    @Test
    fun archivedHabitRemainsPartOfHistoryThroughArchiveDate() {
        val habit = HabitEntity(
            id = 1,
            name = "Leitura",
            iconName = "book",
            colorHex = "#FFFFFF",
            createdAt = "2026-11-01",
            isActive = false,
            archivedAt = "2026-12-02"
        )

        assertFalse(habit.wasActiveOn(LocalDate.of(2026, 10, 31)))
        assertTrue(habit.wasActiveOn(LocalDate.of(2026, 12, 2)))
        assertFalse(habit.wasActiveOn(LocalDate.of(2026, 12, 3)))
    }

    @Test
    fun activeHabitHasNoArchiveBoundary() {
        val habit = HabitEntity(
            id = 2,
            name = "Caminhada",
            iconName = "walk",
            colorHex = "#FFFFFF",
            createdAt = "2026-11-01"
        )

        assertTrue(habit.wasActiveOn(LocalDate.of(2026, 12, 2)))
    }

    @Test
    fun inactiveLegacyHabitWithoutArchiveDateIsNotCountedAsActive() {
        val habit = HabitEntity(
            id = 3,
            name = "Hábito antigo",
            iconName = "book",
            colorHex = "#FFFFFF",
            createdAt = "2026-11-01",
            isActive = false
        )

        assertFalse(habit.wasActiveOn(LocalDate.of(2026, 12, 2)))
    }

    @Test
    fun selectedWeekdaysDefineWhenHabitIsScheduled() {
        val weekdaysOnly = HabitEntity(
            id = 4,
            name = "Estudo",
            iconName = "book",
            colorHex = "#FFFFFF",
            createdAt = "2026-11-01",
            frequencyDays = "1,2,3,4,5"
        )

        assertTrue(weekdaysOnly.isScheduledOn(LocalDate.of(2026, 11, 30))) // Monday
        assertFalse(weekdaysOnly.isScheduledOn(LocalDate.of(2026, 11, 29))) // Sunday
    }

    @Test
    fun existingHabitsDefaultToEveryDay() {
        val habit = HabitEntity(5, "Leitura", "book", "#FFFFFF", createdAt = "2026-11-01")
        assertTrue(habit.isScheduledOn(LocalDate.of(2026, 12, 5)))
        assertTrue(habit.isScheduledOn(LocalDate.of(2026, 12, 6)))
    }
}
