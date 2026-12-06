package com.example.edutask.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RelativeTimeFormatterTest {

    private val now = 1_000_000_000_000L
    private val minute = 60_000L
    private val hour = 60L * minute
    private val day = 24L * hour

    @Test
    fun completedTask_isAlwaysCompleted() {
        assertEquals(
            RelativeTime.Completed,
            RelativeTimeFormatter.format(now - day, isCompleted = true, now = now)
        )
    }

    @Test
    fun lessThanOneMinuteLeft_isDueNow() {
        assertEquals(
            RelativeTime.DueNow,
            RelativeTimeFormatter.format(now + 30_000L, isCompleted = false, now = now)
        )
    }

    @Test
    fun minutesHoursAndDaysLeft_areRoundedDown() {
        assertEquals(
            RelativeTime.MinutesLeft(5),
            RelativeTimeFormatter.format(now + 5 * minute, isCompleted = false, now = now)
        )
        assertEquals(
            RelativeTime.HoursLeft(2),
            RelativeTimeFormatter.format(now + 2 * hour, isCompleted = false, now = now)
        )
        assertEquals(
            RelativeTime.DaysLeft(3),
            RelativeTimeFormatter.format(now + 3 * day, isCompleted = false, now = now)
        )
    }

    @Test
    fun overdue_isReportedInLargestWholeUnit() {
        assertEquals(
            RelativeTime.OverdueMinutes(1),
            RelativeTimeFormatter.format(now - 30_000L, isCompleted = false, now = now)
        )
        assertEquals(
            RelativeTime.OverdueHours(2),
            RelativeTimeFormatter.format(now - 2 * hour, isCompleted = false, now = now)
        )
        assertEquals(
            RelativeTime.OverdueDays(1),
            RelativeTimeFormatter.format(now - 25 * hour, isCompleted = false, now = now)
        )
    }

    @Test
    fun urgency_onlyAppliesToIncompleteFutureDeadlinesWithinADay() {
        assertTrue(
            RelativeTimeFormatter.isUrgent(now + day, isCompleted = false, now = now)
        )
        assertTrue(
            RelativeTimeFormatter.isUrgent(now + hour, isCompleted = false, now = now)
        )
        assertFalse(
            RelativeTimeFormatter.isUrgent(now + day + 1, isCompleted = false, now = now)
        )
        assertFalse(
            RelativeTimeFormatter.isUrgent(now + hour, isCompleted = true, now = now)
        )
        assertFalse(
            RelativeTimeFormatter.isUrgent(now - hour, isCompleted = false, now = now)
        )
    }

    @Test
    fun overdue_onlyAppliesToIncompletePastDeadlines() {
        assertTrue(
            RelativeTimeFormatter.isOverdue(now - 1, isCompleted = false, now = now)
        )
        assertFalse(
            RelativeTimeFormatter.isOverdue(now, isCompleted = false, now = now)
        )
        assertFalse(
            RelativeTimeFormatter.isOverdue(now - hour, isCompleted = true, now = now)
        )
    }
}
