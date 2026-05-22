package com.example.todoapplication.host

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.todoapplication.R
import com.example.todoapplication.di.AppContainer
import com.example.todoapplication.ui.TodoApp
import com.example.todoapplication.viewmodel.TaskViewModel
import com.example.todoapplication.viewmodel.TaskViewModelFactory

class MainHostFragment : Fragment(R.layout.fragment_main_host) {

    private lateinit var appContainer: AppContainer

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // ✅ use applicationContext to avoid leaking the Activity
        appContainer = AppContainer(context.applicationContext)
        Log.d("FragmentLife", "onAttach")
    }

    private val vm: TaskViewModel by viewModels {
        TaskViewModelFactory(appContainer.taskRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("FragmentLife", "onCreate")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("FragmentLife", "onViewCreated")
        vm.debugPrintAll()

        view.findViewById<ComposeView>(R.id.composeView).setContent {
            TodoApp(vm)
        }


    }

    override fun onStart() { super.onStart(); Log.d("FragmentLife", "onStart") }
    override fun onResume() { super.onResume(); Log.d("FragmentLife", "onResume") }
    override fun onPause() { super.onPause(); Log.d("FragmentLife", "onPause") }
    override fun onStop() { super.onStop(); Log.d("FragmentLife", "onStop") }
    override fun onDestroyView() { super.onDestroyView(); Log.d("FragmentLife", "onDestroyView") }
    override fun onDestroy() { super.onDestroy(); Log.d("FragmentLife", "onDestroy") }
}