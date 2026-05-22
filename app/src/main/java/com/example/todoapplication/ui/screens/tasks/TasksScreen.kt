package com.example.todoapplication.ui.screens.tasks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todoapplication.ui.components.EmptyState
import com.example.todoapplication.ui.components.RememberDemo_FilterBar
import com.example.todoapplication.ui.components.TaskRow
import com.example.todoapplication.viewmodel.TaskViewModel
import androidx.compose.ui.unit.dp
@Composable
fun TasksScreen(vm: TaskViewModel, showCompleted: Boolean) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }               // this can be remember
    var hideCompleted by remember { mutableStateOf(false) }    // remember

    val baseList = if (showCompleted) state.completed else state.active

    val filtered = baseList
        .asSequence()
        .filter { task ->
            val matchesQuery = query.isBlank() ||
                    task.title.contains(query, ignoreCase = true) ||
                    task.description.contains(query, ignoreCase = true)

            val matchesCompletedRule =
                if (hideCompleted) !task.isDone else true

            matchesQuery && matchesCompletedRule
        }
        .toList()

    Column(Modifier.fillMaxSize()) {

        RememberDemo_FilterBar(
            modifier = Modifier.padding(12.dp),
            onQueryChange = { query = it },
            onHideCompletedChange = { hideCompleted = it }
        )

        if (filtered.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn {
                items(filtered) { task ->
                    TaskRow(task = task, onToggle = { vm.toggleDone(task) })
                }
            }
        }
    }
}
