package com.example.todoapplication

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.todoapplication.data.local.AppDatabase
import com.example.todoapplication.data.preferences.SettingsRepository
import com.example.todoapplication.data.repo.AuthRepository
import com.example.todoapplication.data.repo.TaskRepository
import com.example.todoapplication.notifications.NotificationHelper
import com.example.todoapplication.notifications.ReminderScheduler
import com.example.todoapplication.ui.TodoApp
import com.example.todoapplication.viewmodel.TaskViewModel
import com.example.todoapplication.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Optional
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        val settingsRepo = SettingsRepository(applicationContext)
        val savedLanguageTag = runBlocking {
            settingsRepo.appLanguageOverrideFlow.first()
        }

        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(savedLanguageTag ?: "")
        )

        super.onCreate(savedInstanceState)

        NotificationHelper.createReminderChannel(this)
        requestNotificationPermissionIfNeeded()

        val database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "todo_database"
        ).build()

        val taskRepository = TaskRepository(database.taskDao())
        val authRepository = AuthRepository(database.userDao())
        val reminderScheduler = ReminderScheduler(applicationContext)

        setContent {
            val vm: TaskViewModel = viewModel(
                factory = TaskViewModelFactory(
                    taskRepository,
                    reminderScheduler
                )
            )

            TodoApp(
                vm = vm,
                settingsRepo = settingsRepo,
                authRepository = authRepository
            )
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val alreadyGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!alreadyGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}