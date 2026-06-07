package com.example.todoapplication.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.todoapplication.R

/**
 * rememberSaveable() is used for IMPORTANT UI state.
 * Example: Add Task draft should survive rotation.
 *
 * NOTE: Create this file ONLY if your project uses this composable.
 */
@Composable
fun RememberSaveableDemo_TaskDraft(
    modifier: Modifier = Modifier,
    onDraftChanged: (title: String, desc: String, priority: String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf("Normal") }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = stringResource(R.string.draft_title),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    onDraftChanged(title, desc, priority)
                },
                label = { Text(stringResource(R.string.draft_task_title)) },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = desc,
                onValueChange = {
                    desc = it
                    onDraftChanged(title, desc, priority)
                },
                label = { Text(stringResource(R.string.draft_task_description)) },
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
                    label = { Text(stringResource(R.string.priority_low)) }
                )

                FilterChip(
                    selected = priority == "Normal",
                    onClick = {
                        priority = "Normal"
                        onDraftChanged(title, desc, priority)
                    },
                    label = { Text(stringResource(R.string.priority_normal)) }
                )

                FilterChip(
                    selected = priority == "High",
                    onClick = {
                        priority = "High"
                        onDraftChanged(title, desc, priority)
                    },
                    label = { Text(stringResource(R.string.priority_high)) }
                )
            }

            Text(
                text = stringResource(R.string.draft_note),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}