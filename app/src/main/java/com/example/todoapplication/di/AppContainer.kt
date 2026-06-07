package com.example.todoapplication.di

import android.content.Context
import androidx.room.Room
import com.example.todoapplication.data.local.AppDatabase
import com.example.todoapplication.data.local.DbMigrations
import com.example.todoapplication.data.preferences.SettingsRepository
import com.example.todoapplication.data.repo.AuthRepository
import com.example.todoapplication.data.repo.TaskRepository

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "todo.db")
            .addMigrations(DbMigrations.MIGRATION_1_2)
            .build()
    }

    // Task repository
    val taskRepository: TaskRepository by lazy {
        TaskRepository(db.taskDao())
    }

    // Auth repository
    val authRepository: AuthRepository by lazy {
        AuthRepository(db.userDao())
    }

    // Settings repository
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext)
    }
}