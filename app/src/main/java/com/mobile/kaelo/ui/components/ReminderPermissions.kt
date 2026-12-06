package com.mobile.kaelo.ui.components

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Garante o que um lembrete precisa para chegar na hora: permissão de notificação
 * (Android 13+) e "Alarmes e lembretes" (Android 12+). Chame ao ativar um lembrete.
 *
 * O alarme exato usa SCHEDULE_EXACT_ALARM, que o usuário concede nos ajustes do sistema.
 * Antes de abrir os ajustes, o app explica o motivo, como pedem as políticas das lojas.
 * Sem a permissão, o lembrete continua funcionando, só que pode chegar alguns minutos depois.
 */
@Composable
fun rememberReminderPermissionRequest(): () -> Unit {
    val context = LocalContext.current
    var showExactAlarmDialog by remember { mutableStateOf(false) }

    val askExactAlarm = remember(context) {
        { if (!context.canScheduleExactAlarms()) showExactAlarmDialog = true }
    }
    // A explicação do alarme só aparece depois que o pedido de notificação for respondido
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        askExactAlarm()
    }

    if (showExactAlarmDialog) {
        AlertDialog(
            onDismissRequest = { showExactAlarmDialog = false },
            icon = { Icon(Icons.Default.Alarm, contentDescription = null) },
            title = { Text("Lembretes na hora certa") },
            text = {
                Text(
                    "Para o lembrete chegar exatamente no horário escolhido, ative \"Alarmes e lembretes\" " +
                        "para o Kaelo na próxima tela. Sem isso, o Android pode atrasar o aviso em alguns minutos."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExactAlarmDialog = false
                    runCatching {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }) { Text("Abrir ajustes") }
            },
            dismissButton = { TextButton(onClick = { showExactAlarmDialog = false }) { Text("Agora não") } }
        )
    }

    return remember(context) {
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                askExactAlarm()
            }
        }
    }
}

private fun Context.canScheduleExactAlarms(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    return (getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
}
