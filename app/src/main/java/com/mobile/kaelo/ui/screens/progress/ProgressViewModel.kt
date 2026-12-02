package com.mobile.kaelo.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.domain.wasActiveOn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadProgressData()
    }

    fun selectDate(date: LocalDate) {
        if (!date.isAfter(LocalDate.now())) _uiState.update { it.copy(selectedDate = date) }
    }

    private fun loadProgressData() {
        viewModelScope.launch {
            combine(
                repository.getAllHabits(),
                repository.getAllRecords(),
                _uiState.map { it.selectedDate }.distinctUntilChanged()
            ) { habits, records, selectedDate ->
                buildState(habits, records, selectedDate, LocalDate.now())
            }.collect { _uiState.value = it }
        }
    }

    private fun buildState(
        habits: List<HabitEntity>,
        records: List<HabitRecordEntity>,
        selectedDate: LocalDate,
        today: LocalDate
    ): ProgressUiState {
        // Apenas conclusões feitas no próprio dia contam (sem marcações retroativas)
        val completedByHabit: Map<Long, Set<LocalDate>> = records
            .groupBy { it.habitId }
            .mapValues { (_, list) -> HabitConsistencyRules.completedDates(list) }

        fun dayOf(date: LocalDate): ConsistencyDay {
            if (date.isAfter(today)) return ConsistencyDay(date, 0, 0)
            val scheduled = habits.filter { it.wasActiveOn(date) && it.isScheduledOn(date) }
            val done = scheduled.count { date in completedByHabit[it.id].orEmpty() }
            return ConsistencyDay(date, done, scheduled.size)
        }

        val selectedHabits = habits.filter { it.wasActiveOn(selectedDate) && it.isScheduledOn(selectedDate) }
        val completedSelected = selectedHabits.filter { selectedDate in completedByHabit[it.id].orEmpty() }

        val last30Days = (29L downTo 0L).map { dayOf(today.minusDays(it)) }
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val thisWeek = (0L..6L).map { dayOf(monday.plusDays(it)) }
        val previousWeek = (0L..6L).map { dayOf(monday.minusDays(7).plusDays(it)) }

        val activeHabits = habits.filter { it.isActive }
        val streaks = activeHabits.associate { habit ->
            habit.id to HabitConsistencyRules.habitCurrentStreak(habit, completedByHabit[habit.id].orEmpty(), today)
        }
        val todaySummary = dayOf(today)

        val habitSummaries = activeHabits.mapNotNull { habit ->
            val scheduledDays = last30Days.map { it.date }.filter { habit.wasActiveOn(it) && habit.isScheduledOn(it) }
            if (scheduledDays.isEmpty()) return@mapNotNull null
            val done = scheduledDays.count { it in completedByHabit[habit.id].orEmpty() }
            HabitConsistencySummary(habit, done, scheduledDays.size, streaks[habit.id] ?: 0)
        }.sortedByDescending { it.rate }

        return ProgressUiState(
            selectedDate = selectedDate,
            totalHabits = selectedHabits.size,
            completedHabitsCount = completedSelected.size,
            completionRate = if (selectedHabits.isEmpty()) 0f else completedSelected.size.toFloat() / selectedHabits.size,
            completedHabitsList = completedSelected,
            last30Days = last30Days,
            habitSummaries = habitSummaries,
            overview = ProgressOverview(
                activeHabits = activeHabits.size,
                completedToday = todaySummary.completed,
                scheduledToday = todaySummary.total,
                averageStreak = if (streaks.isEmpty()) 0.0 else streaks.values.average(),
                bestCurrentStreak = streaks.values.maxOrNull() ?: 0
            ),
            thisWeek = thisWeek,
            previousWeek = previousWeek
        )
    }
}
