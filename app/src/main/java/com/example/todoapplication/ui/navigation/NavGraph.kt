package com.example.todoapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.todoapplication.data.preferences.SettingsRepository
import com.example.todoapplication.data.repo.AuthRepository
import com.example.todoapplication.ui.screens.add.AddEditTaskScreen
import com.example.todoapplication.ui.screens.auth.LoginScreen
import com.example.todoapplication.ui.screens.auth.RegisterScreen
import com.example.todoapplication.ui.screens.settings.SettingsScreen
import com.example.todoapplication.ui.screens.tasks.TasksScreen
import com.example.todoapplication.viewmodel.TaskViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    vm: TaskViewModel,
    settingsRepo: SettingsRepository,
    authRepository: AuthRepository,
    sortOption: SortOption = SortOption.NEWEST_FIRST
) {
    val isLoggedIn by settingsRepo.isLoggedInFlow.collectAsState(initial = null)

    // Wait until auth state is known
    if (isLoggedIn == null) return

    val startDestination = if (isLoggedIn == true) {
        Destination.Tasks.route
    } else {
        Destination.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destination.Login.route) {
            LoginScreen(
                authRepository = authRepository,
                settingsRepo = settingsRepo,
                onLoginSuccess = {
                    navController.navigate(Destination.Tasks.route) {
                        popUpTo(Destination.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Destination.Register.route)
                }
            )
        }

        composable(Destination.Register.route) {
            RegisterScreen(
                authRepository = authRepository,
                onRegisterSuccess = {
                    navController.navigate(Destination.Login.route) {
                        popUpTo(Destination.Register.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Destination.Tasks.route) {
            TasksScreen(
                vm = vm,
                showCompleted = false,
                sortOption = sortOption,
                onEditTask = { taskId ->
                    navController.navigate(Destination.AddEdit.createRoute(taskId))
                }
            )
        }

        composable(Destination.Completed.route) {
            TasksScreen(
                vm = vm,
                showCompleted = true,
                sortOption = sortOption,
                onEditTask = { taskId ->
                    navController.navigate(Destination.AddEdit.createRoute(taskId))
                }
            )
        }

        composable(Destination.Settings.route) {
            SettingsScreen(
                settingsRepo = settingsRepo,
                onLogoutClick = {
                    navController.navigate(Destination.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Destination.AddEdit.route,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L

            AddEditTaskScreen(
                vm = vm,
                taskId = if (taskId == -1L) null else taskId,
                onDone = { navController.popBackStack() }
            )
        }
    }
}