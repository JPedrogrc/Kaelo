package com.mobile.kaelo.data.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.mobile.kaelo.MainActivity
import com.mobile.kaelo.data.local.datastore.ThemePreferences
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var prefs: ThemePreferences
    @Inject lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
        val habitName = intent.getStringExtra(ReminderScheduler.EXTRA_HABIT_NAME)
        val minutes = intent.getIntExtra(ReminderScheduler.EXTRA_HABIT_MINUTES, 0).takeIf { it > 0 }
        val title = when {
            habitName == null -> "Um momento para você"
            minutes != null -> "Hora de: $habitName · $minutes min"
            else -> "Hora de: $habitName"
        }
        val text = when {
            habitName == null -> "Se fizer sentido, seu próximo passo está no Kaelo."
            minutes != null -> "Reserve $minutes minutos agora e feche o elo de hoje."
            else -> "Um passo pequeno já conta."
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, tapIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, "kaelo_channel")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)

        CoroutineScope(Dispatchers.IO).launch {
            if (habitId > 0) {
                scheduler.scheduleNextHabitReminder(intent)
            } else {
                val isEnabled = prefs.isReminderEnabled.first()
                val times = prefs.reminderTimes.first()
                scheduler.scheduleAlarms(times, isEnabled)
            }
        }
    }
}
