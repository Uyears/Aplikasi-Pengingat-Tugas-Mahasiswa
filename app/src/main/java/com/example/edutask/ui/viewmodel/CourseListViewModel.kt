package com.example.edutask.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.edutask.data.local.entity.Course
import com.example.edutask.data.local.model.CourseWithTaskCount
import com.example.edutask.data.repository.CourseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CourseListUiState(
    val courses: List<CourseWithTaskCount> = emptyList(),
    val isLoading: Boolean = true
) {
    val isEmpty: Boolean get() = !isLoading && courses.isEmpty()
}

class CourseListViewModel(
    private val courseRepository: CourseRepository
) : ViewModel() {

    val uiState: StateFlow<CourseListUiState> = courseRepository
        .observeAllWithTaskCount()
        .map { CourseListUiState(courses = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CourseListUiState()
        )

    fun delete(course: Course) {
        viewModelScope.launch {
            courseRepository.delete(course)
        }
    }
}
