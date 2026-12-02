package com.mobile.kaelo

import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class HabitConsistencyRulesTest {
    private fun record(date: LocalDate, retroactive: Boolean = false, habitId: Long = 1) =
        HabitRecordEntity(habitId, date.toString(), true, retroactive)

    @Test
    fun currentStreakCountsOneHabitAndIncludesYesterdayWhenTodayIsUnfinished() {
        val today = LocalDate.of(2026, 12, 2)
        val records = listOf(record(today.minusDays(1)), record(today.minusDays(2)))

        assertEquals(2, HabitConsistencyRules.currentStreak(records, today))
    }

    @Test
    fun retroactiveRecordsDoNotExtendStreak() {
        val today = LocalDate.of(2026, 12, 2)
        val records = listOf(record(today.minusDays(1), retroactive = true))

        assertEquals(0, HabitConsistencyRules.currentStreak(records, today))
    }

    @Test
    fun returnPromptRequiresRecentHistoryAndThreeQuietDays() {
        val today = LocalDate.of(2026, 12, 2)
        val records = listOf(record(today.minusDays(4)))

        assertTrue(HabitConsistencyRules.shouldOfferReturn(records, setOf(1L), today))
        assertFalse(HabitConsistencyRules.shouldOfferReturn(records, emptySet(), today))
        assertFalse(
            HabitConsistencyRules.shouldOfferReturn(
                records + record(today.minusDays(2)), setOf(1L), today
            )
        )
    }

    @Test
    fun longestMonthlyStreakUsesValidCheckIns() {
        val today = LocalDate.of(2026, 12, 2)
        val records = listOf(
            record(today),
            record(today.minusDays(1)),
            record(today.minusDays(3), retroactive = true)
        )

        assertEquals(2, HabitConsistencyRules.longestStreak(records, YearMonth.of(2026, 12), today))
    }
}
