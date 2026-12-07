package com.emdia.app

import android.app.Application
import com.emdia.app.data.repository.AuthRepository
import com.emdia.app.data.repository.FirebaseAuthRepository
import com.emdia.app.data.repository.FirestoreLimitesRepository
import com.emdia.app.data.repository.FirestorePendenciaRepository
import com.emdia.app.data.repository.LimitesRepository
import com.emdia.app.data.repository.PendenciaRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/** Injeção de dependência manual: cria os repositórios uma única vez. */
class AppContainer {
    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    val authRepository: AuthRepository by lazy { FirebaseAuthRepository(firebaseAuth) }
    val pendenciaRepository: PendenciaRepository by lazy {
        FirestorePendenciaRepository(firestore, authRepository)
    }
    val limitesRepository: LimitesRepository by lazy {
        FirestoreLimitesRepository(firestore, authRepository)
    }
}

class EmDiaApp : Application() {
    val container: AppContainer by lazy { AppContainer() }
}
