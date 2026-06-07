package com.example.todoapplication.viewmodel

import com.example.todoapplication.data.local.TaskEntity

sealed class UiEvent {
    data class ShowUndoDelete(val task: TaskEntity) : UiEvent()
}