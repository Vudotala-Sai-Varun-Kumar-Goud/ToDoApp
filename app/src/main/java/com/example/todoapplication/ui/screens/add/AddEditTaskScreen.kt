package com.example.todoapplication.ui.screens.add

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.todoapplication.R
import com.example.todoapplication.validation.isDescriptionValid
import com.example.todoapplication.validation.isDueDateTimeValid
import com.example.todoapplication.validation.isReminderValid
import com.example.todoapplication.validation.isTitleValid
import com.example.todoapplication.validation.validateDescription
import com.example.todoapplication.validation.validateDueDateTime
import com.example.todoapplication.validation.validateReminder
import com.example.todoapplication.validation.validateTitle
import com.example.todoapplication.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun AddEditTaskScreen(
    vm: TaskViewModel,
    taskId: Long?,
    onDone: () -> Unit
) {
    LaunchedEffect(taskId) {
        if (taskId != null) {
            vm.loadTaskForEdit(taskId)
        } else {
            vm.resetDraft()
        }
    }

    val draft by vm.draft.collectAsState()
    val context = LocalContext.current

    // Track interaction to show validation only after user starts editing / saving
    var titleTouched by rememberSaveable { mutableStateOf(false) }
    var descriptionTouched by rememberSaveable { mutableStateOf(false) }
    var saveAttempted by rememberSaveable { mutableStateOf(false) }

    val dueDateText = remember(draft.dueDateTimeMillis) {
        draft.dueDateTimeMillis?.let { formatDate(it) }
            ?: context.getString(R.string.no_date_selected)
    }

    val dueTimeText = remember(draft.dueDateTimeMillis) {
        draft.dueDateTimeMillis?.let { formatTime(it) }
            ?: context.getString(R.string.no_time_selected)
    }

    // Validation errors from extension functions
    val titleError = draft.title.validateTitle(context)
    val descriptionError = draft.description.validateDescription(context)
    val dateTimeError = draft.dueDateTimeMillis.validateDueDateTime(context)
    val reminderError = draft.reminderEnabled.validateReminder(
        dueDateTimeMillis = draft.dueDateTimeMillis,
        context = context
    )

    val showTitleError = (titleTouched || saveAttempted) && titleError != null
    val showDescriptionError = (descriptionTouched || saveAttempted) && descriptionError != null
    val showDateTimeError = saveAttempted && dateTimeError != null
    val showReminderError = saveAttempted && reminderError != null

    val isFormValid =
        draft.title.isTitleValid() &&
                draft.description.isDescriptionValid() &&
                draft.dueDateTimeMillis.isDueDateTimeValid() &&
                draft.reminderEnabled.isReminderValid(draft.dueDateTimeMillis)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title
        OutlinedTextField(
            value = draft.title,
            onValueChange = {
                titleTouched = true
                vm.updateDraft(title = it)
            },
            label = { Text(stringResource(R.string.task_title)) },
            modifier = Modifier.fillMaxWidth(),
            isError = showTitleError,
            supportingText = {
                if (showTitleError) {
                    Text(titleError.orEmpty())
                } else {
                    Text(stringResource(R.string.title_helper_text))
                }
            },
            singleLine = true
        )

        // Description
        OutlinedTextField(
            value = draft.description,
            onValueChange = {
                descriptionTouched = true
                vm.updateDraft(desc = it)
            },
            label = { Text(stringResource(R.string.task_description)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5,
            isError = showDescriptionError,
            supportingText = {
                if (showDescriptionError) {
                    Text(descriptionError.orEmpty())
                } else {
                    Text("${draft.description.trim().length}/200")
                }
            }
        )

        // Priority
        Text(stringResource(R.string.priority))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = draft.priority == "Low",
                onClick = { vm.updateDraft(priority = "Low") },
                label = { Text(stringResource(R.string.priority_low)) }
            )

            FilterChip(
                selected = draft.priority == "Normal",
                onClick = { vm.updateDraft(priority = "Normal") },
                label = { Text(stringResource(R.string.priority_normal)) }
            )

            FilterChip(
                selected = draft.priority == "High",
                onClick = { vm.updateDraft(priority = "High") },
                label = { Text(stringResource(R.string.priority_high)) }
            )
        }

        // Due date
        OutlinedButton(
            onClick = {
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = draft.dueDateTimeMillis ?: System.currentTimeMillis()
                }

                val dialog = DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        vm.updateDraftDate(year, month, dayOfMonth)
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                )

                // Prevent selecting past dates
                dialog.datePicker.minDate = System.currentTimeMillis() - 1000
                dialog.show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("${stringResource(R.string.due_date)}: $dueDateText")
        }

        // Due time
        OutlinedButton(
            onClick = {
                val currentDraftMillis = draft.dueDateTimeMillis ?: System.currentTimeMillis()
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = currentDraftMillis
                }

                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        val selectedCalendar = Calendar.getInstance().apply {
                            timeInMillis = draft.dueDateTimeMillis ?: System.currentTimeMillis()
                            set(Calendar.HOUR_OF_DAY, hourOfDay)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }

                        val now = Calendar.getInstance()

                        val isToday =
                            selectedCalendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                    selectedCalendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)

                        if (isToday && selectedCalendar.timeInMillis < now.timeInMillis) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.invalid_past_time),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            vm.updateDraftTime(hourOfDay, minute)
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    false
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("${stringResource(R.string.due_time)}: $dueTimeText")
        }

        if (showDateTimeError) {
            Text(
                text = dateTimeError.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Reminder
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(stringResource(R.string.enable_reminder))
            Switch(
                checked = draft.reminderEnabled,
                onCheckedChange = { vm.updateDraft(reminderEnabled = it) }
            )
        }

        if (showReminderError) {
            Text(
                text = reminderError.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Action buttons
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = isFormValid,
                onClick = {
                    saveAttempted = true

                    if (isFormValid) {
                        vm.saveDraft(onSaved = onDone)
                    } else {
                        Toast.makeText(
                            context,
                            context.getString(R.string.fix_validation_errors),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            ) {
                Text(stringResource(R.string.save))
            }

            OutlinedButton(onClick = onDone) {
                Text(stringResource(R.string.cancel))
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(millis)
}

private fun formatTime(millis: Long): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(millis)
}