package com.example.todoapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.todoapplication.data.repo.TaskRepository
import com.example.todoapplication.notifications.ReminderScheduler

class TaskViewModelFactory(
    private val repo: TaskRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TaskViewModel(repo, reminderScheduler) as T
    }
}