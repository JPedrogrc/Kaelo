package com.mobile.kaelo

import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HabitStreakTest {
    // 2026-12-02 é uma quarta-feira
    private val today = LocalDate.of(2026, 12, 2)
    private fun habit(days: String = "1,2,3,4,5,6,7") =
        HabitEntity(id = 1, name = "Leitura", iconName = "book", colorHex = "#43A047",
            createdAt = today.minusDays(60).toString(), frequencyDays = days)
    private fun dates(vararg offsets: Long) = offsets.map { today.minusDays(it) }.toSet()

    @Test fun hojeEmAbertoNaoQuebraSequencia() =
        assertEquals(2, HabitConsistencyRules.habitCurrentStreak(habit(), dates(1, 2), today))

    @Test fun hojeConcluidoConta() =
        assertEquals(3, HabitConsistencyRules.habitCurrentStreak(habit(), dates(0, 1, 2), today))

    @Test fun diaProgramadoPerdidoQuebra() =
        assertEquals(1, HabitConsistencyRules.habitCurrentStreak(habit(), dates(1, 3), today))

    @Test fun diasForaDaAgendaNaoQuebram() {
        // Seg/Qua/Sex: hoje (qua) aberto, seg (2 dias atrás) e sex anterior (5 dias atrás) concluídos
        assertEquals(2, HabitConsistencyRules.habitCurrentStreak(habit("1,3,5"), dates(2, 5), today))
    }

    @Test fun melhorSequenciaGuardaOMaiorTrecho() =
        assertEquals(4, HabitConsistencyRules.habitBestStreak(habit(), dates(1, 2, 10, 11, 12, 13), today))
}
