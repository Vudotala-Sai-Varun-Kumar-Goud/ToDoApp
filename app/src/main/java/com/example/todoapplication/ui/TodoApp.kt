package com.example.todoapplication.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoapplication.R
import com.example.todoapplication.ui.navigation.*
import com.example.todoapplication.ui.theme.TodoTheme
import com.example.todoapplication.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(vm: TaskViewModel) {
    TodoTheme {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()
        val currentRoute = backStack?.destination?.route ?: Destination.Tasks.route

        val currentDestination = when (currentRoute) {
            Destination.Completed.route -> Destination.Completed
            Destination.Settings.route -> Destination.Settings
            Destination.AddEdit.route -> Destination.AddEdit
            else -> Destination.Tasks
        }

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    drawerItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(stringResource(item.titleRes)) },
                            selected = currentRoute == item.route,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(item.route) {
                                    launchSingleTop = true
                                    popUpTo(Destination.Tasks.route) { inclusive = false }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) }
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(stringResource(currentDestination.titleRes)) },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = null)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (currentDestination.showInBottom) {
                        NavigationBar {
                            bottomItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            launchSingleTop = true
                                            popUpTo(Destination.Tasks.route) { inclusive = false }
                                        }
                                    },
                                    icon = { Icon(item.icon, contentDescription = null) },
                                    label = { Text(stringResource(item.titleRes)) }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute == Destination.Tasks.route || currentRoute == Destination.Completed.route) {
                        FloatingActionButton(
                            containerColor = colorResource(R.color.fab),
                            onClick = { navController.navigate(Destination.AddEdit.route) }
                        ) {
                            Text("+")
                        }
                    }
                }
            ) { padding ->
                Surface(Modifier.padding(padding)) {
                    AppNavGraph(navController = navController, vm = vm)
                }
            }
        }
    }
}