package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import java.time.LocalDate
import java.time.ZoneId

/**
 * Dados de demonstração para apresentações: cinco hábitos com 35 dias de histórico realista,
 * pausas reais (para os "elos recuperados") e um hábito parado há 4 dias, para a retomada
 * aparecer. Hoje começa com apenas a água concluída, para a demonstração ao vivo.
 */
object DemoData {
    private const val HISTORY_DAYS = 34L

    fun habits(today: LocalDate): List<HabitEntity> {
        val created = today.minusDays(HISTORY_DAYS + 1).toString()
        return listOf(
            HabitEntity(1, "Ler 20 páginas", "book", "#1976D2", created, category = "Estudos",
                targetMinutes = 20, reminderTime = "21:00", description = "Um capítulo antes de dormir"),
            HabitEntity(2, "Beber 2L de água", "water", "#00897B", created, category = "Saúde"),
            HabitEntity(3, "Estudar ADS", "study", "#7E57C2", created, category = "Estudos",
                frequencyDays = "1,2,3,4,5", targetMinutes = 30),
            HabitEntity(4, "Caminhada", "walk", "#43A047", created, category = "Saúde",
                frequencyDays = "2,4,6", targetMinutes = 30),
            HabitEntity(5, "Meditar", "meditate", "#E0A526", created, category = "Bem-estar",
                targetMinutes = 10)
        )
    }

    /** Padrão determinístico de conclusões por hábito, em dias atrás (0 = hoje). */
    private fun isDone(habitId: Long, daysAgo: Long): Boolean = when (habitId) {
        1L -> daysAgo >= 4 && daysAgo % 5 != 2L && daysAgo !in 18..21  // parado há 4 dias; pausa e volta no passado
        2L -> daysAgo <= 14 || daysAgo % 4 != 0L                        // muito consistente, feito hoje
        3L -> daysAgo >= 1 && daysAgo % 4 != 1L
        4L -> daysAgo >= 1 && daysAgo % 3 != 0L
        5L -> daysAgo >= 1 && daysAgo % 3 != 2L && daysAgo !in 10..13  // pausa e volta no passado
        else -> false
    }

    fun records(today: LocalDate): List<HabitRecordEntity> {
        val habits = habits(today)
        return (0L..HISTORY_DAYS).flatMap { daysAgo ->
            val date = today.minusDays(daysAgo)
            habits.filter { it.isScheduledOn(date) && isDone(it.id, daysAgo) }.map { habit ->
                // Água e meditação de manhã (conquista "Clube das 9h"); o resto à noite
                val hour = if (habit.id == 2L || habit.id == 5L) 7 else 20
                HabitRecordEntity(
                    habitId = habit.id,
                    date = date.toString(),
                    isCompleted = true,
                    isRetroactive = false,
                    updatedAt = date.atTime(hour, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                )
            }
        }
    }
}
