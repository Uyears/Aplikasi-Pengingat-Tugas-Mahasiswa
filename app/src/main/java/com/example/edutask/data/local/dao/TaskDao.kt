package com.example.edutask.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.edutask.data.local.entity.Task
import com.example.edutask.data.local.model.TaskWithCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT tasks.*,
               courses.name AS courseName,
               courses.colorArgb AS courseColorArgb,
               courses.lecturer AS courseLecturer
        FROM tasks
        LEFT JOIN courses ON tasks.courseId = courses.id
        ORDER BY tasks.isCompleted ASC, tasks.deadline ASC
        """
    )
    fun observeAllWithCourse(): Flow<List<TaskWithCourse>>

    @Query(
        """
        SELECT tasks.*,
               courses.name AS courseName,
               courses.colorArgb AS courseColorArgb,
               courses.lecturer AS courseLecturer
        FROM tasks
        LEFT JOIN courses ON tasks.courseId = courses.id
        WHERE tasks.id = :id
        """
    )
    fun observeById(id: Long): Flow<TaskWithCourse?>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Long): Task?

    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query(
        """
        UPDATE tasks
        SET isCompleted = :completed,
            completedAt = :completedAt,
            updatedAt = :updatedAt
        WHERE id = :id
        """
    )
    suspend fun updateCompletion(
        id: Long,
        completed: Boolean,
        completedAt: Long?,
        updatedAt: Long
    )

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND deadline > :now ORDER BY deadline ASC")
    suspend fun getUpcomingIncomplete(now: Long): List<Task>
}
