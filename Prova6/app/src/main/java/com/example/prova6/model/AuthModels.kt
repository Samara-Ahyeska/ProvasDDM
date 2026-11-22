@file:JvmName("ListfyAuthModelsKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.model

enum class AuthMode {
    LOGIN,
    REGISTER
}

data class UserProfileState(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val nickname: String = ""
) {
    val greetingName: String
        get() = nickname.trim().ifEmpty { fullName.trim() }

    val displayNameOrFallback: String
        get() = greetingName.ifEmpty {
            email.substringBefore("@").trim().ifEmpty { "Usuário Listfy" }
        }
}