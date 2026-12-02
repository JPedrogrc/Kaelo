package com.mobile.kaelo.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class ThemePreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val dataStore = context.dataStore

    companion object {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_TIMES = stringSetPreferencesKey("reminder_times")
        val RETURN_DISMISSED_ON = stringPreferencesKey("return_dismissed_on")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val PHOTO_VERSION = longPreferencesKey("profile_photo_version")

        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        const val THEME_SYSTEM = "system"
    }

    /** Tema escolhido: claro, escuro ou do sistema (migra a antiga chave booleana). */
    val themeMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[THEME_MODE] ?: if (preferences[IS_DARK_MODE] == true) THEME_DARK else THEME_LIGHT
    }

    val userName: Flow<String> = dataStore.data.map { preferences -> preferences[USER_NAME].orEmpty() }

    /** Muda sempre que a foto é trocada; 0 significa sem foto. */
    val photoVersion: Flow<Long> = dataStore.data.map { preferences -> preferences[PHOTO_VERSION] ?: 0L }

    suspend fun setPhotoVersion(version: Long) {
        dataStore.edit { preferences -> preferences[PHOTO_VERSION] = version }
    }

    suspend fun clearReturnDismissal() {
        dataStore.edit { preferences -> preferences.remove(RETURN_DISMISSED_ON) }
    }

    suspend fun clearProfile() {
        dataStore.edit { preferences ->
            preferences.remove(USER_NAME)
            preferences.remove(PHOTO_VERSION)
            preferences.remove(RETURN_DISMISSED_ON)
        }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { preferences -> preferences[THEME_MODE] = mode }
    }

    suspend fun setUserName(name: String) {
        dataStore.edit { preferences -> preferences[USER_NAME] = name.trim().take(30) }
    }

    // Data (yyyy-MM-dd) em que a pessoa escolheu "Agora não" na retomada
    val returnDismissedOn: Flow<String?> = dataStore.data.map { preferences ->
        preferences[RETURN_DISMISSED_ON]
    }

    suspend fun dismissReturnFor(date: String) {
        dataStore.edit { preferences ->
            preferences[RETURN_DISMISSED_ON] = date
        }
    }

    // Fluxo do Tema
    val isDarkMode: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[IS_DARK_MODE] ?: false
    }

    // Fluxo do Status do Lembrete (Ligado/Desligado)
    val isReminderEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DAILY_REMINDER_ENABLED] ?: false
    }

    // Fluxo da Lista de Horários
    val reminderTimes: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[REMINDER_TIMES] ?: emptySet()
    }

    suspend fun toggleTheme(isDark: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_DARK_MODE] = isDark
        }
    }

    suspend fun updateReminderEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DAILY_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun addReminderTime(time: String) {
        dataStore.edit { preferences ->
            val currentTimes = preferences[REMINDER_TIMES] ?: emptySet()
            preferences[REMINDER_TIMES] = currentTimes + time
        }
    }

    suspend fun removeReminderTime(time: String) {
        dataStore.edit { preferences ->
            val currentTimes = preferences[REMINDER_TIMES] ?: emptySet()
            preferences[REMINDER_TIMES] = currentTimes - time
        }
    }
}