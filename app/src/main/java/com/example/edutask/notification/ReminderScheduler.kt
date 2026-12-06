package com.example.edutask.notification

import com.example.edutask.data.local.entity.Task

/**
 * Kontrak penjadwalan pengingat agar repository tidak bergantung langsung
 * pada implementasi AlarmManager.
 */
interface ReminderScheduler {
    fun schedule(task: Task)
    fun cancel(taskId: Long)
    suspend fun rescheduleAll()
}
