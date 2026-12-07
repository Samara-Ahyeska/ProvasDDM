package com.emdia.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

interface AuthRepository {
    /** UID do usuário logado (ou null). */
    val usuarioId: String?

    /** Emite o UID sempre que o estado de autenticação mudar. */
    fun observarUsuarioId(): Flow<String?>

    suspend fun entrar(email: String, senha: String): Result<Unit>
    suspend fun cadastrar(email: String, senha: String): Result<Unit>
    fun sair()
}

class FirebaseAuthRepository(private val auth: FirebaseAuth) : AuthRepository {

    override val usuarioId: String? get() = auth.currentUser?.uid

    override fun observarUsuarioId(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun entrar(email: String, senha: String): Result<Unit> = chamadaSegura {
        auth.signInWithEmailAndPassword(email.trim(), senha).await()
        Unit
    }

    override suspend fun cadastrar(email: String, senha: String): Result<Unit> = chamadaSegura {
        auth.createUserWithEmailAndPassword(email.trim(), senha).await()
        Unit
    }

    override fun sair() = auth.signOut()
}
