package com.emdia.app.data.repository

import android.util.Log
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Limites
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

interface LimitesRepository {
    fun observar(): Flow<Limites>
    suspend fun salvar(limites: Limites): Result<Unit>
}

/**
 * Estrutura no Firestore:
 * users/{uid}/config/limites  ->  { ESTUDOS_TRABALHO: 3, CASA_PESSOAL: 4, URGENCIAS: 2 }
 */
class FirestoreLimitesRepository(
    private val firestore: FirebaseFirestore,
    private val auth: AuthRepository
) : LimitesRepository {

    private fun documento(uid: String): DocumentReference =
        firestore.collection("users").document(uid).collection("config").document("limites")

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observar(): Flow<Limites> =
        auth.observarUsuarioId().flatMapLatest { uid ->
            if (uid == null) {
                flowOf(Limites.Padrao)
            } else {
                callbackFlow {
                    val registro = documento(uid).addSnapshotListener { snapshot, erro ->
                        if (erro != null) {
                            Log.w(TAG, "Falha ao ouvir limites", erro)
                            trySend(Limites.Padrao)
                            return@addSnapshotListener
                        }
                        val mapa = ContextoTipo.entries.associateWith { contexto ->
                            snapshot?.getLong(contexto.name)?.toInt() ?: contexto.limitePadrao
                        }
                        trySend(Limites(mapa))
                    }
                    awaitClose { registro.remove() }
                }
            }
        }

    override suspend fun salvar(limites: Limites): Result<Unit> = chamadaSegura {
        val uid = auth.usuarioId ?: error("Sem sessão ativa")
        val dados = ContextoTipo.entries.associate { it.name to limites.de(it).toLong() }
        documento(uid).set(dados).aguardarOuEnfileirar()
    }

    private companion object {
        const val TAG = "LimitesRepository"
    }
}
