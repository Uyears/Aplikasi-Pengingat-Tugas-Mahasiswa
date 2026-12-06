package com.example.edutask.data.local.model

import androidx.room.Embedded
import com.example.edutask.data.local.entity.Course

data class CourseWithTaskCount(
    @Embedded val course: Course,
    val taskCount: Int
)
