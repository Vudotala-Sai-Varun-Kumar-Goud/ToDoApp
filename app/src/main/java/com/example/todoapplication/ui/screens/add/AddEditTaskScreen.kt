package com.example.todoapplication.ui.screens.add

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.todoapplication.R

@Composable
fun AddEditTaskScreen(
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }

    // ✅ Validation state
    var showTitleError by rememberSaveable { mutableStateOf(false) }

    // ✅ Derived validity
    val isTitleValid = title.trim().isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                if (showTitleError) showTitleError = it.trim().isEmpty()
            },
            label = { Text(stringResource(R.string.task_title)) },
            modifier = Modifier.fillMaxWidth(),
            isError = showTitleError
        )

        // ✅ Error text under title field
        if (showTitleError) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Title cannot be empty",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text(stringResource(R.string.task_description)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            Button(
                enabled = isTitleValid, // ✅ prevents blank inserts
                onClick = {
                    Log.d("DB_DEBUG", "Save clicked: title='${title.trim()}', desc='${desc.trim()}'")

                    if (!isTitleValid) {
                        showTitleError = true
                        Log.d("DB_DEBUG", "Blocked insert: title is blank")
                        return@Button
                    }

                    // ✅ Trigger insert through navigation callback
                    onSave(title.trim(), desc.trim())
                }
            ) {
                Text(stringResource(R.string.save))
            }

            OutlinedButton(onClick = onCancel) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}
