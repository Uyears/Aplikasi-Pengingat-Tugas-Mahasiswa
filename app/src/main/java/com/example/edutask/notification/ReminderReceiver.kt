package com.example.edutask.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.edutask.EduTaskApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Menerima alarm, memuat data terbaru dari database, lalu menampilkan notifikasi.
 * Pengecekan ulang penting agar notifikasi tidak muncul untuk tugas yang sudah selesai/dihapus.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(AlarmReminderScheduler.EXTRA_TASK_ID, -1L)
        val offsetOrdinal = intent.getIntExtra(
            AlarmReminderScheduler.EXTRA_OFFSET_ORDINAL,
            -1
        )
        val offset = ReminderOffset.entries.getOrNull(offsetOrdinal) ?: return
        if (taskId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as EduTaskApplication
                val task = app.container.database.taskDao().getById(taskId) ?: return@launch
                if (task.isCompleted) return@launch

                val courseName = task.courseId?.let { courseId ->
                    app.container.database.courseDao().getById(courseId)?.name
                }
                NotificationHelper.showReminder(context, task, courseName, offset)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
