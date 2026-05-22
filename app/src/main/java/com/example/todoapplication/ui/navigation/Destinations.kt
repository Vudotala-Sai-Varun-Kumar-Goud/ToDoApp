package com.example.todoapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.todoapplication.R

sealed class Destination(
    val route: String,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
    val showInBottom: Boolean = true,
    val showInDrawer: Boolean = true
) {
    data object Tasks : Destination("tasks", R.string.title_tasks, Icons.Filled.List)
    data object Completed : Destination("completed", R.string.title_completed, Icons.Filled.CheckCircle)
    data object Settings : Destination("settings", R.string.title_settings, Icons.Filled.Settings)

    data object AddEdit : Destination(
        "addEdit",
        R.string.title_add_task,
        Icons.Filled.List,
        showInBottom = false,
        showInDrawer = false
    )
}

val drawerItems = listOf(Destination.Tasks, Destination.Completed, Destination.Settings)
val bottomItems = listOf(Destination.Tasks, Destination.Completed, Destination.Settings)