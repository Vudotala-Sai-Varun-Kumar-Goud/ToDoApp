package com.example.todoapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapplication.data.local.TaskEntity
import com.example.todoapplication.data.repo.TaskRepository
import com.example.todoapplication.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

class TaskViewModel(
    private val repo: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    companion object {
        private const val TAG = "DB_DEBUG"
    }

    val uiState: StateFlow<TaskUiState> =
        combine(repo.active(), repo.completed()) { active, completed ->
            TaskUiState(active = active, completed = completed)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            TaskUiState()
        )

    private val _draft = MutableStateFlow(TaskDraftState())
    val draft: StateFlow<TaskDraftState> = _draft.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private var lastDeleted: TaskEntity? = null

    // ----------------------------
    // Multi-select state
    // ----------------------------
    private val _selectionMode = MutableStateFlow(false)
    val selectionMode: StateFlow<Boolean> = _selectionMode.asStateFlow()

    private val _selectedTaskIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedTaskIds: StateFlow<Set<Long>> = _selectedTaskIds.asStateFlow()

    fun startSelectionMode() {
        _selectionMode.value = true
    }

    fun clearSelection() {
        _selectionMode.value = false
        _selectedTaskIds.value = emptySet()
    }

    fun toggleTaskSelection(taskId: Long) {
        if (!_selectionMode.value) {
            _selectionMode.value = true
        }

        _selectedTaskIds.update { current ->
            if (current.contains(taskId)) current - taskId else current + taskId
        }

        if (_selectedTaskIds.value.isEmpty()) {
            _selectionMode.value = false
        }
    }

    fun deleteSelected(showCompleted: Boolean) = viewModelScope.launch {
        try {
            val idsToDelete = _selectedTaskIds.value.toList()
            if (idsToDelete.isEmpty()) return@launch

            val source = if (showCompleted) uiState.value.completed else uiState.value.active
            val tasksToDelete = source.filter { it.id in idsToDelete }

            tasksToDelete.forEach { reminderScheduler.cancel(it.id) }

            repo.deleteByIds(idsToDelete)
            clearSelection()

            Log.d(TAG, "Deleted selected tasks: $idsToDelete")
        } catch (e: Exception) {
            Log.e(TAG, "Delete selected failed", e)
        }
    }

    fun deleteAll(showCompleted: Boolean) = viewModelScope.launch {
        try {
            val tasksToDelete = if (showCompleted) uiState.value.completed else uiState.value.active
            if (tasksToDelete.isEmpty()) return@launch

            tasksToDelete.forEach { reminderScheduler.cancel(it.id) }

            if (showCompleted) {
                repo.deleteAllCompleted()
            } else {
                repo.deleteAllActive()
            }

            clearSelection()
            Log.d(TAG, "Deleted all tasks from current screen")
        } catch (e: Exception) {
            Log.e(TAG, "Delete all failed", e)
        }
    }

    fun resetDraft() {
        _draft.value = TaskDraftState()
    }

    fun updateDraft(
        title: String? = null,
        desc: String? = null,
        priority: String? = null,
        reminderEnabled: Boolean? = null
    ) {
        _draft.update {
            it.copy(
                title = title ?: it.title,
                description = desc ?: it.description,
                priority = priority ?: it.priority,
                reminderEnabled = reminderEnabled ?: it.reminderEnabled
            )
        }
    }

    fun updateDraftDate(year: Int, month: Int, dayOfMonth: Int) {
        val current = _draft.value.dueDateTimeMillis ?: System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = current
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        _draft.update { it.copy(dueDateTimeMillis = calendar.timeInMillis) }
    }

    fun updateDraftTime(hourOfDay: Int, minute: Int) {
        val current = _draft.value.dueDateTimeMillis ?: System.currentTimeMillis()
        val calendar = Calendar.getInstance().apply {
            timeInMillis = current
            set(Calendar.HOUR_OF_DAY, hourOfDay)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        _draft.update { it.copy(dueDateTimeMillis = calendar.timeInMillis) }
    }

    fun isDraftDateTimeValid(): Boolean {
        val due = _draft.value.dueDateTimeMillis ?: return true
        return due >= System.currentTimeMillis()
    }

    fun loadTaskForEdit(taskId: Long) = viewModelScope.launch {
        val task = repo.getById(taskId)
        if (task != null) {
            _draft.value = TaskDraftState(
                taskId = task.id,
                title = task.title,
                description = task.description,
                priority = task.priority,
                dueDateTimeMillis = task.dueDateTimeMillis,
                reminderEnabled = task.reminderEnabled
            )
            Log.d(TAG, "Loaded task for edit: $task")
        }
    }

    fun saveDraft(onSaved: () -> Unit = {}) = viewModelScope.launch {
        val d = _draft.value
        val title = d.title.trim()
        val description = d.description.trim()

        if (title.isBlank()) {
            Log.d(TAG, "Blocked save: title blank")
            return@launch
        }

        if (!isDraftDateTimeValid()) {
            Log.d(TAG, "Blocked save: past date/time selected")
            return@launch
        }

        try {
            if (d.taskId == null) {
                val rowId = repo.add(
                    title = title,
                    description = description,
                    priority = d.priority,
                    dueDateTimeMillis = d.dueDateTimeMillis,
                    reminderEnabled = d.reminderEnabled
                )

                val savedTask = TaskEntity(
                    id = rowId,
                    title = title,
                    description = description,
                    priority = d.priority,
                    dueDateTimeMillis = d.dueDateTimeMillis,
                    reminderEnabled = d.reminderEnabled
                )

                if (
                    savedTask.reminderEnabled &&
                    savedTask.dueDateTimeMillis != null &&
                    savedTask.dueDateTimeMillis > System.currentTimeMillis()
                ) {
                    reminderScheduler.schedule(savedTask)
                }

                Log.d(TAG, "Inserted new task rowId=$rowId")
            } else {
                val existing = repo.getById(d.taskId)
                if (existing != null) {
                    reminderScheduler.cancel(existing.id)

                    val updated = existing.copy(
                        title = title,
                        description = description,
                        priority = d.priority,
                        dueDateTimeMillis = d.dueDateTimeMillis,
                        reminderEnabled = d.reminderEnabled
                    )

                    repo.update(updated)

                    if (
                        updated.reminderEnabled &&
                        updated.dueDateTimeMillis != null &&
                        updated.dueDateTimeMillis > System.currentTimeMillis() &&
                        !updated.isDone
                    ) {
                        reminderScheduler.schedule(updated)
                    }

                    Log.d(TAG, "Updated task id=${d.taskId}")
                }
            }

            onSaved()
        } catch (e: Exception) {
            Log.e(TAG, "Save failed: ${e.message}", e)
        }
    }

    fun toggleDone(task: TaskEntity) = viewModelScope.launch {
        try {
            val updatedTask = task.copy(isDone = !task.isDone)
            repo.update(updatedTask)

            if (updatedTask.isDone) {
                reminderScheduler.cancel(updatedTask.id)
            } else if (
                updatedTask.reminderEnabled &&
                updatedTask.dueDateTimeMillis != null &&
                updatedTask.dueDateTimeMillis > System.currentTimeMillis()
            ) {
                reminderScheduler.schedule(updatedTask)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Toggle failed", e)
        }
    }

    fun delete(task: TaskEntity) = viewModelScope.launch {
        try {
            reminderScheduler.cancel(task.id)
            repo.delete(task)

            _selectedTaskIds.update { it - task.id }
            if (_selectedTaskIds.value.isEmpty()) {
                _selectionMode.value = false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Delete failed", e)
        }
    }

    fun debugPrintAll() = viewModelScope.launch {
        try {
            Log.d(TAG, "debugPrintAll -> ${repo.debugReadAll()}")
        } catch (e: Exception) {
            Log.e(TAG, "debugPrintAll failed", e)
        }
    }

    fun deleteWithUndo(task: TaskEntity) = viewModelScope.launch {
        try {
            lastDeleted = task
            reminderScheduler.cancel(task.id)
            repo.delete(task)

            _selectedTaskIds.update { it - task.id }
            if (_selectedTaskIds.value.isEmpty()) {
                _selectionMode.value = false
            }

            _events.emit(UiEvent.ShowUndoDelete(task))
            Log.d(TAG, "Deleted task id=${task.id} (undo available)")
        } catch (e: Exception) {
            Log.e(TAG, "Delete failed", e)
        }
    }

    fun undoDelete() = viewModelScope.launch {
        val task = lastDeleted ?: return@launch
        try {
            val rowId = repo.add(
                title = task.title,
                description = task.description,
                priority = task.priority,
                dueDateTimeMillis = task.dueDateTimeMillis,
                reminderEnabled = task.reminderEnabled
            )

            val restored = task.copy(id = rowId)

            if (
                restored.reminderEnabled &&
                restored.dueDateTimeMillis != null &&
                restored.dueDateTimeMillis > System.currentTimeMillis() &&
                !restored.isDone
            ) {
                reminderScheduler.schedule(restored)
            }

            lastDeleted = null
            Log.d(TAG, "Undo delete done")
        } catch (e: Exception) {
            Log.e(TAG, "Undo failed", e)
        }
    }
}