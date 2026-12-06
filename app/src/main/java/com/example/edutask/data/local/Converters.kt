package com.example.edutask.data.local

import androidx.room.TypeConverter
import com.example.edutask.data.local.entity.Priority

class Converters {
    @TypeConverter
    fun fromPriority(priority: Priority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): Priority =
        runCatching { Priority.valueOf(value) }.getOrDefault(Priority.MEDIUM)
}
