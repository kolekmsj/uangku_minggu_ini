package com.dony.uangku.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "uangku_settings")

data class UserSettings(
    val defaultBudgetHarian: Long = 50_000L,
    val defaultBudgetMingguan: Long = 350_000L,
    val darkTheme: Boolean = false,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val BUDGET_HARIAN = longPreferencesKey("budget_harian")
        val BUDGET_MINGGUAN = longPreferencesKey("budget_mingguan")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            defaultBudgetHarian = prefs[Keys.BUDGET_HARIAN] ?: 50_000L,
            defaultBudgetMingguan = prefs[Keys.BUDGET_MINGGUAN] ?: 350_000L,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0
        )
    }

    suspend fun updateBudget(harian: Long, mingguan: Long) {
        context.dataStore.edit {
            it[Keys.BUDGET_HARIAN] = harian
            it[Keys.BUDGET_MINGGUAN] = mingguan
        }
    }

    suspend fun updateTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }
}
