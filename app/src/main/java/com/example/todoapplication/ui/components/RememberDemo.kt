package com.example.todoapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.todoapplication.R

@Composable
fun RememberDemo_FilterBar(
    modifier: Modifier = Modifier,
    query: String,
    hideCompleted: Boolean,
    onQueryChange: (String) -> Unit,
    onHideCompletedChange: (Boolean) -> Unit,
    onClear: () -> Unit
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = {
                Text(text = stringResource(R.string.search_tasks))
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = hideCompleted,
                    onCheckedChange = { onHideCompletedChange(it) }
                )
                Text(text = stringResource(R.string.hide_completed))
            }

            TextButton(onClick = onClear) {
                Text(text = stringResource(R.string.clear))
            }
        }
    }
}