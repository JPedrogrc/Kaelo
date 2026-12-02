package com.mobile.kaelo.ui.screens.progress

import com.mobile.kaelo.data.local.entity.HabitEntity
import java.time.LocalDate

data class ProgressUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val totalHabits: Int = 0,
    val completedHabitsCount: Int = 0,
    val completionRate: Float = 0f,
    val completedHabitsList: List<HabitEntity> = emptyList(),
    val last30Days: List<ConsistencyDay> = emptyList(),
    val habitSummaries: List<HabitConsistencySummary> = emptyList(),
    val overview: ProgressOverview = ProgressOverview(),
    val thisWeek: List<ConsistencyDay> = emptyList(),
    val previousWeek: List<ConsistencyDay> = emptyList()
)

data class ProgressOverview(
    val activeHabits: Int = 0,
    val completedToday: Int = 0,
    val scheduledToday: Int = 0,
    val averageStreak: Double = 0.0,
    val bestCurrentStreak: Int = 0
)

data class ConsistencyDay(
    val date: LocalDate,
    val completed: Int,
    val total: Int
) {
    val rate: Float? get() = if (total == 0) null else completed.toFloat() / total
}

data class HabitConsistencySummary(
    val habit: HabitEntity,
    val completed: Int,
    val scheduled: Int,
    val currentStreak: Int = 0
) {
    val rate: Float get() = if (scheduled == 0) 0f else completed.toFloat() / scheduled
}
