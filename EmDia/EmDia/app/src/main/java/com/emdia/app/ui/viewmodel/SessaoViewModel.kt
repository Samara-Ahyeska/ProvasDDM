package com.emdia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Expõe se há usuário logado. A navegação reage a essa informação. */
class SessaoViewModel(private val auth: AuthRepository) : ViewModel() {

    val logado: StateFlow<Boolean> = auth.observarUsuarioId()
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, auth.usuarioId != null)

    fun sair() = auth.sair()
}
