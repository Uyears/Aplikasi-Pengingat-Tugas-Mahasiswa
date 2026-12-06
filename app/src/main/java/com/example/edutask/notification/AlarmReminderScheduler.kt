package com.example.edutask.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.edutask.data.local.dao.TaskDao
import com.example.edutask.data.local.entity.Task

/**
 * Menjadwalkan alarm tepat waktu. Jika izin exact alarm tidak tersedia,
 * alarm tetap dijadwalkan dengan mode inexact agar pengingat tidak hilang.
 */
class AlarmReminderScheduler(
    private val context: Context,
    private val taskDao: TaskDao
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(task: Task) {
        if (task.isCompleted) return

        // Alarm lama harus dibatalkan agar deadline yang diubah tidak
        // meninggalkan pengingat pada waktu sebelumnya.
        cancel(task.id)

        val now = System.currentTimeMillis()
        ReminderOffset.entries.forEach { offset ->
            val triggerAt = task.deadline - offset.millisBefore
            if (triggerAt <= now) return@forEach

            val pendingIntent = reminderPendingIntent(task.id, offset)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent
                )
            }
        }
    }

    override fun cancel(taskId: Long) {
        ReminderOffset.entries.forEach { offset ->
            alarmManager.cancel(reminderPendingIntent(taskId, offset))
        }
    }

    override suspend fun rescheduleAll() {
        taskDao.getUpcomingIncomplete(System.currentTimeMillis())
            .forEach(::schedule)
    }

    private fun reminderPendingIntent(
        taskId: Long,
        offset: ReminderOffset
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, taskId)
            putExtra(EXTRA_OFFSET_ORDINAL, offset.ordinal)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(taskId, offset),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCode(taskId: Long, offset: ReminderOffset): Int =
        (taskId * 10L + offset.ordinal).toInt()

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_OFFSET_ORDINAL = "extra_offset_ordinal"
    }
}
