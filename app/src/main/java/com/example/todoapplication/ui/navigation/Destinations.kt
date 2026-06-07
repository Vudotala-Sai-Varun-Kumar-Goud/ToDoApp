package com.example.todoapplication.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PersonAdd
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
    // Auth screens
    data object Login : Destination(
        route = "login",
        titleRes = R.string.title_login,
        icon = Icons.Filled.Login,
        showInBottom = false,
        showInDrawer = false
    )

    data object Register : Destination(
        route = "register",
        titleRes = R.string.title_register,
        icon = Icons.Filled.PersonAdd,
        showInBottom = false,
        showInDrawer = false
    )

    // Main app screens
    data object Tasks : Destination(
        route = "tasks",
        titleRes = R.string.title_tasks,
        icon = Icons.Filled.List
    )

    data object Completed : Destination(
        route = "completed",
        titleRes = R.string.title_completed,
        icon = Icons.Filled.CheckCircle
    )

    data object Settings : Destination(
        route = "settings",
        titleRes = R.string.title_settings,
        icon = Icons.Filled.Settings
    )

    // Add / Edit task screen
    data object AddEdit : Destination(
        route = "addEdit?taskId={taskId}",
        titleRes = R.string.title_add_task,
        icon = Icons.Filled.List,
        showInBottom = false,
        showInDrawer = false
    ) {
        fun createRoute(taskId: Long?): String =
            if (taskId == null) "addEdit?taskId=-1"
            else "addEdit?taskId=$taskId"

        const val baseRoute: String = "addEdit"
    }
}

val drawerItems = listOf(
    Destination.Tasks,
    Destination.Completed,
    Destination.Settings
)

val bottomItems = listOf(
    Destination.Tasks,
    Destination.Completed,
    Destination.Settings
)