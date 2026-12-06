package com.example.edutask.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutask.data.local.model.TaskWithCourse
import com.example.edutask.data.repository.TaskRepository
import com.example.edutask.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

data class SummaryUiState(
    val todayTasks: List<TaskWithCourse> = emptyList(),
    val todayCount: Int = 0,
    val weekCount: Int = 0,
    val overdueCount: Int = 0,
    val activeCount: Int = 0,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean
        get() = !isLoading && activeCount == 0 && todayCount == 0 &&
            weekCount == 0 && overdueCount == 0
}

class SummaryViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    val uiState: StateFlow<SummaryUiState> = taskRepository
        .observeTasks()
        .map(::toSummary)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SummaryUiState()
        )

    private fun toSummary(tasks: List<TaskWithCourse>): SummaryUiState {
        val now = DateTimeUtils.now()
        val startToday = DateTimeUtils.startOfToday()
        val endToday = DateTimeUtils.endOfToday()
        val endWeek = now + 7L * 24L * 60L * 60L * 1000L

        val incomplete = tasks.filter { !it.task.isCompleted }
        val todayTasks = incomplete
            .filter { it.task.deadline in startToday until endToday }
            .sortedBy { it.task.deadline }
        val weekCount = incomplete.count { it.task.deadline in now until endWeek }
        val overdueCount = tasks.count {
            !it.task.isCompleted && it.task.deadline < now
        }

        return SummaryUiState(
            todayTasks = todayTasks,
            todayCount = todayTasks.size,
            weekCount = weekCount,
            overdueCount = overdueCount,
            activeCount = incomplete.size,
            isLoading = false
        )
    }

    fun setCompleted(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            taskRepository.setCompleted(taskId, completed)
        }
    }
}
