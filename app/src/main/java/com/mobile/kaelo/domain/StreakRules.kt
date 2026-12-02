package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import java.time.LocalDate

/**
 * Sequência geral do Kaelo: dias seguidos em que a pessoa fechou pelo menos um elo
 * (concluiu ao menos um hábito programado). Dias sem nenhum hábito programado não quebram
 * a sequência, e o dia de hoje ainda em aberto também não.
 */
object StreakRules {
    private const val MAX_DAYS = 3660L

    /** Dias em que houve ao menos uma conclusão válida de hábito programado. */
    fun linkedDays(habits: List<HabitEntity>, completedByHabit: Map<Long, Set<LocalDate>>): Set<LocalDate> =
        habits.flatMap { habit ->
            completedByHabit[habit.id].orEmpty().filter { habit.wasActiveOn(it) && habit.isScheduledOn(it) }
        }.toSet()

    private fun hasScheduled(habits: List<HabitEntity>, date: LocalDate) =
        habits.any { it.wasActiveOn(date) && it.isScheduledOn(date) }

    fun current(habits: List<HabitEntity>, linked: Set<LocalDate>, today: LocalDate): Int {
        var date = if (today in linked) today else today.minusDays(1)
        val firstDay = firstDay(habits) ?: return 0
        var streak = 0
        while (!date.isBefore(firstDay) && date.isAfter(today.minusDays(MAX_DAYS))) {
            when {
                date in linked -> streak++
                hasScheduled(habits, date) -> return streak
            }
            date = date.minusDays(1)
        }
        return streak
    }

    fun best(habits: List<HabitEntity>, linked: Set<LocalDate>, today: LocalDate): Int {
        var date = maxOf(firstDay(habits) ?: return 0, today.minusDays(MAX_DAYS))
        var best = 0
        var current = 0
        while (!date.isAfter(today)) {
            when {
                date in linked -> { current++; best = maxOf(best, current) }
                date != today && hasScheduled(habits, date) -> current = 0
            }
            date = date.plusDays(1)
        }
        return best
    }

    /**
     * Elos recuperados: quantas vezes a pessoa voltou a um hábito depois de uma pausa real
     * (3 dias ou mais sem conclusão, com pelo menos 2 dias programados perdidos no meio).
     * É a métrica que mostra o que o Kaelo existe para provocar: a volta, não a perfeição.
     */
    fun recoveries(habits: List<HabitEntity>, completedByHabit: Map<Long, Set<LocalDate>>): Int =
        habits.sumOf { habit ->
            val dates = completedByHabit[habit.id].orEmpty()
                .filter { habit.wasActiveOn(it) && habit.isScheduledOn(it) }
                .sorted()
            dates.zipWithNext().count { (previous, next) ->
                val gapDays = java.time.temporal.ChronoUnit.DAYS.between(previous, next) - 1
                val missedScheduled = (1 until gapDays + 1).count { habit.isScheduledOn(previous.plusDays(it)) }
                gapDays >= 3 && missedScheduled >= 2
            }
        }

    /** Próximo marco a alcançar, para dar um objetivo curto em vez de uma cobrança. */
    fun nextMilestone(current: Int): Int = MILESTONES.firstOrNull { it > current } ?: ((current / 50) + 1) * 50

    val MILESTONES = listOf(3, 7, 14, 30, 50)

    private fun firstDay(habits: List<HabitEntity>): LocalDate? =
        habits.mapNotNull { runCatching { LocalDate.parse(it.createdAt) }.getOrNull() }.minOrNull()
}
