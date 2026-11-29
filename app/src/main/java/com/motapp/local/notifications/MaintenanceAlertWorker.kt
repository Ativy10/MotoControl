package com.motapp.local.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.motapp.local.data.AppDatabase
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MaintenanceAlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val dao = AppDatabase.get(applicationContext).dao()
            val today = LocalDate.now()
            val dueReminders = dao.allReminders().count { reminder ->
                reminder.active && runCatching { ChronoUnit.DAYS.between(today, LocalDate.parse(reminder.dueDate)) <= 15 }.getOrDefault(false)
            }
            val currentOdometers = dao.allMotorcycles().associate { it.id to it.currentKm }
            val expiring = dao.allConsumables().count { item ->
                if (item.frequencyKm <= 0) false else {
                    val currentKm = currentOdometers[item.motorcycleId] ?: item.lastChangeKm
                    val remaining = item.frequencyKm + item.adjustmentKm - (currentKm - item.lastChangeKm)
                    val pct = remaining.toDouble() / item.frequencyKm.toDouble() * 100.0
                    pct <= 10.0
                }
            }
            val total = dueReminders + expiring
            if (total > 0) showNotification(total, dueReminders, expiring)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun showNotification(total: Int, reminders: Int, consumables: Int) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "motapp_maintenance_alerts"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel(channelId, "Alertas de mantenimiento", NotificationManager.IMPORTANCE_DEFAULT))
        }
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val details = buildList {
            if (consumables > 0) add("$consumables consumible(s) requieren atención")
            if (reminders > 0) add("$reminders recordatorio(s) próximos o vencidos")
        }.joinToString(" · ")
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Motapp: mantenimiento pendiente")
            .setContentText(details)
            .setStyle(NotificationCompat.BigTextStyle().bigText(details))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(2101, notification)
    }
}
