package com.example.edutask.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.edutask.di.AppContainer

/**
 * Factory manual menggantikan Hilt: semua ViewModel menerima dependency dari
 * [AppContainer] dan (bila perlu) SavedStateHandle untuk argumen navigasi.
 */
class ViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        val savedStateHandle = extras.createSavedStateHandle()
        return when {
            modelClass.isAssignableFrom(TaskListViewModel::class.java) ->
                TaskListViewModel(
                    container.taskRepository,
                    container.courseRepository
                ) as T

            modelClass.isAssignableFrom(TaskEditorViewModel::class.java) ->
                TaskEditorViewModel(
                    savedStateHandle,
                    container.taskRepository,
                    container.courseRepository
                ) as T

            modelClass.isAssignableFrom(CourseListViewModel::class.java) ->
                CourseListViewModel(container.courseRepository) as T

            modelClass.isAssignableFrom(CourseEditorViewModel::class.java) ->
                CourseEditorViewModel(
                    savedStateHandle,
                    container.courseRepository
                ) as T

            modelClass.isAssignableFrom(SummaryViewModel::class.java) ->
                SummaryViewModel(container.taskRepository) as T

            else -> error("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
