package com.mobile.kaelo.data.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val EXTRA_HABIT_ID = "habit_reminder_id"
        const val EXTRA_HABIT_NAME = "habit_reminder_name"
        const val EXTRA_HABIT_TIME = "habit_reminder_time"
        const val EXTRA_HABIT_DAYS = "habit_reminder_days"
        const val EXTRA_HABIT_MINUTES = "habit_reminder_minutes"
    }

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Sem permissão de alarme exato, o Android pode atrasar o lembrete em vários minutos. */
    fun canScheduleExact(): Boolean =
        android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    fun scheduleAlarms(times: Set<String>, isEnabled: Boolean) {
        if (!isEnabled) {
            times.forEach { cancelAlarm(it) }
            return
        }
        times.forEach { scheduleAlarm(it) }
    }

    private fun scheduleAlarm(time: String) {
        val parts = time.split(":")
        if (parts.size != 2) return

        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val alarmId = hour * 100 + minute

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context, alarmId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    fun scheduleHabitReminder(habitId: Long, name: String, time: String, frequencyDays: String, targetMinutes: Int? = null) {
        cancelHabitReminder(habitId)
        val parts = time.split(":")
        if (parts.size != 2) return
        val reminderTime = runCatching { LocalTime.of(parts[0].toInt(), parts[1].toInt()) }.getOrNull() ?: return
        val days = frequencyDays.split(",").mapNotNull(String::toIntOrNull).toSet()
        if (days.isEmpty()) return
        val now = LocalDate.now()
        val todayTime = LocalTime.now()
        val nextDate = (0L..7L).asSequence()
            .map { now.plusDays(it) }
            .firstOrNull { date ->
                date.dayOfWeek.value in days &&
                    (date.isAfter(now) || reminderTime.isAfter(todayTime))
            } ?: return
        val triggerAt = nextDate.atTime(reminderTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = habitIntent(habitId).apply {
            putExtra(EXTRA_HABIT_ID, habitId)
            putExtra(EXTRA_HABIT_NAME, name)
            putExtra(EXTRA_HABIT_TIME, time)
            putExtra(EXTRA_HABIT_DAYS, frequencyDays)
            putExtra(EXTRA_HABIT_MINUTES, targetMinutes ?: 0)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.toInt().inv(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun scheduleNextHabitReminder(intent: Intent) {
        val id = intent.getLongExtra(EXTRA_HABIT_ID, -1L)
        val name = intent.getStringExtra(EXTRA_HABIT_NAME) ?: return
        val time = intent.getStringExtra(EXTRA_HABIT_TIME) ?: return
        val days = intent.getStringExtra(EXTRA_HABIT_DAYS) ?: return
        val minutes = intent.getIntExtra(EXTRA_HABIT_MINUTES, 0).takeIf { it > 0 }
        if (id > 0) scheduleHabitReminder(id, name, time, days, minutes)
    }

    fun cancelHabitReminder(habitId: Long) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            habitId.toInt().inv(),
            habitIntent(habitId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    private fun habitIntent(habitId: Long) = Intent(context, ReminderReceiver::class.java).apply {
        action = "com.mobile.kaelo.HABIT_REMINDER.$habitId"
    }

    fun cancelAlarm(time: String) {
        val parts = time.split(":")
        if (parts.size != 2) return
        val alarmId = parts[0].toInt() * 100 + parts[1].toInt()

        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, alarmId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
