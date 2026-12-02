package com.mobile.kaelo

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.domain.ReturnPlan
import com.mobile.kaelo.domain.StreakRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StreakRulesTest {
    // 2026-12-02 é uma quarta-feira
    private val today = LocalDate.of(2026, 12, 2)
    private fun habit(id: Long, days: String = "1,2,3,4,5,6,7", target: Int? = null) =
        HabitEntity(id = id, name = "H$id", iconName = "book", colorHex = "#43A047",
            createdAt = today.minusDays(60).toString(), frequencyDays = days, targetMinutes = target)
    private fun d(vararg offsets: Long) = offsets.map { today.minusDays(it) }.toSet()

    @Test fun umHabitoPorDiaJaMantemASequencia() {
        val habits = listOf(habit(1), habit(2))
        val linked = StreakRules.linkedDays(habits, mapOf(1L to d(1, 3), 2L to d(2)))
        assertEquals(3, StreakRules.current(habits, linked, today))
    }

    @Test fun diaSemHabitoProgramadoNaoQuebra() {
        // Só seg/qua: hoje (qua) aberto, seg concluída, qua passada concluída
        val habits = listOf(habit(1, "1,3"))
        val linked = StreakRules.linkedDays(habits, mapOf(1L to d(2, 7)))
        assertEquals(2, StreakRules.current(habits, linked, today))
    }

    @Test fun melhorSequencia() {
        val habits = listOf(habit(1))
        val linked = StreakRules.linkedDays(habits, mapOf(1L to d(0, 10, 11, 12, 13)))
        assertEquals(4, StreakRules.best(habits, linked, today))
    }

    @Test fun elosRecuperadosContaVoltasDepoisDePausa() {
        val habits = listOf(habit(1))
        // Pausa de 4 dias (entre 10 e 5 dias atrás) e depois volta; falhas de 1 dia não contam
        val completed = mapOf(1L to d(0, 2, 5, 10, 11, 13))
        assertEquals(1, StreakRules.recoveries(habits, completed))
    }

    @Test fun demonstracaoTemRetomadaEElosRecuperados() {
        val habits = com.mobile.kaelo.domain.DemoData.habits(today)
        val records = com.mobile.kaelo.domain.DemoData.records(today)
        val completed = records.groupBy { it.habitId }
            .mapValues { com.mobile.kaelo.domain.HabitConsistencyRules.completedDates(it.value) }
        val suggestion = ReturnPlan.findSuggestion(habits, completed, today)
        assertEquals(1L, suggestion?.habit?.id)
        assertEquals(4L, suggestion?.daysAway)
        val linked = StreakRules.linkedDays(habits, completed)
        assert(StreakRules.recoveries(habits, completed) >= 4)
        // Sequência quebrou nos dias 22-23 e foi recuperada: hoje são 22 dias, o maior trecho
        assertEquals(22, StreakRules.current(habits, linked, today))
        assertEquals(22, StreakRules.best(habits, linked, today))
    }

    @Test fun proximoMarco() {
        assertEquals(3, StreakRules.nextMilestone(0))
        assertEquals(7, StreakRules.nextMilestone(3))
        assertEquals(100, StreakRules.nextMilestone(60))
    }

    @Test fun retomadaPorHabitoMesmoComOutroHabitoEmDia() {
        val habits = listOf(habit(1, target = 20), habit(2))
        val suggestion = ReturnPlan.findSuggestion(habits, mapOf(1L to d(4, 5), 2L to d(0, 1)), today)
        assertEquals(1L, suggestion?.habit?.id)
        assertEquals(4L, suggestion?.daysAway)
        assertEquals(10, suggestion?.suggestedMinutes)
    }

    @Test fun semRetomadaSeAPausaECurta() =
        assertNull(ReturnPlan.findSuggestion(listOf(habit(1)), mapOf(1L to d(2)), today))
}
