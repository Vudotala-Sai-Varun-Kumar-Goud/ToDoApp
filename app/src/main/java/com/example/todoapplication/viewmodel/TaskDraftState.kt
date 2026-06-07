package com.example.todoapplication.viewmodel

data class TaskDraftState(
    val taskId: Long? = null,
    val title: String = "",
    val description: String = "",
    val priority: String = "Normal",
    val dueDateTimeMillis: Long? = null,
    val reminderEnabled: Boolean = false
)