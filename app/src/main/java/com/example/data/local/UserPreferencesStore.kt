package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.core.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.quantumPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "quantum_user_prefs")

class UserPreferencesStore(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val languageKey = stringPreferencesKey("language_code")

    val themeModeFlow: Flow<ThemeMode> = context.quantumPrefsDataStore.data.map { prefs ->
        val raw = prefs[themeKey] ?: ThemeMode.SYSTEM.key
        ThemeMode.entries.firstOrNull { it.key == raw } ?: ThemeMode.SYSTEM
    }

    val languageFlow: Flow<AppLanguage> = context.quantumPrefsDataStore.data.map { prefs ->
        val raw = prefs[languageKey] ?: AppLanguage.EN.code
        AppLanguage.entries.firstOrNull { it.code == raw } ?: AppLanguage.EN
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.quantumPrefsDataStore.edit { it[themeKey] = mode.key }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.quantumPrefsDataStore.edit { it[languageKey] = language.code }
    }
}
