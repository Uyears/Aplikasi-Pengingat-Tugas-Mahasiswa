package com.example.edutask.di

import android.content.Context
import androidx.room.Room
import com.example.edutask.data.local.EduTaskDatabase
import com.example.edutask.data.repository.CourseRepository
import com.example.edutask.data.repository.TaskRepository
import com.example.edutask.notification.AlarmReminderScheduler
import com.example.edutask.notification.ReminderScheduler

/**
 * Dependency container sederhana. Dibuat sekali di Application dan dipakai
 * oleh seluruh ViewModel melalui factory manual.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: EduTaskDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            EduTaskDatabase::class.java,
            "edutask.db"
        ).build()
    }

    val courseRepository: CourseRepository by lazy {
        CourseRepository(database.courseDao())
    }

    val reminderScheduler: ReminderScheduler by lazy {
        AlarmReminderScheduler(appContext, database.taskDao())
    }

    val taskRepository: TaskRepository by lazy {
        TaskRepository(database.taskDao(), reminderScheduler)
    }
}
