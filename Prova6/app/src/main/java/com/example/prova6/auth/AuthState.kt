@file:JvmName("ListfyAuthStateKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.auth

import com.example.prova6.model.AuthMode

data class AuthState(
    val mode: AuthMode = AuthMode.LOGIN,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isResetDialogOpen: Boolean = false
) {
    val isRegisterMode: Boolean
        get() = mode == AuthMode.REGISTER

    fun withMode(register: Boolean): AuthState {
        return copy(
            mode = if (register) AuthMode.REGISTER else AuthMode.LOGIN,
            password = "",
            confirmPassword = "",
            errorMessage = null,
            infoMessage = null
        )
    }
}