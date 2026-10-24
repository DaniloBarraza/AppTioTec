package com.example.apptiotec.nativo

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.apptiotec.MainActivity

// Recurso nativo: NOTIFICACIONES.
// Esta clase concentra todo lo "Android" de las notificaciones para que las pantallas
// solo llamen a mostrar() o programarRecordatorio().
object Notificador {

    private const val CANAL = "recordatorios"
    const val ID_RECORDATORIO = 1001
    const val ID_MODULO = 1002

    // Desde Android 13 (API 33) hay que pedirle permiso al usuario; antes no hace falta.
    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    // Un "canal" agrupa notificaciones; el usuario puede silenciarlo desde Ajustes.
    private fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Recordatorios del curso", NotificationManager.IMPORTANCE_DEFAULT)
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }

    @SuppressLint("MissingPermission") // el permiso se verifica en tienePermiso()
    fun mostrar(context: Context, id: Int, titulo: String, texto: String) {
        if (!tienePermiso(context)) return
        crearCanal(context)

        // Al tocar la notificación se abre la app.
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(id, notificacion)
    }

    // Programa una alarma que, pasado el tiempo, dispara el ReceptorRecordatorio
    // (aunque la app esté cerrada). Es una alarma "inexacta": no requiere permisos especiales.
    fun programarRecordatorio(context: Context, segundos: Long) {
        val alarmas = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = PendingIntent.getBroadcast(
            context,
            ID_RECORDATORIO,
            Intent(context, ReceptorRecordatorio::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmas.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + segundos * 1000,
            intent
        )
    }
}

// BroadcastReceiver: componente que Android despierta cuando llega la alarma.
class ReceptorRecordatorio : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Notificador.mostrar(
            context,
            Notificador.ID_RECORDATORIO,
            "🛡️ Hora de tu revisión preventiva",
            "Retoma el curso de seguridad digital y revisa qué acciones te quedan pendientes."
        )
    }
}
