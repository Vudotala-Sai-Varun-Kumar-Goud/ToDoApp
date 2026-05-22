package com.example.todoapplication.viewmodel

import com.example.todoapplication.data.local.TaskEntity

data class TaskUiState(
    val active: List<TaskEntity> = emptyList(),
    val completed: List<TaskEntity> = emptyList()
)