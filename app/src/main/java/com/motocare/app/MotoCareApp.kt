package com.motocare.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MotoCareApp : Application() {
    override fun onCreate() {
        super.onCreate()

        val canal = NotificationChannel(CANAL_ALERTAS, "Alertas de mantenimiento", NotificationManager.IMPORTANCE_DEFAULT)
        canal.description = "Avisos de cambios pendientes y documentos por vencer"
        getSystemService(NotificationManager::class.java).createNotificationChannel(canal)

        // Revisión diaria en segundo plano, sin servidores ni Firebase
        val trabajo = PeriodicWorkRequestBuilder<AlertasWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("alertas_diarias", ExistingPeriodicWorkPolicy.KEEP, trabajo)
    }

    companion object {
        const val CANAL_ALERTAS = "alertas"
    }
}
