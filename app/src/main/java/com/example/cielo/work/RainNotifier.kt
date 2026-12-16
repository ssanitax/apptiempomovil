package com.example.cielo.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.cielo.MainActivity
import com.example.cielo.R

/** Crea el canal y publica el aviso de lluvia. */
object RainNotifier {
    private const val CHANNEL_ID = "rain_alerts"
    private const val NOTIFICATION_ID = 1

    /** Android 8+: sin canal no se muestra nada. Crearlo varias veces no pasa nada. */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.notification_channel_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canNotify(context: Context): Boolean {
        val permissionOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permissionOk && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showRainTomorrow(context: Context, placeName: String, probability: Int) {
        if (!canNotify(context)) return

        // Intent EXPLÍCITO: nombra la clase exacta que se abre. Nadie más puede
        // recibirlo ni cambiar a dónde lleva.
        val openApp = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        // FLAG_IMMUTABLE: la app que lo recibe (la barra de notificaciones) no puede modificarlo.
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openApp, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_rain)
            .setContentTitle(context.getString(R.string.notification_rain_title, probability))
            .setContentText(context.getString(R.string.notification_rain_text, placeName))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Se quita al tocarla.
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Permiso retirado justo ahora: simplemente no se avisa.
        }
    }
}
