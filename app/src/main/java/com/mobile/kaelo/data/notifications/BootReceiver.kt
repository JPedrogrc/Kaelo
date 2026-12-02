package com.mobile.kaelo.data.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import com.mobile.kaelo.domain.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var prefs: ThemePreferences
    @Inject lateinit var scheduler: ReminderScheduler
    @Inject lateinit var habitRepository: HabitRepository

    override fun onReceive(context: Context, intent: Intent) {
        val validActions = listOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.MY_PACKAGE_REPLACED",
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            // Quando a pessoa libera alarmes exatos, reagenda para passar a valer na hora certa
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )

        if (intent.action in validActions) {
            CoroutineScope(Dispatchers.IO).launch {
                val isEnabled = prefs.isReminderEnabled.first()
                val times = prefs.reminderTimes.first()
                scheduler.scheduleAlarms(times, isEnabled)
                habitRepository.getAllActiveHabits().first()
                    .filter { it.reminderTime != null }
                    .forEach { habit ->
                        scheduler.scheduleHabitReminder(habit.id, habit.name, habit.reminderTime!!, habit.frequencyDays, habit.targetMinutes)
                    }
            }
        }
    }
}
