package com.emdia.app.data.repository

import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/** Executa o bloco devolvendo [Result], sem engolir o cancelamento de corrotinas. */
suspend inline fun <T> chamadaSegura(bloco: suspend () -> T): Result<T> =
    try {
        Result.success(bloco())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/**
 * O Firestore aplica a escrita localmente na hora, mas a Task só completa quando o servidor confirma.
 * Offline isso nunca acontece, então esperamos um tempo curto: erros reais (ex.: permissão negada)
 * chegam rápido; se estourar o tempo, a escrita segue enfileirada e será sincronizada depois.
 */
suspend fun Task<Void>.aguardarOuEnfileirar(timeoutMs: Long = 4_000) {
    withTimeoutOrNull(timeoutMs) { await() }
}

fun Throwable.mensagemAmigavel(): String = when (this) {
    is FirebaseAuthWeakPasswordException -> "A senha é muito fraca. Use ao menos 6 caracteres."
    is FirebaseAuthUserCollisionException -> "Já existe uma conta com este e-mail."
    is FirebaseAuthInvalidUserException -> "Conta não encontrada ou desativada."
    is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha incorretos."
    is FirebaseNetworkException -> "Sem conexão. Verifique sua internet."
    else -> "Não foi possível concluir a ação. Tente novamente."
}
