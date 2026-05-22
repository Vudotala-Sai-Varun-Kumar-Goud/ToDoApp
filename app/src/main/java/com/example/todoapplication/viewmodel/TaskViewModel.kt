package com.example.todoapplication.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todoapplication.data.local.TaskEntity
import com.example.todoapplication.data.repo.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repo: TaskRepository
) : ViewModel() {

    companion object {
        private const val TAG = "DB_DEBUG"
    }

    /**
     * UI observes this.
     * - active = not done tasks
     * - completed = done tasks
     */
    val uiState: StateFlow<TaskUiState> =
        combine(repo.active(), repo.completed()) { active, completed ->
            TaskUiState(active = active, completed = completed)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskUiState()
        )

    /**
     * Inserts a task into Room DB through repository.
     * Includes logs to PROVE insertion happened.
     */
    fun addTask(title: String, description: String) = viewModelScope.launch {
        val t = title.trim()
        val d = description.trim()

        Log.d(TAG, "addTask called: title='$t', desc='$d'")

        if (t.isBlank()) {
            Log.d(TAG, "Blocked insert: title is blank")
            return@launch
        }

        try {
            // repo.add should return rowId (Long)
            val rowId = repo.add(t, d)

            // Optional but very useful: repo.count() and repo.debugReadAll()
            val totalRows = repo.count()
            val allRows = repo.debugReadAll()

            Log.d(TAG, "✅ After insert -> rowId=$rowId, totalRows=$totalRows")
            Log.d(TAG, "✅ Rows now -> $allRows")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Insert failed: ${e.message}", e)
        }
    }

    /**
     * Toggle done/undone.
     */
    fun toggleDone(task: TaskEntity) = viewModelScope.launch {
        try {
            repo.toggle(task)
            Log.d(TAG, "toggleDone: id=${task.id}, nowDone=${!task.isDone}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Toggle failed: ${e.message}", e)
        }
    }

    /**
     * Delete a task.
     */
    fun delete(task: TaskEntity) = viewModelScope.launch {
        try {
            repo.delete(task)
            Log.d(TAG, "delete: id=${task.id}")
        } catch (e: Exception) {
            Log.e(TAG, "❌ Delete failed: ${e.message}", e)
        }
    }

    /**
     * Manual debug helper: prints full DB rows once.
     * Useful to call from Fragment after you press Save, or from a debug button.
     */
    fun debugPrintAll() = viewModelScope.launch {
        try {
            val all = repo.debugReadAll()
            Log.d(TAG, "debugPrintAll -> DB contains ${all.size} tasks: $all")
        } catch (e: Exception) {
            Log.e(TAG, "❌ debugPrintAll failed: ${e.message}", e)
        }
    }
}