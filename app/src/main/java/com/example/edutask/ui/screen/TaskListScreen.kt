package com.example.edutask.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.edutask.R
import com.example.edutask.notification.ExactAlarmUtils
import com.example.edutask.ui.component.EmptyState
import com.example.edutask.ui.component.TaskCard
import com.example.edutask.ui.viewmodel.CourseFilter
import com.example.edutask.ui.viewmodel.TaskListViewModel
import com.example.edutask.ui.viewmodel.TaskStatusFilter

@Composable
fun TaskListScreen(
    viewModel: TaskListViewModel,
    onTaskClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var courseMenuExpanded by remember { mutableStateOf(false) }
    var exactAlarmAllowed by remember {
        mutableStateOf(ExactAlarmUtils.canScheduleExactAlarms(context))
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        exactAlarmAllowed = ExactAlarmUtils.canScheduleExactAlarms(context)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.tasks_search_hint)) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuery("") }) {
                            Icon(
                                Icons.Filled.Clear,
                                contentDescription = stringResource(R.string.action_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.statusFilter == TaskStatusFilter.ALL,
                    onClick = { viewModel.setStatusFilter(TaskStatusFilter.ALL) },
                    label = { Text(stringResource(R.string.filter_all)) }
                )
                FilterChip(
                    selected = state.statusFilter == TaskStatusFilter.INCOMPLETE,
                    onClick = { viewModel.setStatusFilter(TaskStatusFilter.INCOMPLETE) },
                    label = { Text(stringResource(R.string.filter_incomplete)) }
                )
                FilterChip(
                    selected = state.statusFilter == TaskStatusFilter.COMPLETED,
                    onClick = { viewModel.setStatusFilter(TaskStatusFilter.COMPLETED) },
                    label = { Text(stringResource(R.string.filter_completed)) }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Box {
                AssistChip(
                    onClick = { courseMenuExpanded = true },
                    label = { Text(courseFilterLabel(state.courseFilter, state.courses)) },
                    trailingIcon = {
                        Icon(
                            Icons.Filled.ArrowDropDown,
                            contentDescription = null
                        )
                    }
                )
                DropdownMenu(
                    expanded = courseMenuExpanded,
                    onDismissRequest = { courseMenuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_course_all)) },
                        onClick = {
                            viewModel.setCourseFilter(CourseFilter.All)
                            courseMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.filter_no_course)) },
                        onClick = {
                            viewModel.setCourseFilter(CourseFilter.NoCourse)
                            courseMenuExpanded = false
                        }
                    )
                    state.courses.forEach { course ->
                        DropdownMenuItem(
                            text = { Text(course.name) },
                            onClick = {
                                viewModel.setCourseFilter(
                                    CourseFilter.Selected(course.id)
                                )
                                courseMenuExpanded = false
                            }
                        )
                    }
                }
            }

            if (!exactAlarmAllowed) {
                Spacer(modifier = Modifier.height(8.dp))
                ExactAlarmBanner(
                    onOpenSettings = { ExactAlarmUtils.openExactAlarmSettings(context) }
                )
            }
        }

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.isEmpty -> {
                val isFiltered = state.query.isNotBlank() ||
                    state.statusFilter != TaskStatusFilter.ALL ||
                    state.courseFilter != CourseFilter.All
                EmptyState(
                    title = stringResource(
                        if (isFiltered) {
                            R.string.tasks_no_results_title
                        } else {
                            R.string.tasks_empty_title
                        }
                    ),
                    message = stringResource(
                        if (isFiltered) {
                            R.string.tasks_no_results_message
                        } else {
                            R.string.tasks_empty_message
                        }
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = state.tasks, key = { it.task.id }) { item ->
                        TaskCard(
                            item = item,
                            onClick = { onTaskClick(item.task.id) },
                            onCheckedChange = { checked ->
                                viewModel.toggleCompleted(item, checked)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExactAlarmBanner(onOpenSettings: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.exact_alarm_banner),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onOpenSettings) {
                Text(stringResource(R.string.action_open_settings))
            }
        }
    }
}

@Composable
private fun courseFilterLabel(
    filter: CourseFilter,
    courses: List<com.example.edutask.data.local.entity.Course>
): String = when (filter) {
    CourseFilter.All -> stringResource(R.string.filter_course_all)
    CourseFilter.NoCourse -> stringResource(R.string.filter_no_course)
    is CourseFilter.Selected -> courses.firstOrNull { it.id == filter.courseId }?.name
        ?: stringResource(R.string.filter_course_all)
}
