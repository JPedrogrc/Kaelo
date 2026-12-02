package com.mobile.kaelo.ui.screens.home

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.ReturnPlan
import com.mobile.kaelo.domain.StreakRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.domain.wasActiveOn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val preferences: ThemePreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init { loadHomeData() }

    fun selectDate(date: LocalDate) {
        if (!date.isAfter(LocalDate.now())) _uiState.update { it.copy(selectedDate = date) }
    }

    private fun loadHomeData() {
        val today = LocalDate.now()
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        // Faixa de datas da tela Hoje: 14 dias para trás e 7 para frente
        val weekDates = (-14..7).map { today.plusDays(it.toLong()) }

        viewModelScope.launch {
            combine(
                repository.getAllHabits(),
                repository.getAllRecords(),
                _uiState.map { it.selectedDate }.distinctUntilChanged(),
                preferences.returnDismissedOn,
                preferences.userName
            ) { allHabits, allRecords, selectedDate, dismissedOn, userName ->
                val currentDate = LocalDate.now()
                val visibleHabits = allHabits.filter { it.wasActiveOn(selectedDate) && it.isScheduledOn(selectedDate) }
                val completedIds = allRecords.asSequence()
                    .filter { it.date == selectedDate.toString() && it.isCompleted && !it.isRetroactive }
                    .map { it.habitId }
                    .toSet()
                val habitsById = allHabits.associateBy { it.id }
                val validRecords = allRecords.filter { record ->
                    val habit = habitsById[record.habitId] ?: return@filter false
                    val date = runCatching { LocalDate.parse(record.date) }.getOrNull() ?: return@filter false
                    record.isCompleted && !record.isRetroactive && habit.wasActiveOn(date) && habit.isScheduledOn(date)
                }
                val weekSummary = weekDates.map { date ->
                    val scheduled = allHabits.filter { it.wasActiveOn(date) && it.isScheduledOn(date) }
                    val ids = scheduled.mapTo(mutableSetOf()) { it.id }
                    WeekDaySummary(
                        date,
                        validRecords.count { it.habitId in ids && it.date == date.toString() },
                        scheduled.size
                    )
                }
                val activeDays = validRecords.asSequence()
                    .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
                    .filter { !it.isAfter(currentDate) && !it.isBefore(currentDate.minusDays(6)) }
                    .toSet().size
                val completedByHabit = allRecords.groupBy { it.habitId }
                    .mapValues { HabitConsistencyRules.completedDates(it.value) }
                val linked = StreakRules.linkedDays(allHabits, completedByHabit)
                val hasReturn = dismissedOn != currentDate.toString() &&
                    ReturnPlan.findSuggestion(allHabits, completedByHabit, currentDate) != null

                HomeUiState(
                    isLoading = false,
                    habits = visibleHabits,
                    weekDays = weekSummary,
                    selectedDate = selectedDate,
                    activeDaysThisWeek = activeDays,
                    completedHabitIds = completedIds,
                    streak = StreakRules.current(allHabits, linked, currentDate),
                    todayLinked = currentDate in linked,
                    hasReturnBadge = hasReturn,
                    hasAnyActiveHabits = allHabits.any { it.isActive },
                    userName = userName
                )
            }.collect { _uiState.value = it }
        }
    }

    fun onToggleHabit(habitId: Long, isCompleted: Boolean) {
        val today = LocalDate.now()
        val selected = _uiState.value.selectedDate
        val habit = _uiState.value.habits.firstOrNull { it.id == habitId } ?: return
        if (selected != today || !habit.isScheduledOn(today)) return
        viewModelScope.launch {
            repository.upsertHabitRecord(
                HabitRecordEntity(habitId = habitId, date = today.toString(), isCompleted = isCompleted, isRetroactive = false)
            )
        }
    }
}
