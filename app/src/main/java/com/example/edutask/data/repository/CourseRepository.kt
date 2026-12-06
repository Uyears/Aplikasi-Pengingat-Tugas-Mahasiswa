package com.example.edutask.data.repository

import com.example.edutask.data.local.dao.CourseDao
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.model.CourseWithTaskCount
import kotlinx.coroutines.flow.Flow

class CourseRepository(private val courseDao: CourseDao) {
    fun observeAll(): Flow<List<Course>> = courseDao.observeAll()

    fun observeAllWithTaskCount(): Flow<List<CourseWithTaskCount>> =
        courseDao.observeAllWithTaskCount()

    fun observeById(id: Long): Flow<Course?> = courseDao.observeById(id)

    suspend fun getById(id: Long): Course? = courseDao.getById(id)

    suspend fun save(course: Course): Long {
        return if (course.id == 0L) {
            courseDao.insert(course)
        } else {
            courseDao.update(course)
            course.id
        }
    }

    suspend fun delete(course: Course) = courseDao.delete(course)
}
