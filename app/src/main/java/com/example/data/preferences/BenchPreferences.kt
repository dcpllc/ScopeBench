package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.benchDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "scopebench_prefs"
)

data class BenchPrefs(
    val defaultMicroscope: String = "DM602 Flex",
    val defaultConnection: String = "Direct USB UVC",
    val defaultLens: String = "Lens L",
    val crosshairEnabled: Boolean = true,
    val crosshairColorIndex: Int = 0, // 0 = Cyan, 1 = Amber, 2 = Emerald, 3 = White
    val crosshairThickness: Float = 2f,
    val gridEnabled: Boolean = false,
    val resolutionPreset: String = "1280×720"
)

class BenchPreferences(private val context: Context) {
    private object Keys {
        val DEFAULT_SCOPE = stringPreferencesKey("default_scope")
        val DEFAULT_CONNECTION = stringPreferencesKey("default_connection")
        val DEFAULT_LENS = stringPreferencesKey("default_lens")
        val CROSSHAIR_ENABLED = booleanPreferencesKey("crosshair_enabled")
        val CROSSHAIR_COLOR = intPreferencesKey("crosshair_color")
        val CROSSHAIR_THICKNESS = floatPreferencesKey("crosshair_thickness")
        val GRID_ENABLED = booleanPreferencesKey("grid_enabled")
        val RESOLUTION_PRESET = stringPreferencesKey("resolution_preset")
    }

    val prefsFlow: Flow<BenchPrefs> = context.benchDataStore.data.map { prefs ->
        BenchPrefs(
            defaultMicroscope = prefs[Keys.DEFAULT_SCOPE] ?: "DM602 Flex",
            defaultConnection = prefs[Keys.DEFAULT_CONNECTION] ?: "Direct USB UVC",
            defaultLens = prefs[Keys.DEFAULT_LENS] ?: "Lens L",
            crosshairEnabled = prefs[Keys.CROSSHAIR_ENABLED] ?: true,
            crosshairColorIndex = prefs[Keys.CROSSHAIR_COLOR] ?: 0,
            crosshairThickness = prefs[Keys.CROSSHAIR_THICKNESS] ?: 2f,
            gridEnabled = prefs[Keys.GRID_ENABLED] ?: false,
            resolutionPreset = prefs[Keys.RESOLUTION_PRESET] ?: "1280×720"
        )
    }

    suspend fun updateDefaultSetup(scope: String, connection: String, lens: String) {
        context.benchDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_SCOPE] = scope
            prefs[Keys.DEFAULT_CONNECTION] = connection
            prefs[Keys.DEFAULT_LENS] = lens
        }
    }

    suspend fun setCrosshairEnabled(enabled: Boolean) {
        context.benchDataStore.edit { it[Keys.CROSSHAIR_ENABLED] = enabled }
    }

    suspend fun setCrosshairColor(index: Int) {
        context.benchDataStore.edit { it[Keys.CROSSHAIR_COLOR] = index }
    }

    suspend fun setCrosshairThickness(thickness: Float) {
        context.benchDataStore.edit { it[Keys.CROSSHAIR_THICKNESS] = thickness }
    }

    suspend fun setGridEnabled(enabled: Boolean) {
        context.benchDataStore.edit { it[Keys.GRID_ENABLED] = enabled }
    }

    suspend fun setResolutionPreset(preset: String) {
        context.benchDataStore.edit { it[Keys.RESOLUTION_PRESET] = preset }
    }
}
