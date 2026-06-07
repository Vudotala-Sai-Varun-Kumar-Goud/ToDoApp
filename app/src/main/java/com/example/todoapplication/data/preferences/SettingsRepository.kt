package com.example.todoapplication.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "todo_settings")

class SettingsRepository(private val context: Context) {

    private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")

    /**
     * null => follow device language automatically
     * "en"/"te"/"ta"/"kn" => force selected language
     */
    private val KEY_APP_LANGUAGE_OVERRIDE = stringPreferencesKey("app_language_override")

    private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    private val KEY_LOGGED_IN_EMAIL = stringPreferencesKey("logged_in_email")

    val darkModeFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs: Preferences ->
            prefs[KEY_DARK_MODE] ?: false
        }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs: MutablePreferences ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }

    val appLanguageOverrideFlow: Flow<String?> =
        context.dataStore.data.map { prefs: Preferences ->
            prefs[KEY_APP_LANGUAGE_OVERRIDE]
        }

    suspend fun setAppLanguageOverride(langTag: String?) {
        context.dataStore.edit { prefs: MutablePreferences ->
            if (langTag == null) {
                prefs.remove(KEY_APP_LANGUAGE_OVERRIDE)
            } else {
                prefs[KEY_APP_LANGUAGE_OVERRIDE] = langTag
            }
        }
    }

    val isLoggedInFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs: Preferences ->
            prefs[KEY_IS_LOGGED_IN] ?: false
        }

    val loggedInEmailFlow: Flow<String?> =
        context.dataStore.data.map { prefs: Preferences ->
            prefs[KEY_LOGGED_IN_EMAIL]
        }

    suspend fun saveLoginSession(email: String) {
        context.dataStore.edit { prefs: MutablePreferences ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_LOGGED_IN_EMAIL] = email.trim().lowercase()
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs: MutablePreferences ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_LOGGED_IN_EMAIL)
        }
    }
}