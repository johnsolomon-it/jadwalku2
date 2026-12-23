package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.ScheduleTask
import com.example.data.TaskType
import com.example.util.ScheduleDateUtils
import java.util.Calendar

/**
 * Penjadwal alarm lokal menggunakan AlarmManager agar pengingat tetap aktif di latar belakang
 * tanpa memerlukan izin SCHEDULE_EXACT_ALARM yang berisiko di kebijakan Play Store.
 */
object AlarmScheduler {

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_TASK_NOTE = "extra_task_note"
    const val EXTRA_TASK_TIME = "extra_task_time"
    const val EXTRA_RINGTONE = "extra_ringtone"
    const val EXTRA_AUDIO_PATH = "extra_audio_path"
    const val EXTRA_IS_PERMANEN = "extra_is_permanen"

    fun scheduleForTask(context: Context, task: ScheduleTask) {
        cancelForTask(context, task.id)
        if (!task.alarm || task.start.isBlank()) return

        val (year, month, day) = ScheduleDateUtils.parseIso(task.date) ?: return
        val startParts = task.start.split(":")
        val hour = startParts.getOrNull(0)?.toIntOrNull() ?: return
        val minute = startParts.getOrNull(1)?.toIntOrNull() ?: return

        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (task.type == TaskType.PERMANEN) {
            while (trigger.timeInMillis <= now.timeInMillis) {
                trigger.add(Calendar.DAY_OF_MONTH, 1)
            }
        } else if (trigger.timeInMillis <= now.timeInMillis) {
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(EXTRA_TASK_NOTE, task.note)
            putExtra(EXTRA_TASK_TIME, ScheduleDateUtils.formatTimeRange(task))
            putExtra(EXTRA_RINGTONE, task.ringtone.value)
            putExtra(EXTRA_AUDIO_PATH, task.audioPath)
            putExtra(EXTRA_IS_PERMANEN, task.type == TaskType.PERMANEN)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        if (task.type == TaskType.PERMANEN) {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                trigger.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                trigger.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelForTask(context: Context, taskId: String) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
