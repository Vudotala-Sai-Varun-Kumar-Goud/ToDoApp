package com.example.todoapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * remember() is used for TEMP UI state.
 * Example: Filter/search on tasks screen.
 * It will reset on configuration changes (rotation) and process recreation.
 */
@Composable
fun RememberDemo_FilterBar(
    modifier: Modifier = Modifier,
    onQueryChange: (String) -> Unit,
    onHideCompletedChange: (Boolean) -> Unit
) {
    var query by remember { mutableStateOf("") }              // ✅ remember()
    var hideCompleted by remember { mutableStateOf(false) }   // ✅ remember()

    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onQueryChange(it)
                },
                label = { Text("Search tasks") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AssistChip(
                    onClick = {
                        hideCompleted = !hideCompleted
                        onHideCompletedChange(hideCompleted)
                    },
                    label = { Text(if (hideCompleted) "Completed hidden" else "Hide completed") }
                )

                AssistChip(
                    onClick = {
                        query = ""
                        hideCompleted = false
                        onQueryChange("")
                        onHideCompletedChange(false)
                    },
                    label = { Text("Clear") }
                )
            }

            Text(
                text = "Note: This filter uses remember(), so it resets on rotation.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
