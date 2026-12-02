package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import java.time.LocalDate
import java.time.YearMonth

/** Rules based only on recorded, non-retroactive check-ins. */
object HabitConsistencyRules {
    fun completedDates(records: List<HabitRecordEntity>): Set<LocalDate> = records
        .asSequence()
        .filter { it.isCompleted && !it.isRetroactive }
        .mapNotNull { record -> runCatching { LocalDate.parse(record.date) }.getOrNull() }
        .toSet()

    /** Counts consecutive days with at least one valid check-in, allowing today to be unfinished. */
    fun currentStreak(records: List<HabitRecordEntity>, today: LocalDate): Int {
        val dates = completedDates(records)
        var date = if (today in dates) today else today.minusDays(1)
        var streak = 0
        while (date in dates) {
            streak++
            date = date.minusDays(1)
        }
        return streak
    }

    fun longestStreak(records: List<HabitRecordEntity>, month: YearMonth, today: LocalDate): Int {
        val dates = completedDates(records).filter { YearMonth.from(it) == month && !it.isAfter(today) }.toSet()
        var longest = 0
        var current = 0
        for (day in 1..month.lengthOfMonth()) {
            if (month.atDay(day) in dates) {
                current++
                longest = maxOf(longest, current)
            } else {
                current = 0
            }
        }
        return longest
    }

    /** Show a return prompt only after a recorded pause, never as an inferred diagnosis. */
    fun shouldOfferReturn(
        records: List<HabitRecordEntity>,
        activeHabitIds: Set<Long>,
        today: LocalDate
    ): Boolean {
        if (activeHabitIds.isEmpty()) return false
        val relevant = records.filter { it.habitId in activeHabitIds }
        val dates = completedDates(relevant)
        if (today in dates || today.minusDays(1) in dates || today.minusDays(2) in dates) return false
        return (3L..14L).any { today.minusDays(it) in dates }
    }

    /**
     * Sequência atual de um hábito contando apenas os dias programados.
     * Dias fora da agenda não quebram a sequência e o dia de hoje ainda pode estar em aberto.
     */
    fun habitCurrentStreak(habit: HabitEntity, completed: Set<LocalDate>, today: LocalDate): Int {
        var date = today
        if (habit.isScheduledOn(today) && today !in completed) date = today.minusDays(1)
        var streak = 0
        var guard = 0
        while (guard++ < MAX_DAYS && habit.wasActiveOn(date)) {
            if (habit.isScheduledOn(date)) {
                if (date in completed) streak++ else break
            }
            date = date.minusDays(1)
        }
        return streak
    }

    /** Maior sequência de dias programados concluídos desde a criação do hábito. */
    fun habitBestStreak(habit: HabitEntity, completed: Set<LocalDate>, today: LocalDate): Int {
        val start = runCatching { LocalDate.parse(habit.createdAt) }.getOrNull() ?: return 0
        var date = maxOf(start, today.minusDays(MAX_DAYS.toLong()))
        var best = 0
        var current = 0
        while (!date.isAfter(today)) {
            if (habit.wasActiveOn(date) && habit.isScheduledOn(date)) {
                if (date in completed) {
                    current++
                    best = maxOf(best, current)
                } else if (date != today) {
                    current = 0
                }
            }
            date = date.plusDays(1)
        }
        return best
    }

    private const val MAX_DAYS = 3660
}
