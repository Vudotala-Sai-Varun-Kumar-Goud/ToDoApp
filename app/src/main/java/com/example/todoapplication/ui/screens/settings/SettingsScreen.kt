package com.example.todoapplication.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todoapplication.ui.components.RememberSaveableDemo_TaskDraft

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RememberSaveableDemo_TaskDraft(
            onDraftChanged = { _, _, _ -> }
        )
    }
}