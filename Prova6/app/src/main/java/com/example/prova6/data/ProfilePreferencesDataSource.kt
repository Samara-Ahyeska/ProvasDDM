@file:Suppress("SpellCheckingInspection")

package com.example.prova6.data

import android.content.Context
import androidx.core.content.edit

class ProfilePreferencesDataSource(
    context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getNickname(uid: String = DEFAULT_SCOPE): String {
        val scopedKey = buildKey(uid)
        return prefs.getString(scopedKey, null)
            ?: prefs.getString(LEGACY_NICKNAME_KEY, "")
            ?: ""
    }

    fun saveNickname(nickname: String, uid: String = DEFAULT_SCOPE) {
        val clean = nickname.trim()
        prefs.edit {
            putString(buildKey(uid), clean)
            putString(LEGACY_NICKNAME_KEY, clean)
        }
    }

    private fun buildKey(uid: String): String {
        val safeUid = uid.ifBlank { DEFAULT_SCOPE }
        return "nickname_$safeUid"
    }

    private companion object {
        const val PREFS_NAME = "listfy_profile_prefs"
        const val DEFAULT_SCOPE = "default_user"
        const val LEGACY_NICKNAME_KEY = "user_nickname"
    }
}