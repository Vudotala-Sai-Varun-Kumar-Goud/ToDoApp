package com.example.todoapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.todoapplication.ui.screens.add.AddEditTaskScreen
import com.example.todoapplication.ui.screens.settings.SettingsScreen
import com.example.todoapplication.ui.screens.tasks.TasksScreen
import com.example.todoapplication.viewmodel.TaskViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    vm: TaskViewModel
) {
    NavHost(navController = navController, startDestination = Destination.Tasks.route) {

        composable(Destination.Tasks.route) {
            TasksScreen(vm = vm, showCompleted = false)
        }

        composable(Destination.Completed.route) {
            TasksScreen(vm = vm, showCompleted = true)
        }

        composable(Destination.Settings.route) {
            SettingsScreen()
        }

        composable(Destination.AddEdit.route) {
            AddEditTaskScreen(
                onSave = { title, desc ->
                    vm.addTask(title, desc)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }
    }
}