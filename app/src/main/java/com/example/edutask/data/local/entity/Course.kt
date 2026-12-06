package com.example.edutask.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Mata kuliah yang dimiliki mahasiswa.
 *
 * [colorArgb] disimpan sebagai nilai ARGB agar bisa langsung dipakai Compose.
 */
@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val lecturer: String = "",
    val colorArgb: Int,
    val createdAt: Long = System.currentTimeMillis()
)
