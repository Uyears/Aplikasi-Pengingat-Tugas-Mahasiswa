package com.example.edutask.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.entity.Priority
import com.example.edutask.data.local.entity.Task
import com.example.edutask.data.repository.CourseRepository
import com.example.edutask.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskEditorUiState(
    val taskId: Long = 0L,
    val title: String = "",
    val description: String = "",
    val courseId: Long? = null,
    val deadline: Long = System.currentTimeMillis() + 24L * 60L * 60L * 1000L,
    val priority: Priority = Priority.MEDIUM,
    val isCompleted: Boolean = false,
    val courses: List<Course> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val titleError: Boolean = false,
    val courseError: Boolean = false,
    val notFound: Boolean = false,
    val saveError: Boolean = false,
    val saved: Boolean = false
) {
    val isEditing: Boolean get() = taskId > 0L
}

class TaskEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    courseRepository: CourseRepository
) : ViewModel() {

    private val taskId: Long = savedStateHandle["taskId"] ?: -1L
    private val _uiState = MutableStateFlow(TaskEditorUiState(taskId = taskId))
    val uiState: StateFlow<TaskEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            courseRepository.observeAll().collect { courses ->
                _uiState.update { it.copy(courses = courses) }
            }
        }
        if (taskId > 0L) {
            loadTask()
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadTask() {
        viewModelScope.launch {
            val item = taskRepository.observeTask(taskId).first()
            _uiState.update { state ->
                if (item == null) {
                    state.copy(isLoading = false, notFound = true)
                } else {
                    state.copy(
                        isLoading = false,
                        title = item.task.title,
                        description = item.task.description,
                        courseId = item.task.courseId,
                        deadline = item.task.deadline,
                        priority = item.task.priority,
                        isCompleted = item.task.isCompleted
                    )
                }
            }
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, titleError = false) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun onCourseSelected(courseId: Long?) {
        _uiState.update { it.copy(courseId = courseId, courseError = false) }
    }

    fun onDeadlineChanged(value: Long) {
        _uiState.update { it.copy(deadline = value) }
    }

    fun onPriorityChanged(value: Priority) {
        _uiState.update { it.copy(priority = value) }
    }

    fun onCompletedChanged(value: Boolean) {
        _uiState.update { it.copy(isCompleted = value) }
    }

    fun save() {
        val state = _uiState.value
        val title = state.title.trim()
        val hasTitleError = title.isEmpty()
        val hasCourseError = state.courseId == null
        if (hasTitleError || hasCourseError) {
            _uiState.update {
                it.copy(titleError = hasTitleError, courseError = hasCourseError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = false) }
            runCatching {
                val existing = if (taskId > 0L) taskRepository.getTask(taskId) else null
                val now = System.currentTimeMillis()
                val task = Task(
                    id = existing?.id ?: 0L,
                    title = title,
                    description = state.description.trim(),
                    courseId = state.courseId,
                    deadline = state.deadline,
                    priority = state.priority,
                    isCompleted = state.isCompleted,
                    completedAt = if (state.isCompleted) {
                        existing?.completedAt ?: now
                    } else {
                        null
                    },
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
                taskRepository.save(task)
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false, saveError = true) }
            }
        }
    }

    fun delete() {
        if (taskId <= 0L) return
        viewModelScope.launch {
            taskRepository.delete(taskId)
            _uiState.update { it.copy(saved = true) }
        }
    }
}
