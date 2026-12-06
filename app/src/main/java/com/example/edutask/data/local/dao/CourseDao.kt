package com.example.edutask.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.model.CourseWithTaskCount
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Course>>

    @Query(
        """
        SELECT courses.*, COUNT(tasks.id) AS taskCount
        FROM courses
        LEFT JOIN tasks ON tasks.courseId = courses.id
        GROUP BY courses.id
        ORDER BY courses.name COLLATE NOCASE ASC
        """
    )
    fun observeAllWithTaskCount(): Flow<List<CourseWithTaskCount>>

    @Query("SELECT * FROM courses WHERE id = :id")
    fun observeById(id: Long): Flow<Course?>

    @Query("SELECT * FROM courses WHERE id = :id")
    suspend fun getById(id: Long): Course?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(course: Course): Long

    @Update
    suspend fun update(course: Course)

    @Delete
    suspend fun delete(course: Course)
}
