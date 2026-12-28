package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sehatsunnah_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val TARGET_CALORIES = intPreferencesKey("target_calories")
        val SAHUR_TIME = stringPreferencesKey("sahur_time")
        val BUKA_TIME = stringPreferencesKey("buka_time")
        val MANUAL_MODE = stringPreferencesKey("manual_mode_override") // "auto", "fasting", "normal"
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        val manual = when (prefs[Keys.MANUAL_MODE]) {
            "fasting" -> true
            "normal" -> false
            else -> null
        }
        AppPreferences(
            targetCalories = prefs[Keys.TARGET_CALORIES] ?: 1800,
            sahurTime = prefs[Keys.SAHUR_TIME] ?: "04:00",
            bukaTime = prefs[Keys.BUKA_TIME] ?: "18:00",
            manualModeOverride = manual
        )
    }

    suspend fun setTargetCalories(calories: Int) {
        context.dataStore.edit { it[Keys.TARGET_CALORIES] = calories }
    }

    suspend fun setScheduleTimes(sahurTime: String, bukaTime: String) {
        context.dataStore.edit {
            it[Keys.SAHUR_TIME] = sahurTime
            it[Keys.BUKA_TIME] = bukaTime
        }
    }

    suspend fun setManualModeOverride(overrideFasting: Boolean?) {
        context.dataStore.edit {
            it[Keys.MANUAL_MODE] = when (overrideFasting) {
                true -> "fasting"
                false -> "normal"
                null -> "auto"
            }
        }
    }
}
