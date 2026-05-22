package com.example.todoapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * rememberSaveable() is used for IMPORTANT UI state.
 * Example: Add Task draft should survive rotation.
 */
@Composable
fun RememberSaveableDemo_TaskDraft(
    modifier: Modifier = Modifier,
    onDraftChanged: (title: String, desc: String, priority: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }       // ✅ rememberSaveable()
    var desc by rememberSaveable { mutableStateOf("") }        // ✅ rememberSaveable()
    var priority by rememberSaveable { mutableStateOf("Normal") } // ✅ rememberSaveable()

    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

            Text("Add Task Draft (rememberSaveable)", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    onDraftChanged(title, desc, priority)
                },
                label = { Text("Draft title") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = desc,
                onValueChange = {
                    desc = it
                    onDraftChanged(title, desc, priority)
                },
                label = { Text("Draft description") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = priority == "Low",
                    onClick = {
                        priority = "Low"
                        onDraftChanged(title, desc, priority)
                    },
                    label = { Text("Low") }
                )
                FilterChip(
                    selected = priority == "Normal",
                    onClick = {
                        priority = "Normal"
                        onDraftChanged(title, desc, priority)
                    },
                    label = { Text("Normal") }
                )
                FilterChip(
                    selected = priority == "High",
                    onClick = {
                        priority = "High"
                        onDraftChanged(title, desc, priority)
                    },
                    label = { Text("High") }
                )
            }

            Text(
                text = "Note: This draft uses rememberSaveable(), so it survives rotation.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
