package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.falconDataStore: DataStore<Preferences> by preferencesDataStore(name = "falcon_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val themeMode: Flow<ThemeMode> = context.falconDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val appLanguage: Flow<AppLanguage> = context.falconDataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.EN.name
        runCatching { AppLanguage.valueOf(raw) }.getOrDefault(AppLanguage.EN)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.falconDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.falconDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }
}
