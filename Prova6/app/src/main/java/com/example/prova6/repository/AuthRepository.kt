@file:JvmName("ListfyAuthRepositoryKt")
@file:Suppress("SpellCheckingInspection")

package com.example.prova6.repository

import android.content.Context
import com.example.prova6.data.ProfilePreferencesDataSource
import com.example.prova6.model.UserProfileState
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest

class AuthRepository(
    context: Context,
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val profilePrefs: ProfilePreferencesDataSource = ProfilePreferencesDataSource(
        context.applicationContext
    )
) {
    fun isUserLoggedIn(): Boolean = firebaseAuth.currentUser != null

    fun currentUserProfile(): UserProfileState {
        val user = firebaseAuth.currentUser ?: return UserProfileState()
        return UserProfileState(
            uid = user.uid,
            email = user.email.orEmpty(),
            fullName = user.displayName.orEmpty(),
            nickname = profilePrefs.getNickname(user.uid)
        )
    }

    fun getSavedNickname(): String {
        val uid = firebaseAuth.currentUser?.uid.orEmpty()
        return profilePrefs.getNickname(uid)
    }

    fun saveNickname(nickname: String) {
        val uid = firebaseAuth.currentUser?.uid.orEmpty()
        profilePrefs.saveNickname(nickname, uid)
    }

    fun signIn(
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        firebaseAuth.signInWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(Result.success(Unit))
                } else {
                    onResult(Result.failure(Exception(mapAuthError(task.exception))))
                }
            }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val cleanName = fullName.trim()
        firebaseAuth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    if (user != null && cleanName.isNotEmpty()) {
                        applyDisplayName(
                            user = user,
                            displayName = cleanName,
                            reloadAfter = false
                        ) {
                            onResult(Result.success(Unit))
                        }
                    } else {
                        onResult(Result.success(Unit))
                    }
                } else {
                    onResult(Result.failure(Exception(mapAuthError(task.exception))))
                }
            }
    }

    fun sendPasswordReset(
        email: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        firebaseAuth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(Result.success(Unit))
                } else {
                    onResult(Result.failure(Exception(mapAuthError(task.exception))))
                }
            }
    }

    fun updateProfileDetails(
        fullName: String,
        nickname: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val cleanName = fullName.trim()
        saveNickname(nickname)

        val user = firebaseAuth.currentUser
        if (user == null) {
            onResult(Result.failure(Exception("Sessão não encontrada. Faça login novamente.")))
            return
        }

        applyDisplayName(
            user = user,
            displayName = cleanName,
            reloadAfter = true
        ) { result ->
            onResult(result)
        }
    }

    fun changePasswordAndSignOut(
        currentPassword: String,
        newPassword: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val user = firebaseAuth.currentUser
        val email = user?.email
        if (user == null || email.isNullOrBlank()) {
            onResult(Result.failure(Exception("Não foi possível identificar o usuário logado.")))
            return
        }

        if (currentPassword.isBlank()) {
            onResult(Result.failure(Exception("Informe sua senha atual para alterar a senha.")))
            return
        }

        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        user.reauthenticate(credential).addOnCompleteListener { reauthTask ->
            if (!reauthTask.isSuccessful) {
                onResult(Result.failure(Exception(mapAuthError(reauthTask.exception))))
                return@addOnCompleteListener
            }

            user.updatePassword(newPassword).addOnCompleteListener { updateTask ->
                if (updateTask.isSuccessful) {
                    firebaseAuth.signOut()
                    onResult(Result.success(Unit))
                } else {
                    onResult(Result.failure(Exception(mapAuthError(updateTask.exception))))
                }
            }
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    private fun applyDisplayName(
        user: FirebaseUser,
        displayName: String,
        reloadAfter: Boolean,
        onComplete: (Result<Unit>) -> Unit
    ) {
        val updates = UserProfileChangeRequest.Builder()
            .setDisplayName(displayName)
            .build()

        user.updateProfile(updates).addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                onComplete(Result.failure(Exception(mapAuthError(task.exception))))
                return@addOnCompleteListener
            }
            if (reloadAfter) {
                user.reload().addOnCompleteListener {
                    onComplete(Result.success(Unit))
                }
            } else {
                onComplete(Result.success(Unit))
            }
        }
    }

    private fun mapAuthError(exception: Exception?): String {
        if (exception is FirebaseAuthRecentLoginRequiredException) {
            return "Informe sua senha atual para confirmar a alteração."
        }
        val authEx = exception as? FirebaseAuthException
        return when (authEx?.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Digite um e-mail válido."
            "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" -> "E-mail ou senha inválidos."
            "ERROR_WRONG_PASSWORD" -> "Senha atual incorreta."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Este e-mail já está cadastrado."
            "ERROR_WEAK_PASSWORD" -> "A senha deve ter pelo menos 6 caracteres."
            "ERROR_TOO_MANY_REQUESTS" -> "Muitas tentativas. Aguarde um momento e tente novamente."
            "ERROR_NETWORK_REQUEST_FAILED" -> "Sem conexão com a internet. Verifique sua rede."
            else -> "Não foi possível concluir a operação."
        }
    }
}