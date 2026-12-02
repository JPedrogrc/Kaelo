package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Sugestão de retomada: depois de uma pausa, o Kaelo propõe uma versão menor do hábito
 * em vez de cobrar a sequência perdida.
 */
data class ReturnSuggestion(
    val habit: HabitEntity,
    val daysAway: Long,
    val suggestedMinutes: Int
)

object ReturnPlan {
    /** Dias do plano de retomada com meta reduzida antes de voltar à meta normal. */
    const val EASY_DAYS = 3

    /**
     * Metade da meta, arredondada para múltiplos de 5 e nunca abaixo de 5 minutos.
     * Metas de até 5 minutos são mantidas. Sem meta definida, sugere 5 minutos.
     */
    fun suggestedMinutes(targetMinutes: Int?): Int {
        val target = targetMinutes?.takeIf { it > 0 } ?: return 5
        if (target <= 5) return target
        val half = (target / 2) / 5 * 5
        return half.coerceAtLeast(5)
    }

    /**
     * Escolhe um hábito para retomar: ativo, com conclusão entre 3 e 14 dias atrás e nenhuma
     * conclusão nos últimos 3 dias. Prefere hábitos programados para hoje e a pausa mais recente.
     */
    fun findSuggestion(
        habits: List<HabitEntity>,
        completedByHabit: Map<Long, Set<LocalDate>>,
        today: LocalDate
    ): ReturnSuggestion? = habits
        .filter { it.isActive }
        .mapNotNull { habit ->
            val dates = completedByHabit[habit.id].orEmpty().filter { !it.isAfter(today) }
            if (dates.any { ChronoUnit.DAYS.between(it, today) < 3 }) return@mapNotNull null
            val last = dates.filter { ChronoUnit.DAYS.between(it, today) in 3..14 }.maxOrNull() ?: return@mapNotNull null
            habit to last
        }
        .sortedWith(compareByDescending<Pair<HabitEntity, LocalDate>> { it.first.isScheduledOn(today) }.thenByDescending { it.second })
        .firstOrNull()
        ?.let { (habit, last) ->
            ReturnSuggestion(habit, ChronoUnit.DAYS.between(last, today), suggestedMinutes(habit.targetMinutes))
        }

    fun suggestionText(suggestion: ReturnSuggestion): String =
        "${suggestion.habit.name} por ${suggestion.suggestedMinutes} minutos."
}
