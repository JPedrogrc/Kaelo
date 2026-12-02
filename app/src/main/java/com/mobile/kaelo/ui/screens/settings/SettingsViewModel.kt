package com.mobile.kaelo.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.graphics.Bitmap
import android.net.Uri
import com.mobile.kaelo.data.local.ProfilePhotoStore
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import com.mobile.kaelo.data.local.entity.HabitEntity
import com.mobile.kaelo.data.local.entity.HabitRecordEntity
import com.mobile.kaelo.data.notifications.ReminderScheduler
import com.mobile.kaelo.domain.DemoData
import com.mobile.kaelo.domain.HabitConsistencyRules
import com.mobile.kaelo.domain.StreakRules
import com.mobile.kaelo.domain.isScheduledOn
import com.mobile.kaelo.domain.repository.HabitRepository
import com.mobile.kaelo.domain.wasActiveOn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: ThemePreferences,
    private val scheduler: ReminderScheduler,
    private val repository: HabitRepository,
    private val photoStore: ProfilePhotoStore
) : ViewModel() {

    private val _photo = MutableStateFlow<Bitmap?>(null)
    val photo: StateFlow<Bitmap?> = _photo.asStateFlow()

    private val preferenceState = combine(
        prefs.themeMode,
        prefs.isReminderEnabled,
        prefs.reminderTimes,
        prefs.userName,
        prefs.photoVersion
    ) { theme, enabled, times, name, photoVersion ->
        SettingsUiState(theme, enabled, times, name, photoVersion = photoVersion)
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        preferenceState,
        repository.getAllHabits(),
        repository.getAllRecords()
    ) { base, habits, records -> withStats(base, habits, records) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    init {
        viewModelScope.launch {
            prefs.photoVersion.distinctUntilChanged().collect { version ->
                _photo.value = if (version == 0L) null else photoStore.load()
            }
        }
        viewModelScope.launch {
            combine(prefs.reminderTimes, prefs.isReminderEnabled) { times, enabled -> times to enabled }
                .distinctUntilChanged()
                .collect { (times, enabled) -> scheduler.scheduleAlarms(times, enabled) }
        }
    }

    private fun withStats(base: SettingsUiState, habits: List<HabitEntity>, records: List<HabitRecordEntity>): SettingsUiState {
        val today = LocalDate.now()
        val byId = habits.associateBy { it.id }
        val completedByHabit = records.groupBy { it.habitId }.mapValues { HabitConsistencyRules.completedDates(it.value) }
        var completions = 0
        var minutes = 0
        completedByHabit.forEach { (id, dates) ->
            val habit = byId[id] ?: return@forEach
            val valid = dates.count { habit.wasActiveOn(it) && habit.isScheduledOn(it) }
            completions += valid
            minutes += valid * (habit.targetMinutes ?: 0)
        }
        val best = habits.filter { it.isActive }.maxOfOrNull {
            HabitConsistencyRules.habitBestStreak(it, completedByHabit[it.id].orEmpty(), today)
        } ?: 0
        val since = habits.mapNotNull { runCatching { LocalDate.parse(it.createdAt) }.getOrNull() }.minOrNull()
        return base.copy(
            memberSince = since?.format(DateTimeFormatter.ofPattern("MMMM 'de' yyyy", Locale("pt", "BR"))),
            bestStreak = best,
            totalCompletions = completions,
            focusMinutes = minutes,
            activeHabits = habits.count { it.isActive },
            recoveries = StreakRules.recoveries(habits, completedByHabit)
        )
    }

    fun setProfilePhoto(uri: Uri) = viewModelScope.launch {
        if (photoStore.save(uri)) prefs.setPhotoVersion(System.currentTimeMillis())
    }

    fun removeProfilePhoto() = viewModelScope.launch {
        photoStore.delete()
        prefs.setPhotoVersion(0L)
    }

    fun setThemeMode(mode: String) = viewModelScope.launch { prefs.setThemeMode(mode) }

    fun setUserName(name: String) = viewModelScope.launch { prefs.setUserName(name) }

    fun toggleReminder(enabled: Boolean) = viewModelScope.launch { prefs.updateReminderEnabled(enabled) }

    fun addReminderTime(time: String) = viewModelScope.launch { prefs.addReminderTime(time) }

    fun removeReminderTime(time: String) = viewModelScope.launch {
        scheduler.cancelAlarm(time)
        prefs.removeReminderTime(time)
    }

    /** Gera um CSV com hábitos e registros para a pessoa guardar ou compartilhar. */
    suspend fun buildExportCsv(): String {
        val habits = repository.getAllHabits().first()
        val records = repository.getAllRecords().first()
        val names = habits.associate { it.id to it.name }
        return buildString {
            appendLine("habito,categoria,dias,meta_min,criado_em,arquivado_em")
            habits.forEach { h ->
                appendLine(listOf(h.name, h.category, h.frequencyDays.replace(',', ' '), h.targetMinutes?.toString().orEmpty(), h.createdAt, h.archivedAt.orEmpty()).joinToString(",") { csv(it) })
            }
            appendLine()
            appendLine("habito,data,concluido")
            records.sortedBy { it.date }.forEach { r ->
                appendLine(listOf(names[r.habitId].orEmpty(), r.date, if (r.isCompleted) "sim" else "nao").joinToString(",") { csv(it) })
            }
        }
    }

    private fun csv(value: String) = if (value.any { it == ',' || it == '"' || it == '\n' }) "\"${value.replace("\"", "\"\"")}\"" else value

    /** Substitui os dados atuais pelo conjunto de demonstração (usado em apresentações). */
    fun loadDemoData() = viewModelScope.launch {
        repository.getAllHabits().first().forEach { scheduler.cancelHabitReminder(it.id) }
        repository.deleteAllData()
        val today = LocalDate.now()
        DemoData.habits(today).forEach { habit ->
            repository.insertHabit(habit)
            habit.reminderTime?.let { scheduler.scheduleHabitReminder(habit.id, habit.name, it, habit.frequencyDays, habit.targetMinutes) }
        }
        DemoData.records(today).forEach { repository.upsertHabitRecord(it) }
        prefs.clearReturnDismissal()
    }

    fun deleteAllData() = viewModelScope.launch {
        repository.getAllHabits().first().forEach { scheduler.cancelHabitReminder(it.id) }
        repository.deleteAllData()
        photoStore.delete()
        prefs.clearProfile()
    }
}
