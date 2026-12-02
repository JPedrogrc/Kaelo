package com.mobile.kaelo.domain

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import java.time.LocalDate
import java.time.ZoneId

/**
 * Dados de demonstração para apresentações: cinco hábitos com 60 dias de histórico realista.
 * - A sequência geral quebrou duas vezes (dias sem nenhum hábito) e foi recuperada: hoje está
 *   em 22 dias, o maior trecho até agora.
 * - Vários hábitos tiveram pausas de vários dias e voltaram ("elos recuperados").
 * - "Ler 20 páginas" está parado há 4 dias, para a retomada aparecer ao vivo.
 * - Hoje começa só com a água concluída, para marcar os outros durante a apresentação.
 */
object DemoData {
    private const val HISTORY_DAYS = 59L

    /** Dias em que nada foi feito: quebram a sequência geral, que depois é recuperada. */
    private val FULL_BREAK_DAYS = setOf(22L, 23L, 40L)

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
    private fun isDone(habitId: Long, daysAgo: Long): Boolean = daysAgo !in FULL_BREAK_DAYS && when (habitId) {
        // Parado há 4 dias (retomada ao vivo); pausas longas no passado e volta
        1L -> daysAgo >= 4 && daysAgo % 5 != 2L && daysAgo !in 18..21 && daysAgo !in 41..44
        // Muito consistente, já feito hoje
        2L -> daysAgo <= 14 || daysAgo % 4 != 0L
        // Uma semana de provas sem estudar, depois volta
        3L -> daysAgo >= 1 && daysAgo % 4 != 1L && daysAgo !in 30..36
        // Ficou duas semanas sem caminhar e voltou
        4L -> daysAgo >= 1 && daysAgo % 3 != 0L && daysAgo !in 45..52
        // Pausa curta e volta
        5L -> daysAgo >= 1 && daysAgo % 3 != 2L && daysAgo !in 10..13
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
