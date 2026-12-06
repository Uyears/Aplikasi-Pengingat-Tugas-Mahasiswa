package com.example.edutask.util

sealed interface RelativeTime {
    data object Completed : RelativeTime
    data object DueNow : RelativeTime
    data class MinutesLeft(val minutes: Int) : RelativeTime
    data class HoursLeft(val hours: Int) : RelativeTime
    data class DaysLeft(val days: Int) : RelativeTime
    data class OverdueMinutes(val minutes: Int) : RelativeTime
    data class OverdueHours(val hours: Int) : RelativeTime
    data class OverdueDays(val days: Int) : RelativeTime
}

/**
 * Menghasilkan label relatif tanpa bergantung pada resource Android agar mudah diuji.
 */
object RelativeTimeFormatter {
    private const val MINUTE = 60_000L
    private const val HOUR = 60L * MINUTE
    private const val DAY = 24L * HOUR

    fun format(
        deadline: Long,
        isCompleted: Boolean,
        now: Long = System.currentTimeMillis()
    ): RelativeTime {
        if (isCompleted) return RelativeTime.Completed

        val diff = deadline - now
        if (diff < 0L) {
            val overdue = -diff
            return when {
                overdue < MINUTE -> RelativeTime.OverdueMinutes(1)
                overdue < HOUR -> RelativeTime.OverdueMinutes((overdue / MINUTE).toInt())
                overdue < DAY -> RelativeTime.OverdueHours((overdue / HOUR).toInt())
                else -> RelativeTime.OverdueDays((overdue / DAY).toInt())
            }
        }

        return when {
            diff < MINUTE -> RelativeTime.DueNow
            diff < HOUR -> RelativeTime.MinutesLeft((diff / MINUTE).toInt())
            diff < DAY -> RelativeTime.HoursLeft((diff / HOUR).toInt())
            else -> RelativeTime.DaysLeft((diff / DAY).toInt())
        }
    }

    fun isUrgent(
        deadline: Long,
        isCompleted: Boolean,
        now: Long = System.currentTimeMillis()
    ): Boolean = !isCompleted && deadline >= now && deadline - now <= DAY

    fun isOverdue(
        deadline: Long,
        isCompleted: Boolean,
        now: Long = System.currentTimeMillis()
    ): Boolean = !isCompleted && deadline < now
}
