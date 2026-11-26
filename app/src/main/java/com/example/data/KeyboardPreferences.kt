package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.numPadDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "numpad_preferences"
)

enum class BottomRowMode {
    PHONE,
    DECIMAL,
}

enum class KeyboardThemeMode {
    LIGHT,
    DARK,
    SYSTEM,
}

data class KeyboardSettings(
    val heightPercent: Int = DEFAULT_HEIGHT_PERCENT,
    val showSubLetters: Boolean = true,
    val bottomRowMode: BottomRowMode = BottomRowMode.PHONE,
    val hapticEnabled: Boolean = true,
    val themeMode: KeyboardThemeMode = KeyboardThemeMode.LIGHT,
) {
    val heightFraction: Float
        get() = heightPercent.coerceIn(MIN_HEIGHT_PERCENT, MAX_HEIGHT_PERCENT) / 100f

    companion object {
        const val MIN_HEIGHT_PERCENT = 28
        const val MAX_HEIGHT_PERCENT = 75
        const val DEFAULT_HEIGHT_PERCENT = 50
    }
}

class KeyboardPreferencesRepository(private val context: Context) {

    private object Keys {
        val HEIGHT_PERCENT = intPreferencesKey("height_percent")
        val SHOW_SUB_LETTERS = booleanPreferencesKey("show_sub_letters")
        val BOTTOM_ROW_MODE = stringPreferencesKey("bottom_row_mode")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.numPadDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
        val rawHeight = prefs[Keys.HEIGHT_PERCENT] ?: KeyboardSettings.DEFAULT_HEIGHT_PERCENT
        val bottomMode = prefs[Keys.BOTTOM_ROW_MODE]?.let { name ->
            BottomRowMode.entries.firstOrNull { it.name == name }
        } ?: BottomRowMode.PHONE
        val themeMode = prefs[Keys.THEME_MODE]?.let { name ->
            KeyboardThemeMode.entries.firstOrNull { it.name == name }
        } ?: KeyboardThemeMode.LIGHT

        KeyboardSettings(
            heightPercent = rawHeight.coerceIn(
                KeyboardSettings.MIN_HEIGHT_PERCENT,
                KeyboardSettings.MAX_HEIGHT_PERCENT,
            ),
            showSubLetters = prefs[Keys.SHOW_SUB_LETTERS] ?: true,
            bottomRowMode = bottomMode,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            themeMode = themeMode,
        )
    }

    suspend fun setHeightPercent(percent: Int) {
        val clamped = percent.coerceIn(
            KeyboardSettings.MIN_HEIGHT_PERCENT,
            KeyboardSettings.MAX_HEIGHT_PERCENT,
        )
        context.numPadDataStore.edit { prefs ->
            prefs[Keys.HEIGHT_PERCENT] = clamped
        }
    }

    suspend fun setShowSubLetters(show: Boolean) {
        context.numPadDataStore.edit { prefs ->
            prefs[Keys.SHOW_SUB_LETTERS] = show
        }
    }

    suspend fun setBottomRowMode(mode: BottomRowMode) {
        context.numPadDataStore.edit { prefs ->
            prefs[Keys.BOTTOM_ROW_MODE] = mode.name
        }
    }

    suspend fun setHapticEnabled(enabled: Boolean) {
        context.numPadDataStore.edit { prefs ->
            prefs[Keys.HAPTIC_ENABLED] = enabled
        }
    }

    suspend fun setThemeMode(mode: KeyboardThemeMode) {
        context.numPadDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
