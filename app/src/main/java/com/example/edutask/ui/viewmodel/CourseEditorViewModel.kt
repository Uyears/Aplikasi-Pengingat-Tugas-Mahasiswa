package com.example.edutask.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.repository.CourseRepository
import com.example.edutask.ui.theme.CourseColorPalette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CourseEditorUiState(
    val courseId: Long = 0L,
    val name: String = "",
    val lecturer: String = "",
    val colorArgb: Int = CourseColorPalette.first(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val nameError: Boolean = false,
    val notFound: Boolean = false,
    val saveError: Boolean = false,
    val saved: Boolean = false
) {
    val isEditing: Boolean get() = courseId > 0L
}

class CourseEditorViewModel(
    savedStateHandle: SavedStateHandle,
    private val courseRepository: CourseRepository
) : ViewModel() {

    private val courseId: Long = savedStateHandle["courseId"] ?: -1L
    private val _uiState = MutableStateFlow(CourseEditorUiState(courseId = courseId))
    val uiState: StateFlow<CourseEditorUiState> = _uiState.asStateFlow()

    init {
        if (courseId > 0L) {
            loadCourse()
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadCourse() {
        viewModelScope.launch {
            val course = courseRepository.observeById(courseId).first()
            _uiState.update { state ->
                if (course == null) {
                    state.copy(isLoading = false, notFound = true)
                } else {
                    state.copy(
                        isLoading = false,
                        name = course.name,
                        lecturer = course.lecturer,
                        colorArgb = course.colorArgb
                    )
                }
            }
        }
    }

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, nameError = false) }
    }

    fun onLecturerChanged(value: String) {
        _uiState.update { it.copy(lecturer = value) }
    }

    fun onColorSelected(value: Int) {
        _uiState.update { it.copy(colorArgb = value) }
    }

    fun save() {
        val state = _uiState.value
        val name = state.name.trim()
        if (name.isEmpty()) {
            _uiState.update { it.copy(nameError = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, saveError = false) }
            runCatching {
                val existing = if (courseId > 0L) courseRepository.getById(courseId) else null
                val course = Course(
                    id = existing?.id ?: 0L,
                    name = name,
                    lecturer = state.lecturer.trim(),
                    colorArgb = state.colorArgb,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
                courseRepository.save(course)
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false, saveError = true) }
            }
        }
    }
}
