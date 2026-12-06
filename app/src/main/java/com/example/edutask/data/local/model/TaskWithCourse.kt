package com.example.edutask.data.local.model

import androidx.room.Embedded
import com.example.edutask.data.local.entity.Task

/**
 * Proyeksi daftar tugas yang sudah di-join dengan mata kuliahnya.
 * Semua field course nullable karena mata kuliah bisa sudah dihapus.
 */
data class TaskWithCourse(
    @Embedded val task: Task,
    val courseName: String?,
    val courseColorArgb: Int?,
    val courseLecturer: String?
)
