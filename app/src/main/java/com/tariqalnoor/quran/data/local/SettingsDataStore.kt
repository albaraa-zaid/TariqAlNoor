package com.tariqalnoor.quran.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("tariq_settings")

class SettingsDataStore(private val context: Context) {
    private val KEY_MEMORIZED = stringSetPreferencesKey("memorized_verses")
    private val KEY_FONT = intPreferencesKey("font_size")
    private val KEY_DARK = booleanPreferencesKey("dark_mode")

    val memorized = context.dataStore.data.map { it[KEY_MEMORIZED] ?: emptySet() }
    val fontSize = context.dataStore.data.map { it[KEY_FONT] ?: 24 }
    val darkMode = context.dataStore.data.map { it[KEY_DARK] ?: false }

    suspend fun toggleVerse(key: String, isMemorized: Boolean) {
        context.dataStore.edit {
            val current = it[KEY_MEMORIZED] ?: emptySet()
            it[KEY_MEMORIZED] = if (isMemorized) current + key else current - key
        }
    }
    suspend fun setFont(size: Int) { context.dataStore.edit { it[KEY_FONT] = size } }
    suspend fun setDark(v: Boolean) { context.dataStore.edit { it[KEY_DARK] = v } }
}
