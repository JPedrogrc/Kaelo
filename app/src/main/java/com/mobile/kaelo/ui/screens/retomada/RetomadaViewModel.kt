package com.mobile.kaelo.ui.screens.retomada

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.ReturnPlan
import com.mobile.kaelo.domain.StreakRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class RetomadaUiState(
    val habit: HabitEntity? = null,
    val daysAway: Long? = null,
    val suggestedMinutes: Int = 5,
    val isScheduledToday: Boolean = false,
    val isDoneToday: Boolean = false,
    val recoveries: Int = 0
)

@HiltViewModel
class RetomadaViewModel @Inject constructor(
    private val repository: HabitRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(RetomadaUiState())
    val uiState = _uiState.asStateFlow()
    private var loadedId: Long? = null

    fun load(habitId: Long) {
        if (loadedId == habitId) return
        loadedId = habitId
        combine(repository.getAllHabits(), repository.getAllRecords()) { habits, allRecords ->
            val records = allRecords.filter { it.habitId == habitId }
            val habit = habits.firstOrNull { it.id == habitId } ?: return@combine RetomadaUiState()
            val today = LocalDate.now()
            val completed = HabitConsistencyRules.completedDates(records)
            val lastBeforeToday = completed.filter { it.isBefore(today) }.maxOrNull()
            RetomadaUiState(
                habit = habit,
                daysAway = lastBeforeToday?.let { ChronoUnit.DAYS.between(it, today) },
                suggestedMinutes = ReturnPlan.suggestedMinutes(habit.targetMinutes),
                isScheduledToday = habit.isActive && habit.isScheduledOn(today),
                isDoneToday = today in completed,
                recoveries = StreakRules.recoveries(
                    habits,
                    allRecords.groupBy { it.habitId }.mapValues { HabitConsistencyRules.completedDates(it.value) }
                )
            )
        }.onEach { _uiState.value = it }.launchIn(viewModelScope)
    }

    fun registerTodayStep() {
        val state = _uiState.value
        val habit = state.habit ?: return
        if (!state.isScheduledToday || state.isDoneToday) return
        viewModelScope.launch {
            repository.upsertHabitRecord(
                HabitRecordEntity(
                    habitId = habit.id,
                    date = LocalDate.now().toString(),
                    isCompleted = true,
                    isRetroactive = false
                )
            )
        }
    }
}
