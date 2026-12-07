package com.emdia.app.data.repository

import android.util.Log
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Pendencia
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

interface PendenciaRepository {
    fun observar(): Flow<List<Pendencia>>
    suspend fun obter(id: String): Pendencia?

    /** Cria (id vazio) ou atualiza a pendência. */
    suspend fun salvar(pendencia: Pendencia): Result<Unit>
    suspend fun excluir(id: String): Result<Unit>
}

/**
 * Estrutura no Firestore:
 * users/{uid}/pendencias/{id}
 */
class FirestorePendenciaRepository(
    private val firestore: FirebaseFirestore,
    private val auth: AuthRepository
) : PendenciaRepository {

    private fun colecao(uid: String): CollectionReference =
        firestore.collection("users").document(uid).collection("pendencias")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observar(): Flow<List<Pendencia>> =
        auth.observarUsuarioId().flatMapLatest { uid ->
            if (uid == null) {
                flowOf(emptyList())
            } else {
                callbackFlow {
                    val registro = colecao(uid).addSnapshotListener { snapshot, erro ->
                        if (erro != null) {
                            Log.w(TAG, "Falha ao ouvir pendências", erro)
                            trySend(emptyList())
                            return@addSnapshotListener
                        }
                        trySend(snapshot?.documents?.mapNotNull { it.paraPendencia() }.orEmpty())
                    }
                    awaitClose { registro.remove() }
                }
            }
        }

    override suspend fun obter(id: String): Pendencia? {
        val uid = auth.usuarioId ?: return null
        return try {
            colecao(uid).document(id).get().await().paraPendencia()
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao obter pendência", e)
            null
        }
    }

    override suspend fun salvar(pendencia: Pendencia): Result<Unit> = chamadaSegura {
        val uid = auth.usuarioId ?: error("Sem sessão ativa")
        val colecao = colecao(uid)
        val ref = if (pendencia.id.isBlank()) colecao.document() else colecao.document(pendencia.id)
        val dados = mapOf(
            "titulo" to pendencia.titulo,
            "contexto" to pendencia.contexto.name,
            "prioridade" to pendencia.prioridade.name,
            "status" to pendencia.status.name,
            "prazo" to pendencia.prazo,
            "criadoEm" to pendencia.criadoEm,
            "concluidaEm" to pendencia.concluidaEm
        )
        ref.set(dados).aguardarOuEnfileirar()
    }

    override suspend fun excluir(id: String): Result<Unit> = chamadaSegura {
        val uid = auth.usuarioId ?: error("Sem sessão ativa")
        colecao(uid).document(id).delete().aguardarOuEnfileirar()
    }

    private fun DocumentSnapshot.paraPendencia(): Pendencia? {
        val titulo = getString("titulo") ?: return null
        return Pendencia(
            id = id,
            titulo = titulo,
            contexto = ContextoTipo.deNome(getString("contexto")),
            prioridade = Prioridade.deNome(getString("prioridade")),
            status = StatusPendencia.deNome(getString("status")),
            prazo = getLong("prazo") ?: 0L,
            criadoEm = getLong("criadoEm") ?: 0L,
            concluidaEm = getLong("concluidaEm")
        )
    }

    private companion object {
        const val TAG = "PendenciaRepository"
    }
}
