package com.example.todoapplication.ui.screens.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.todoapplication.data.local.TaskEntity
import com.example.todoapplication.ui.components.EmptyState
import com.example.todoapplication.ui.components.RememberDemo_FilterBar
import com.example.todoapplication.ui.components.TaskRow
import com.example.todoapplication.ui.navigation.SortOption
import com.example.todoapplication.viewmodel.TaskViewModel

@Composable
fun TasksScreen(
    vm: TaskViewModel,
    showCompleted: Boolean,
    sortOption: SortOption,
    onEditTask: (Long) -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val selectionMode by vm.selectionMode.collectAsStateWithLifecycle()
    val selectedTaskIds by vm.selectedTaskIds.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var hideCompleted by rememberSaveable { mutableStateOf(false) }

    var showDeleteSelectedDialog by remember { mutableStateOf(false) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val baseList = if (showCompleted) state.completed else state.active

    val filtered: List<TaskEntity> = baseList
        .asSequence()
        .filter { task ->
            val q = query.trim()

            val matchesQuery =
                q.isBlank() ||
                        task.title.contains(q, ignoreCase = true) ||
                        task.description.contains(q, ignoreCase = true)

            val matchesCompletedRule =
                if (hideCompleted) !task.isDone else true

            matchesQuery && matchesCompletedRule
        }
        .toList()
        .sortedWith(sortComparator(sortOption))

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        RememberDemo_FilterBar(
            modifier = Modifier.padding(12.dp),
            query = query,
            hideCompleted = hideCompleted,
            onQueryChange = { query = it },
            onHideCompletedChange = { hideCompleted = it },
            onClear = {
                query = ""
                hideCompleted = false
            }
        )

        if (filtered.isNotEmpty()) {
            SelectionActionBar(
                selectionMode = selectionMode,
                selectedCount = selectedTaskIds.size,
                onStartSelection = { vm.startSelectionMode() },
                onCancelSelection = { vm.clearSelection() },
                onDeleteSelected = { showDeleteSelectedDialog = true },
                onDeleteAll = { showDeleteAllDialog = true }
            )
        }

        if (filtered.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn {
                items(filtered, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        isSelectionMode = selectionMode,
                        isSelected = selectedTaskIds.contains(task.id),
                        onSelect = { vm.toggleTaskSelection(task.id) },
                        onToggle = { vm.toggleDone(task) },
                        onEdit = { onEditTask(task.id) },
                        onDelete = { vm.deleteWithUndo(task) }
                    )
                }
            }
        }
    }

    if (showDeleteSelectedDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedDialog = false },
            title = { Text("Delete Selected Tasks") },
            text = { Text("Are you sure you want to delete the selected tasks?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteSelectedDialog = false
                        vm.deleteSelected(showCompleted)
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = {
                Text(
                    if (showCompleted) "Delete All Completed Tasks"
                    else "Delete All Tasks"
                )
            },
            text = {
                Text(
                    if (showCompleted) {
                        "Are you sure you want to delete all completed tasks?"
                    } else {
                        "Are you sure you want to delete all active tasks?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllDialog = false
                        vm.deleteAll(showCompleted)
                    }
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SelectionActionBar(
    selectionMode: Boolean,
    selectedCount: Int,
    onStartSelection: () -> Unit,
    onCancelSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    onDeleteAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectionMode) {
            Text(
                text = "Selected: $selectedCount",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            )

            OutlinedButton(onClick = onCancelSelection) {
                Text("Cancel")
            }

            Button(
                onClick = onDeleteSelected,
                enabled = selectedCount > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete Selected")
            }
        } else {
            OutlinedButton(onClick = onStartSelection) {
                Text("Select Tasks")
            }

            Button(
                onClick = onDeleteAll,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Delete All")
            }
        }
    }
}

private fun sortComparator(option: SortOption): Comparator<TaskEntity> =
    Comparator { a, b ->
        when (option) {
            SortOption.NEWEST_FIRST -> b.createdAt.compareTo(a.createdAt)
            SortOption.OLDEST_FIRST -> a.createdAt.compareTo(b.createdAt)
            SortOption.TITLE_AZ -> a.title.lowercase().compareTo(b.title.lowercase())
            SortOption.PRIORITY_HIGH_FIRST ->
                priorityRank(b.priority).compareTo(priorityRank(a.priority))
        }
    }

private fun priorityRank(priority: String): Int = when (priority) {
    "High" -> 3
    "Normal" -> 2
    "Low" -> 1
    else -> 0
}