package com.mobile.kaelo.ui.screens.streak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.ReturnPlan
import com.mobile.kaelo.domain.ReturnSuggestion
import com.mobile.kaelo.domain.StreakRules
import com.mobile.kaelo.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class StreakUiState(
    val current: Int = 0,
    val best: Int = 0,
    val todayLinked: Boolean = false,
    val hasHabits: Boolean = false,
    val month: YearMonth = YearMonth.now(),
    val linkedDays: Set<LocalDate> = emptySet(),
    val canGoPreviousMonth: Boolean = false,
    val canGoNextMonth: Boolean = false,
    val nextMilestone: Int = 3,
    val returnSuggestion: ReturnSuggestion? = null,
    val recoveries: Int = 0
)

@HiltViewModel
class StreakViewModel @Inject constructor(
    repository: HabitRepository,
    private val preferences: ThemePreferences
) : ViewModel() {
    private val month = MutableStateFlow(YearMonth.now())

    val uiState: StateFlow<StreakUiState> = combine(
        repository.getAllHabits(),
        repository.getAllRecords(),
        month
    ) { habits, records, selectedMonth ->
        val today = LocalDate.now()
        val completedByHabit = records.groupBy { it.habitId }.mapValues { HabitConsistencyRules.completedDates(it.value) }
        val linked = StreakRules.linkedDays(habits, completedByHabit)
        val current = StreakRules.current(habits, linked, today)
        val firstMonth = habits.mapNotNull { runCatching { YearMonth.from(LocalDate.parse(it.createdAt)) }.getOrNull() }.minOrNull()
            ?: YearMonth.from(today)
        StreakUiState(
            current = current,
            best = StreakRules.best(habits, linked, today),
            todayLinked = today in linked,
            hasHabits = habits.any { it.isActive },
            month = selectedMonth,
            linkedDays = linked,
            canGoPreviousMonth = selectedMonth.isAfter(firstMonth),
            canGoNextMonth = selectedMonth.isBefore(YearMonth.from(today)),
            nextMilestone = StreakRules.nextMilestone(current),
            returnSuggestion = ReturnPlan.findSuggestion(habits, completedByHabit, today),
            recoveries = StreakRules.recoveries(habits, completedByHabit)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StreakUiState())

    init {
        // Abrir a tela de sequência marca a retomada de hoje como vista (some o aviso no botão)
        viewModelScope.launch { preferences.dismissReturnFor(LocalDate.now().toString()) }
    }

    fun previousMonth() {
        if (uiState.value.canGoPreviousMonth) month.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        if (uiState.value.canGoNextMonth) month.update { it.plusMonths(1) }
    }
}
