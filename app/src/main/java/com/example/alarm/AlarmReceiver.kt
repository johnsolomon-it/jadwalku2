package com.example.alarm

import android.Manifest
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
import com.example.MainActivity
import com.example.R
import com.example.data.RingtoneType

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_ID) ?: return
        val title = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_TITLE) ?: "JadwalKu"
        val note = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_NOTE).orEmpty()
        val timeRange = intent.getStringExtra(AlarmScheduler.EXTRA_TASK_TIME).orEmpty()
        val ringtoneRaw = intent.getStringExtra(AlarmScheduler.EXTRA_RINGTONE) ?: RingtoneType.CLASSIC.value
        val audioPath = intent.getStringExtra(AlarmScheduler.EXTRA_AUDIO_PATH).orEmpty()

        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = buildString {
            if (timeRange.isNotBlank()) append(timeRange)
            if (note.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(note)
            }
            if (isEmpty()) append("Saatnya menjalankan kegiatan terjadwal Anda.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val canNotify = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (canNotify) {
            try {
                NotificationManagerCompat.from(context).notify(taskId.hashCode(), notification)
            } catch (_: SecurityException) {
            }
        }

        // Putar nada dering yang dipilih pengguna
        val ringtone = RingtoneType.fromValue(ringtoneRaw)
        RingtonePlayer(context.applicationContext).play(ringtone, audioPath)
    }

    companion object {
        const val CHANNEL_ID = "jadwalku_alarm_channel"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        "Pengingat Kegiatan",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = "Notifikasi alarm untuk jadwal harian JadwalKu"
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}
