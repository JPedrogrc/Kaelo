package com.mobile.kaelo.ui.screens.habits

import kotlinx.coroutines.launch
import com.mobile.kaelo.data.notifications.ReminderScheduler
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.domain.wasActiveOn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

data class HabitDayStatus(val date: LocalDate, val isScheduled: Boolean, val isCompleted: Boolean, val isFuture: Boolean)

data class HabitDetailsUiState(
    val habit: HabitEntity? = null,
    val month: YearMonth = YearMonth.now(),
    val monthDays: List<HabitDayStatus> = emptyList(),
    val canGoPreviousMonth: Boolean = false,
    val canGoNextMonth: Boolean = false,
    val score: Float? = null,
    val completedLast30: Int = 0,
    val scheduledLast30: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val monthCompleted: Int = 0,
    val monthScheduled: Int = 0,
    val lastCompletedDate: LocalDate? = null
)

@HiltViewModel
class HabitDetailsViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    /** Apaga o hábito e todo o histórico dele. */
    fun deleteHabitPermanently(habitId: Long, onDone: () -> Unit) {
        viewModelScope.launch {
            reminderScheduler.cancelHabitReminder(habitId)
            repository.deleteHabit(habitId)
            onDone()
        }
    }

    private val _uiState = MutableStateFlow(HabitDetailsUiState())
    val uiState = _uiState.asStateFlow()
    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private var loadedId: Long? = null

    fun previousMonth() {
        if (_uiState.value.canGoPreviousMonth) selectedMonth.update { it.minusMonths(1) }
    }

    fun nextMonth() {
        if (_uiState.value.canGoNextMonth) selectedMonth.update { it.plusMonths(1) }
    }

    fun observeHabit(habitId: Long) {
        if (loadedId == habitId) return
        loadedId = habitId
        combine(
            repository.getAllHabits(),
            repository.getRecordsForHabit(habitId),
            selectedMonth
        ) { habits, records, month ->
            val habit = habits.firstOrNull { it.id == habitId } ?: return@combine HabitDetailsUiState()
            val today = LocalDate.now()
            val completed = HabitConsistencyRules.completedDates(records)
            fun scheduled(date: LocalDate) = habit.wasActiveOn(date) && habit.isScheduledOn(date)

            val monthDays = (1..month.lengthOfMonth()).map { day ->
                val date = month.atDay(day)
                val isFuture = date.isAfter(today)
                val isScheduled = !isFuture && scheduled(date)
                HabitDayStatus(date, isScheduled, isScheduled && date in completed, isFuture)
            }
            val last30 = (29L downTo 0L).map { today.minusDays(it) }.filter { scheduled(it) }
            // Hoje em aberto não penaliza o score
            val last30ForScore = last30.filter { it != today || it in completed }
            val done30 = last30ForScore.count { it in completed }
            val creationMonth = runCatching { YearMonth.from(LocalDate.parse(habit.createdAt)) }.getOrDefault(YearMonth.from(today))

            HabitDetailsUiState(
                habit = habit,
                month = month,
                monthDays = monthDays,
                canGoPreviousMonth = month.isAfter(creationMonth),
                canGoNextMonth = month.isBefore(YearMonth.from(today)),
                score = if (last30ForScore.isEmpty()) null else done30.toFloat() / last30ForScore.size,
                completedLast30 = done30,
                scheduledLast30 = last30ForScore.size,
                currentStreak = HabitConsistencyRules.habitCurrentStreak(habit, completed, today),
                bestStreak = HabitConsistencyRules.habitBestStreak(habit, completed, today),
                totalCompletions = completed.count { scheduled(it) },
                monthCompleted = monthDays.count { it.isCompleted },
                monthScheduled = monthDays.count { it.isScheduled && (it.date != today || it.isCompleted) },
                lastCompletedDate = completed.filter { !it.isAfter(today) && scheduled(it) }.maxOrNull()
            )
        }.onEach { _uiState.value = it }.launchIn(viewModelScope)
    }
}
