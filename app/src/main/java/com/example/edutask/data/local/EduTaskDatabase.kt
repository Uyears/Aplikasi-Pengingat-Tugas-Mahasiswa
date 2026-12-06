package com.example.edutask.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.edutask.data.local.dao.CourseDao
import com.example.edutask.data.local.dao.TaskDao
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.entity.Task

@Database(
    entities = [Course::class, Task::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class EduTaskDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
    abstract fun taskDao(): TaskDao
}
