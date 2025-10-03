package com.example.travelbuddies.ui

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore


val Context.dataStore by preferencesDataStore("settings")

object ThemePreference {
    private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")

    fun getDarkMode(context: Context): Flow<Boolean> =
        context.dataStore.data.map { it[DARK_MODE_KEY] ?: false }

    suspend fun setDarkMode(context: Context, isDark: Boolean) {
        context.dataStore.edit { it[DARK_MODE_KEY] = isDark }
    }
}



