package com.example.edutask.notification

import com.example.edutask.R

/**
 * Offset pengingat default: H-1 dan 1 jam sebelum deadline.
 */
enum class ReminderOffset(val millisBefore: Long, val labelRes: Int) {
    ONE_DAY(24L * 60L * 60L * 1000L, R.string.notification_reminder_day),
    ONE_HOUR(60L * 60L * 1000L, R.string.notification_reminder_hour)
}
