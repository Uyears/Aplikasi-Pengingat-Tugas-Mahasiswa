package com.example.edutask.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.edutask.R
import com.example.edutask.di.AppContainer
import com.example.edutask.ui.screen.CourseEditorScreen
import com.example.edutask.ui.screen.CourseListScreen
import com.example.edutask.ui.screen.SummaryScreen
import com.example.edutask.ui.screen.TaskEditorScreen
import com.example.edutask.ui.screen.TaskListScreen
import com.example.edutask.ui.viewmodel.CourseEditorViewModel
import com.example.edutask.ui.viewmodel.CourseListViewModel
import com.example.edutask.ui.viewmodel.SummaryViewModel
import com.example.edutask.ui.viewmodel.TaskEditorViewModel
import com.example.edutask.ui.viewmodel.TaskListViewModel
import com.example.edutask.ui.viewmodel.ViewModelFactory

object Routes {
    const val TASKS = "tasks"
    const val COURSES = "courses"
    const val SUMMARY = "summary"
    const val TASK_EDITOR = "task_editor"
    const val COURSE_EDITOR = "course_editor"

    const val ARG_TASK_ID = "taskId"
    const val ARG_COURSE_ID = "courseId"

    fun taskEditor(taskId: Long = -1L): String =
        if (taskId > 0L) "$TASK_EDITOR?$ARG_TASK_ID=$taskId" else TASK_EDITOR

    fun courseEditor(courseId: Long = -1L): String =
        if (courseId > 0L) "$COURSE_EDITOR?$ARG_COURSE_ID=$courseId" else COURSE_EDITOR
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduTaskApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(container)
    val context = LocalContext.current
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }
        LaunchedEffect(Unit) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = currentRoute in setOf(Routes.TASKS, Routes.COURSES, Routes.SUMMARY)
    val isTaskEditor = currentRoute?.startsWith(Routes.TASK_EDITOR) == true
    val isCourseEditor = currentRoute?.startsWith(Routes.COURSE_EDITOR) == true
    val isEditor = isTaskEditor || isCourseEditor

    val title = when {
        currentRoute == Routes.TASKS -> stringResource(R.string.tasks_title)
        currentRoute == Routes.COURSES -> stringResource(R.string.courses_title)
        currentRoute == Routes.SUMMARY -> stringResource(R.string.summary_title)
        isTaskEditor -> {
            val taskId = backStackEntry?.arguments?.getLong(Routes.ARG_TASK_ID) ?: -1L
            if (taskId > 0L) {
                stringResource(R.string.task_editor_title_edit)
            } else {
                stringResource(R.string.task_editor_title_new)
            }
        }
        isCourseEditor -> {
            val courseId = backStackEntry?.arguments?.getLong(Routes.ARG_COURSE_ID) ?: -1L
            if (courseId > 0L) {
                stringResource(R.string.course_editor_title_edit)
            } else {
                stringResource(R.string.course_editor_title_new)
            }
        }
        else -> stringResource(R.string.app_name)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (isEditor) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    BottomNavItem(
                        label = stringResource(R.string.nav_tasks),
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        selected = currentRoute == Routes.TASKS,
                        onClick = { navigateTopLevel(navController, Routes.TASKS) }
                    )
                    BottomNavItem(
                        label = stringResource(R.string.nav_courses),
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        selected = currentRoute == Routes.COURSES,
                        onClick = { navigateTopLevel(navController, Routes.COURSES) }
                    )
                    BottomNavItem(
                        label = stringResource(R.string.nav_summary),
                        icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        selected = currentRoute == Routes.SUMMARY,
                        onClick = { navigateTopLevel(navController, Routes.SUMMARY) }
                    )
                }
            }
        },
        floatingActionButton = {
            when (currentRoute) {
                Routes.TASKS -> FloatingActionButton(
                    onClick = { navController.navigate(Routes.taskEditor()) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_add_task)
                    )
                }

                Routes.COURSES -> FloatingActionButton(
                    onClick = { navController.navigate(Routes.courseEditor()) }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.action_add_course)
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TASKS,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Routes.TASKS) {
                val viewModel: TaskListViewModel = viewModel(factory = factory)
                TaskListScreen(
                    viewModel = viewModel,
                    onTaskClick = { taskId ->
                        navController.navigate(Routes.taskEditor(taskId))
                    }
                )
            }
            composable(
                route = "${Routes.TASK_EDITOR}?${Routes.ARG_TASK_ID}={${Routes.ARG_TASK_ID}}",
                arguments = listOf(
                    navArgument(Routes.ARG_TASK_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) {
                val viewModel: TaskEditorViewModel = viewModel(factory = factory)
                TaskEditorScreen(
                    viewModel = viewModel,
                    onSaved = { navController.popBackStack() },
                    onAddCourse = {
                        navController.navigate(Routes.courseEditor())
                    }
                )
            }
            composable(Routes.COURSES) {
                val viewModel: CourseListViewModel = viewModel(factory = factory)
                CourseListScreen(
                    viewModel = viewModel,
                    onCourseClick = { courseId ->
                        navController.navigate(Routes.courseEditor(courseId))
                    }
                )
            }
            composable(
                route = "${Routes.COURSE_EDITOR}?${Routes.ARG_COURSE_ID}={${Routes.ARG_COURSE_ID}}",
                arguments = listOf(
                    navArgument(Routes.ARG_COURSE_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) {
                val viewModel: CourseEditorViewModel = viewModel(factory = factory)
                CourseEditorScreen(
                    viewModel = viewModel,
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.SUMMARY) {
                val viewModel: SummaryViewModel = viewModel(factory = factory)
                SummaryScreen(
                    viewModel = viewModel,
                    onTaskClick = { taskId ->
                        navController.navigate(Routes.taskEditor(taskId))
                    }
                )
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    label: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        label = { Text(label) }
    )
}

private fun navigateTopLevel(
    navController: androidx.navigation.NavController,
    route: String
) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
