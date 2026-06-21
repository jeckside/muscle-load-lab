package com.muscleloadlab.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "muscle_load_lab_settings")

data class AppSettings(
    val preferredUnits: String = "metric",
    val compactWorkoutInput: Boolean = true,
)

class SettingsRepository(private val context: Context) {
    private val unitsKey = stringPreferencesKey("preferred_units")
    private val compactInputKey = booleanPreferencesKey("compact_workout_input")

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { preferences ->
        AppSettings(
            preferredUnits = preferences[unitsKey] ?: "metric",
            compactWorkoutInput = preferences[compactInputKey] ?: true,
        )
    }

    suspend fun setPreferredUnits(value: String) {
        context.settingsDataStore.edit { preferences ->
            preferences[unitsKey] = value
        }
    }

    suspend fun setCompactWorkoutInput(value: Boolean) {
        context.settingsDataStore.edit { preferences ->
            preferences[compactInputKey] = value
        }
    }
}
