package com.example.todoapplication.di

import android.content.Context
import androidx.room.Room
import com.example.todoapplication.data.local.AppDatabase
import com.example.todoapplication.data.repo.TaskRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "todo.db")
            .build()
    }

    val taskRepository: TaskRepository by lazy {
        TaskRepository(db.taskDao())
    }
}