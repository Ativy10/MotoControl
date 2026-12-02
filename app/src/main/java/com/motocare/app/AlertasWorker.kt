package com.motocare.app

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.motocare.app.data.AppDatabase
import com.motocare.app.data.Alertas
import com.motocare.app.data.Prefs

class AlertasWorker(contexto: Context, params: WorkerParameters) : CoroutineWorker(contexto, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        val db = AppDatabase.get(ctx)
        val alertas = Alertas.calcular(db.motos().todasList(), db.consumibles().todos(), db.recordatorios().todos())

        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return Result.success()

        val prefs = Prefs(ctx)
        val avisados = prefs.avisados.toMutableSet()
        val abrir = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        for (a in alertas) {
            if (a.key in avisados) continue
            val notificacion = NotificationCompat.Builder(ctx, MotoCareApp.CANAL_ALERTAS)
                .setSmallIcon(R.drawable.ic_stat_moto)
                .setContentTitle(a.titulo)
                .setContentText(a.detalle)
                .setContentIntent(abrir)
                .setAutoCancel(true)
                .build()
            nm.notify(a.key.hashCode(), notificacion)
            avisados += a.key
        }

        // Se conservan solo las alertas vigentes: si una reaparece más adelante, vuelve a avisar
        prefs.avisados = avisados.intersect(alertas.map { it.key }.toSet())
        return Result.success()
    }
}
