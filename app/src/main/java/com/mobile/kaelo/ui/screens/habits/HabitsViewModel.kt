package com.mobile.kaelo.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.domain.wasActiveOn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class WeekDayMark { DONE, MISSED, PENDING, OFF, FUTURE }

data class HabitRow(
    val habit: HabitEntity,
    val week: List<WeekDayMark>,
    val weekDates: List<LocalDate> = emptyList(),
    val scheduledToday: Boolean,
    val doneToday: Boolean,
    val rate30: Float?,
    val currentStreak: Int
)

data class HabitsUiState(
    val rows: List<HabitRow> = emptyList(),
    val weekStart: LocalDate = LocalDate.now()
)

@HiltViewModel
class HabitsViewModel @Inject constructor(private val repository: HabitRepository) : ViewModel() {

    val uiState: StateFlow<HabitsUiState> = combine(
        repository.getAllActiveHabits(),
        repository.getAllRecords()
    ) { habits, records -> buildState(habits, records, LocalDate.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HabitsUiState())

    private fun buildState(habits: List<HabitEntity>, records: List<HabitRecordEntity>, today: LocalDate): HabitsUiState {
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val completedByHabit = records.groupBy { it.habitId }.mapValues { HabitConsistencyRules.completedDates(it.value) }
        val rows = habits.map { habit ->
            val completed = completedByHabit[habit.id].orEmpty()
            fun scheduled(date: LocalDate) = habit.wasActiveOn(date) && habit.isScheduledOn(date)
            // Últimos 7 dias terminando hoje
            val week = (6L downTo 0L).map { offset ->
                val date = today.minusDays(offset)
                when {
                    date.isAfter(today) -> if (habit.isScheduledOn(date)) WeekDayMark.FUTURE else WeekDayMark.OFF
                    !scheduled(date) -> WeekDayMark.OFF
                    date in completed -> WeekDayMark.DONE
                    date == today -> WeekDayMark.PENDING
                    else -> WeekDayMark.MISSED
                }
            }
            val last30 = (29L downTo 0L).map { today.minusDays(it) }.filter { scheduled(it) && (it != today || it in completed) }
            HabitRow(
                habit = habit,
                week = week,
                weekDates = (6L downTo 0L).map { today.minusDays(it) },
                scheduledToday = scheduled(today),
                doneToday = today in completed,
                rate30 = if (last30.isEmpty()) null else last30.count { it in completed }.toFloat() / last30.size,
                currentStreak = HabitConsistencyRules.habitCurrentStreak(habit, completed, today)
            )
        }
        return HabitsUiState(rows, monday)
    }

    /** Só é possível marcar o dia de hoje, e apenas em hábitos programados para hoje. */
    fun toggleToday(row: HabitRow) {
        if (!row.scheduledToday) return
        viewModelScope.launch {
            repository.upsertHabitRecord(
                HabitRecordEntity(
                    habitId = row.habit.id,
                    date = LocalDate.now().toString(),
                    isCompleted = !row.doneToday,
                    isRetroactive = false
                )
            )
        }
    }
}
