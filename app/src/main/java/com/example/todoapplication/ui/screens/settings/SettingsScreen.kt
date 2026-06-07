package com.example.todoapplication.ui.screens.settings

import androidx.activity.compose.LocalActivity
//import androidxCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.example.todoapplication.R
import com.example.todoapplication.data.preferences.SettingsRepository
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.appcompat.app.AppCompatDelegate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsRepo: SettingsRepository,
    onLogoutClick: () -> Unit
) {
    val darkMode by settingsRepo.darkModeFlow.collectAsState(initial = false)
    val overrideTag by settingsRepo.appLanguageOverrideFlow.collectAsState(initial = null)

    val scope = rememberCoroutineScope()
    val activity = LocalActivity.current
    var expanded by remember { mutableStateOf(false) }

    data class LangOption(val tag: String, val label: String)

    val options = remember {
        listOf(
            LangOption("en", "English"),
            LangOption("te", "తెలుగు"),
            LangOption("ta", "தமிழ்"),
            LangOption("kn", "ಕನ್ನಡ")
        )
    }

    val currentAppLanguageTag = remember(overrideTag) {
        when {
            !overrideTag.isNullOrBlank() -> overrideTag!!
            AppCompatDelegate.getApplicationLocales()[0] != null ->
                AppCompatDelegate.getApplicationLocales()[0]?.language ?: "en"
            else -> Locale.getDefault().language
        }
    }

    val selectedLabel =
        options.firstOrNull { it.tag == currentAppLanguageTag }?.label ?: "English"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.dark_mode),
                style = MaterialTheme.typography.titleMedium
            )
            Switch(
                checked = darkMode,
                onCheckedChange = { enabled ->
                    scope.launch {
                        settingsRepo.setDarkMode(enabled)
                    }
                }
            )
        }

        Divider()

        Text(
            text = stringResource(R.string.language),
            style = MaterialTheme.typography.titleMedium
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                readOnly = true,
                value = selectedLabel,
                onValueChange = {},
                label = { Text(stringResource(R.string.app_language)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt.label) },
                        onClick = {
                            expanded = false
                            scope.launch {
                                settingsRepo.setAppLanguageOverride(opt.tag)

                                AppCompatDelegate.setApplicationLocales(
                                    LocaleListCompat.forLanguageTags(opt.tag)
                                )

                                activity?.recreate()
                            }
                        }
                    )
                }
            }
        }

        Divider()

        Button(
            onClick = {
                scope.launch {
                    settingsRepo.logout()
                    onLogoutClick()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.logout))
        }
    }
}