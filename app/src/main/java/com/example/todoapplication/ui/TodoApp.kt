package com.example.todoapplication.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoapplication.R
import com.example.todoapplication.data.preferences.SettingsRepository
import com.example.todoapplication.data.repo.AuthRepository
import com.example.todoapplication.ui.navigation.*
import com.example.todoapplication.ui.theme.ToDoApplicationTheme
import com.example.todoapplication.viewmodel.TaskViewModel
import com.example.todoapplication.viewmodel.UiEvent
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(
    vm: TaskViewModel,
    settingsRepo: SettingsRepository,
    authRepository: AuthRepository
) {
    val darkMode by settingsRepo.darkModeFlow.collectAsState(initial = false)

    ToDoApplicationTheme(darkTheme = darkMode, dynamicColor = true) {
        val navController = rememberNavController()
        val backStack by navController.currentBackStackEntryAsState()

        val currentRoute = backStack?.destination?.route

        val allDestinations = listOf(
            Destination.Login,
            Destination.Register,
            Destination.Tasks,
            Destination.Completed,
            Destination.Settings,
            Destination.AddEdit
        )

        val currentDestination = allDestinations.firstOrNull { destination ->
            when (destination) {
                Destination.AddEdit -> currentRoute?.startsWith(Destination.AddEdit.baseRoute) == true
                else -> currentRoute == destination.route
            }
        }

        val showDrawer = currentDestination?.showInDrawer == true
        val showBottomBar = currentDestination?.showInBottom == true

        val isAuthScreen =
            currentDestination == Destination.Login || currentDestination == Destination.Register

        val showTopBar =
            currentDestination != null &&
                    !isAuthScreen &&
                    currentDestination != Destination.AddEdit

        val showFab =
            currentDestination == Destination.Tasks || currentDestination == Destination.Completed

        val showSortMenu =
            currentDestination == Destination.Tasks || currentDestination == Destination.Completed

        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(vm) {
            vm.events.collect { event ->
                when (event) {
                    is UiEvent.ShowUndoDelete -> {
                        val result = snackbarHostState.showSnackbar(
                            message = "Task deleted",
                            actionLabel = "Undo",
                            duration = SnackbarDuration.Short
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            vm.undoDelete()
                        }
                    }
                }
            }
        }

        var sortOption by rememberSaveable { mutableStateOf(SortOption.NEWEST_FIRST) }
        var sortMenuExpanded by remember { mutableStateOf(false) }

        val scaffoldContent: @Composable () -> Unit = {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (showTopBar) {
                        TopAppBar(
                            title = {
                                Text(text = stringResource(timeGreetingRes()))
                            },
                            navigationIcon = {
                                if (showDrawer) {
                                    IconButton(
                                        onClick = {
                                            scope.launch { drawerState.open() }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Menu,
                                            contentDescription = null
                                        )
                                    }
                                }
                            },
                            actions = {
                                if (showSortMenu) {
                                    IconButton(onClick = { sortMenuExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = null
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = sortMenuExpanded,
                                        onDismissRequest = { sortMenuExpanded = false }
                                    ) {
                                        SortOption.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(text = stringResource(option.labelRes))
                                                },
                                                onClick = {
                                                    sortOption = option
                                                    sortMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar {
                            bottomItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            launchSingleTop = true
                                            restoreState = true
                                            popUpTo(Destination.Tasks.route) {
                                                inclusive = false
                                                saveState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = null
                                        )
                                    },
                                    label = {
                                        Text(text = stringResource(item.titleRes))
                                    }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (showFab) {
                        FloatingActionButton(
                            containerColor = colorResource(R.color.fab),
                            onClick = {
                                vm.resetDraft()
                                navController.navigate(Destination.AddEdit.createRoute(null))
                            }
                        ) {
                            Text(text = "+")
                        }
                    }
                }
            ) { paddingValues ->
                Surface(
                    modifier = Modifier.padding(paddingValues),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(
                        navController = navController,
                        vm = vm,
                        settingsRepo = settingsRepo,
                        authRepository = authRepository,
                        sortOption = sortOption
                    )
                }
            }
        }

        if (showDrawer) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        drawerItems.forEach { item ->
                            NavigationDrawerItem(
                                label = { Text(text = stringResource(item.titleRes)) },
                                selected = currentRoute == item.route,
                                onClick = {
                                    scope.launch { drawerState.close() }
                                    navController.navigate(item.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                        popUpTo(Destination.Tasks.route) {
                                            inclusive = false
                                            saveState = true
                                        }
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = null) }
                            )
                        }
                    }
                }
            ) {
                scaffoldContent()
            }
        } else {
            scaffoldContent()
        }
    }
}

/** Greeting based on device time */
@StringRes
private fun timeGreetingRes(): Int {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> R.string.good_morning
        in 12..16 -> R.string.good_afternoon
        in 17..20 -> R.string.good_evening
        else -> R.string.good_night
    }
}
