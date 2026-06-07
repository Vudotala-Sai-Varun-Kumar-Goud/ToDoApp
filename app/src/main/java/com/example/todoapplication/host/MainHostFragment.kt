package com.example.todoapplication.host

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.platform.ComposeView
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.todoapplication.R
import com.example.todoapplication.di.AppContainer
import com.example.todoapplication.notifications.ReminderScheduler
import com.example.todoapplication.ui.TodoApp
import com.example.todoapplication.viewmodel.TaskViewModel
import com.example.todoapplication.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainHostFragment : Fragment(R.layout.fragment_main_host) {

    private lateinit var appContainer: AppContainer

    override fun onAttach(context: Context) {
        super.onAttach(context)
        appContainer = AppContainer(context.applicationContext)
        Log.d("FragmentLife", "onAttach")
    }

    private val vm: TaskViewModel by viewModels {
        TaskViewModelFactory(
            repo = appContainer.taskRepository,
            reminderScheduler = ReminderScheduler(requireContext().applicationContext)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("FragmentLife", "onViewCreated")
        vm.debugPrintAll()

        // Set Compose immediately once
        view.findViewById<ComposeView>(R.id.composeView).setContent {
            TodoApp(
                vm = vm,
                settingsRepo = appContainer.settingsRepository,
                authRepository = appContainer.authRepository
            )
        }

        // Locale sync separately
        viewLifecycleOwner.lifecycleScope.launch {
            val overrideTag = appContainer.settingsRepository.appLanguageOverrideFlow.first()

            val targetLocales = if (overrideTag.isNullOrBlank()) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(overrideTag)
            }

            if (AppCompatDelegate.getApplicationLocales() != targetLocales) {
                AppCompatDelegate.setApplicationLocales(targetLocales)
            }
        }
    }
}