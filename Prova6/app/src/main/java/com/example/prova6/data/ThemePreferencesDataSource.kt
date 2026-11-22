@file:Suppress("SpellCheckingInspection")

package com.example.prova6.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class ThemePreferencesDataSource(
    context: Context
) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun isDarkModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit {
            putBoolean(KEY_DARK_MODE, enabled)
        }
    }

    private companion object {
        const val PREFS_NAME = "listfy_theme_prefs"
        const val KEY_DARK_MODE = "dark_mode_enabled"
    }
}