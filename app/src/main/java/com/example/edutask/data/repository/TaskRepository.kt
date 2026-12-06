package com.example.edutask.data.repository

import com.example.edutask.data.local.dao.TaskDao
import com.example.edutask.data.local.entity.Task
import com.example.edutask.data.local.model.TaskWithCourse
import com.example.edutask.notification.ReminderScheduler
import kotlinx.coroutines.flow.Flow

/**
 * Semua perubahan tugas yang memengaruhi deadline/status langsung diteruskan
 * ke penjadwal alarm agar pengingat selalu sinkron dengan database.
 */
class TaskRepository(
    private val taskDao: TaskDao,
    private val reminderScheduler: ReminderScheduler
) {
    fun observeTasks(): Flow<List<TaskWithCourse>> = taskDao.observeAllWithCourse()

    fun observeTask(id: Long): Flow<TaskWithCourse?> = taskDao.observeById(id)

    suspend fun getTask(id: Long): Task? = taskDao.getById(id)

    suspend fun save(task: Task): Long {
        val now = System.currentTimeMillis()
        val prepared = if (task.id == 0L) {
            task.copy(createdAt = now, updatedAt = now)
        } else {
            task.copy(updatedAt = now)
        }
        val id = if (prepared.id == 0L) {
            taskDao.insert(prepared)
        } else {
            taskDao.update(prepared)
            prepared.id
        }
        val saved = prepared.copy(id = id)
        if (saved.isCompleted) {
            reminderScheduler.cancel(saved.id)
        } else {
            reminderScheduler.schedule(saved)
        }
        return id
    }

    suspend fun setCompleted(id: Long, completed: Boolean) {
        val now = System.currentTimeMillis()
        taskDao.updateCompletion(
            id = id,
            completed = completed,
            completedAt = if (completed) now else null,
            updatedAt = now
        )
        val task = taskDao.getById(id) ?: return
        if (completed) {
            reminderScheduler.cancel(id)
        } else {
            reminderScheduler.schedule(task)
        }
    }

    suspend fun delete(id: Long) {
        val task = taskDao.getById(id) ?: return
        reminderScheduler.cancel(id)
        taskDao.delete(task)
    }

    suspend fun rescheduleAll() = reminderScheduler.rescheduleAll()
}
