package com.mobile.kaelo.ui.screens.settings

import com.mobile.kaelo.data.local.datastore.ThemePreferences

data class SettingsUiState(
    val themeMode: String = ThemePreferences.THEME_LIGHT,
    val isReminderEnabled: Boolean = false,
    val reminderTimes: Set<String> = emptySet(),
    val userName: String = "",
    val memberSince: String? = null,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val focusMinutes: Int = 0,
    val activeHabits: Int = 0,
    val photoVersion: Long = 0L,
    val recoveries: Int = 0
)
