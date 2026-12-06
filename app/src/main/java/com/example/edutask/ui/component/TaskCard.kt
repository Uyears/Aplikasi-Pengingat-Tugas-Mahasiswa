package com.example.edutask.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.edutask.R
import com.example.edutask.data.local.entity.Priority
import com.example.edutask.data.local.model.TaskWithCourse
import com.example.edutask.util.DateTimeUtils
import com.example.edutask.util.RelativeTime
import com.example.edutask.util.RelativeTimeFormatter

@Composable
fun TaskCard(
    item: TaskWithCourse,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val task = item.task
    val relative = RelativeTimeFormatter.format(task.deadline, task.isCompleted)
    val overdue = RelativeTimeFormatter.isOverdue(task.deadline, task.isCompleted)
    val urgent = RelativeTimeFormatter.isUrgent(task.deadline, task.isCompleted)
    val courseColor = item.courseColorArgb?.let { Color(it) }

    val containerColor = when {
        overdue -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        task.isCompleted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(courseColor ?: MaterialTheme.colorScheme.outlineVariant)
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onCheckedChange
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (task.isCompleted) {
                                TextDecoration.LineThrough
                            } else {
                                null
                            },
                            modifier = Modifier.weight(1f)
                        )
                        when {
                            overdue -> StatusPill(
                                text = stringResource(R.string.summary_overdue),
                                container = MaterialTheme.colorScheme.errorContainer,
                                content = MaterialTheme.colorScheme.onErrorContainer
                            )

                            urgent -> StatusPill(
                                text = stringResource(R.string.task_urgent),
                                container = MaterialTheme.colorScheme.tertiaryContainer,
                                content = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(courseColor ?: MaterialTheme.colorScheme.outline)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item.courseName ?: stringResource(R.string.task_no_course),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = DateTimeUtils.formatDeadline(task.deadline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = relativeTimeText(relative),
                            style = MaterialTheme.typography.labelMedium,
                            color = relativeTimeColor(relative)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        PriorityBadge(priority = task.priority)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    container: Color,
    content: Color
) {
    Surface(
        color = container,
        contentColor = content,
        shape = CircleShape
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun PriorityBadge(priority: Priority) {
    val (container, content) = when (priority) {
        Priority.LOW -> MaterialTheme.colorScheme.secondaryContainer to
            MaterialTheme.colorScheme.onSecondaryContainer

        Priority.MEDIUM -> MaterialTheme.colorScheme.surfaceVariant to
            MaterialTheme.colorScheme.onSurfaceVariant

        Priority.HIGH -> MaterialTheme.colorScheme.errorContainer to
            MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = priorityLabel(priority),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun priorityLabel(priority: Priority): String = stringResource(
    when (priority) {
        Priority.LOW -> R.string.task_priority_low
        Priority.MEDIUM -> R.string.task_priority_medium
        Priority.HIGH -> R.string.task_priority_high
    }
)

@Composable
private fun relativeTimeText(relative: RelativeTime): String = when (relative) {
    RelativeTime.Completed -> stringResource(R.string.task_completed)
    RelativeTime.DueNow -> stringResource(R.string.task_due_now)
    is RelativeTime.MinutesLeft ->
        pluralStringResource(R.plurals.task_minutes_left, relative.minutes, relative.minutes)

    is RelativeTime.HoursLeft ->
        pluralStringResource(R.plurals.task_hours_left, relative.hours, relative.hours)

    is RelativeTime.DaysLeft ->
        pluralStringResource(R.plurals.task_days_left, relative.days, relative.days)

    is RelativeTime.OverdueMinutes ->
        pluralStringResource(R.plurals.task_overdue_minutes, relative.minutes, relative.minutes)

    is RelativeTime.OverdueHours ->
        pluralStringResource(R.plurals.task_overdue_hours, relative.hours, relative.hours)

    is RelativeTime.OverdueDays ->
        pluralStringResource(R.plurals.task_overdue_days, relative.days, relative.days)
}

@Composable
private fun relativeTimeColor(relative: RelativeTime): Color = when (relative) {
    is RelativeTime.OverdueMinutes,
    is RelativeTime.OverdueHours,
    is RelativeTime.OverdueDays -> MaterialTheme.colorScheme.error

    is RelativeTime.MinutesLeft,
    is RelativeTime.HoursLeft -> MaterialTheme.colorScheme.tertiary

    else -> MaterialTheme.colorScheme.onSurfaceVariant
}
