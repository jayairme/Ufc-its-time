package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "belt_ledger_prefs")

data class UserPreferences(
    val timeZoneLabel: String = "ET",
    val darkTheme: Boolean = true,
    val lastSyncMillis: Long = 0L,
)

class UserPrefsDataStore(private val context: Context) {
    private val timeZoneKey = stringPreferencesKey("time_zone_label")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val lastSyncKey = longPreferencesKey("last_sync_millis")

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            timeZoneLabel = prefs[timeZoneKey] ?: "ET",
            darkTheme = prefs[darkThemeKey] ?: true,
            lastSyncMillis = prefs[lastSyncKey] ?: 0L,
        )
    }

    suspend fun setTimeZone(zone: String) {
        context.dataStore.edit { it[timeZoneKey] = zone }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[darkThemeKey] = dark }
    }

    suspend fun setLastSync(millis: Long) {
        context.dataStore.edit { it[lastSyncKey] = millis }
    }
}
