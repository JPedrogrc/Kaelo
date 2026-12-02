package com.mobile.kaelo.ui.screens.add_edit

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.data.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddEditHabitViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditHabitUiState())
    val uiState = _uiState.asStateFlow()

    private var currentHabitId: Long? = null
    private var loadedHabit: HabitEntity? = null

    fun loadHabit(habitId: Long?) {
        currentHabitId = habitId
        loadedHabit = null
        if (habitId == null) {
            _uiState.update { AddEditHabitUiState() }
            return
        }

        viewModelScope.launch {
            repository.getHabitById(habitId)?.let { habit ->
                loadedHabit = habit
                _uiState.update {
                    it.copy(
                        name = habit.name,
                        selectedIcon = habit.iconName,
                        selectedColor = habit.colorHex,
                        createdAt = habit.createdAt,
                        selectedDays = habit.frequencyDays.split(',').mapNotNull(String::toIntOrNull).toSet(),
                        category = habit.category,
                        reminderTime = habit.reminderTime,
                        targetMinutes = habit.targetMinutes?.toString().orEmpty(),
                        isDaily = habit.frequencyDays == "1,2,3,4,5,6,7",
                        description = habit.description.orEmpty()
                    )
                }
            }
        }
    }

    fun onNameChange(newName: String) {
        _uiState.update { it.copy(name = newName) }
    }

    fun onIconChange(icon: String) {
        _uiState.update { it.copy(selectedIcon = icon) }
    }

    fun onColorChange(color: String) {
        _uiState.update { it.copy(selectedColor = color) }
    }

    fun toggleDay(day: Int) {
        _uiState.update { current ->
            val days = current.selectedDays.toMutableSet()
            if (day in days) days.remove(day) else days.add(day)
            current.copy(selectedDays = days, isDaily = days == (1..7).toSet())
        }
    }

    fun setDaily() = _uiState.update { it.copy(isDaily = true, selectedDays = (1..7).toSet()) }

    fun setWeekly() = _uiState.update { current ->
        if (current.isDaily) current.copy(isDaily = false, selectedDays = (1..5).toSet())
        else current.copy(isDaily = false)
    }

    fun onCategoryChange(category: String) = _uiState.update { it.copy(category = category) }

    fun onReminderTimeChange(time: String?) = _uiState.update { it.copy(reminderTime = time) }

    fun onTargetMinutesChange(value: String) {
        if (value.all(Char::isDigit) && value.length <= 3) _uiState.update { it.copy(targetMinutes = value) }
    }

    fun onDescriptionChange(value: String) {
        if (value.length <= 120) _uiState.update { it.copy(description = value) }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun saveHabit(onSaveComplete: () -> Unit) {
        val currentState = _uiState.value
        if (currentState.name.isNotBlank()) {
            viewModelScope.launch {

                val creationDate = if (currentState.createdAt.isEmpty()) LocalDate.now().toString() else currentState.createdAt

                val base = loadedHabit ?: HabitEntity(name = "", iconName = "star", colorHex = "#43A047")
                // copy() preserva isActive/archivedAt do hábito carregado
                val habit = base.copy(
                    id = currentHabitId ?: 0,
                    name = currentState.name.trim(),
                    iconName = currentState.selectedIcon,
                    colorHex = currentState.selectedColor,
                    createdAt = creationDate,
                    frequencyDays = currentState.selectedDays.sorted().joinToString(","),
                    category = currentState.category,
                    reminderTime = currentState.reminderTime,
                    targetMinutes = currentState.targetMinutes.toIntOrNull()?.takeIf { it > 0 },
                    description = currentState.description.trim().ifBlank { null }
                )
                if (!habit.isActive) { onSaveComplete(); return@launch }
                val habitId = if (currentHabitId != null) {
                    repository.updateHabit(habit)
                    currentHabitId!!
                } else repository.insertHabit(habit)
                val reminderTime = currentState.reminderTime
                if (reminderTime == null) reminderScheduler.cancelHabitReminder(habitId)
                else reminderScheduler.scheduleHabitReminder(habitId, habit.name, reminderTime, habit.frequencyDays, habit.targetMinutes)
                onSaveComplete()
            }
        }
    }

    /** Apaga o hábito e todo o histórico dele. */
    fun deleteHabitPermanently(onDeleteComplete: () -> Unit) {
        val id = currentHabitId ?: return
        viewModelScope.launch {
            reminderScheduler.cancelHabitReminder(id)
            repository.deleteHabit(id)
            onDeleteComplete()
        }
    }

    fun deleteHabit(onDeleteComplete: () -> Unit) {
        currentHabitId?.let { id ->
            viewModelScope.launch {
                repository.getHabitById(id)?.let { habit ->
                    repository.archiveHabit(habit.id, LocalDate.now().toString())
                    reminderScheduler.cancelHabitReminder(id)
                    onDeleteComplete()
                }
            }
        }
    }
}
