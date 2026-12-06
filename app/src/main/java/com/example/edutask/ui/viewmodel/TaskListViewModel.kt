package com.example.edutask.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.model.TaskWithCourse
import com.example.edutask.data.repository.CourseRepository
import com.example.edutask.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskStatusFilter {
    ALL,
    INCOMPLETE,
    COMPLETED
}

sealed interface CourseFilter {
    data object All : CourseFilter
    data object NoCourse : CourseFilter
    data class Selected(val courseId: Long) : CourseFilter
}

data class TaskListUiState(
    val tasks: List<TaskWithCourse> = emptyList(),
    val courses: List<Course> = emptyList(),
    val query: String = "",
    val statusFilter: TaskStatusFilter = TaskStatusFilter.ALL,
    val courseFilter: CourseFilter = CourseFilter.All,
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean
        get() = !isLoading && tasks.isEmpty()
}

class TaskListViewModel(
    private val taskRepository: TaskRepository,
    courseRepository: CourseRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val statusFilter = MutableStateFlow(TaskStatusFilter.ALL)
    private val courseFilter = MutableStateFlow<CourseFilter>(CourseFilter.All)

    val uiState: StateFlow<TaskListUiState> = combine(
        taskRepository.observeTasks(),
        courseRepository.observeAll(),
        query,
        statusFilter,
        courseFilter
    ) { tasks, courses, currentQuery, currentStatus, currentCourse ->
        TaskListUiState(
            tasks = filterTasks(tasks, currentQuery, currentStatus, currentCourse),
            courses = courses,
            query = currentQuery,
            statusFilter = currentStatus,
            courseFilter = currentCourse,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskListUiState()
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setStatusFilter(value: TaskStatusFilter) {
        statusFilter.value = value
    }

    fun setCourseFilter(value: CourseFilter) {
        courseFilter.value = value
    }

    fun toggleCompleted(item: TaskWithCourse, completed: Boolean) {
        viewModelScope.launch {
            taskRepository.setCompleted(item.task.id, completed)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            taskRepository.delete(taskId)
        }
    }

    private fun filterTasks(
        tasks: List<TaskWithCourse>,
        query: String,
        status: TaskStatusFilter,
        course: CourseFilter
    ): List<TaskWithCourse> {
        val keyword = query.trim()
        return tasks.filter { item ->
            val matchesQuery = keyword.isEmpty() ||
                item.task.title.contains(keyword, ignoreCase = true)
            val matchesStatus = when (status) {
                TaskStatusFilter.ALL -> true
                TaskStatusFilter.INCOMPLETE -> !item.task.isCompleted
                TaskStatusFilter.COMPLETED -> item.task.isCompleted
            }
            val matchesCourse = when (course) {
                CourseFilter.All -> true
                CourseFilter.NoCourse -> item.task.courseId == null
                is CourseFilter.Selected -> item.task.courseId == course.courseId
            }
            matchesQuery && matchesStatus && matchesCourse
        }
    }
}
