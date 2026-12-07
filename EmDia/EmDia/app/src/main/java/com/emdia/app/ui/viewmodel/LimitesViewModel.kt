package com.emdia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Limites
import com.emdia.app.data.repository.LimitesRepository
import com.emdia.app.data.repository.PendenciaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LinhaLimite(
    val contexto: ContextoTipo,
    val limite: Int,
    val ocupadas: Int
) {
    val vagasLivres: Int get() = (limite - ocupadas).coerceAtLeast(0)
    val noLimite: Boolean get() = ocupadas >= limite
    val podeDiminuir: Boolean get() = limite > Limites.MINIMO
    val podeAumentar: Boolean get() = limite < Limites.MAXIMO
}

data class LimitesUiState(
    val carregando: Boolean = true,
    val linhas: List<LinhaLimite> = emptyList(),
    val salvando: Boolean = false,
    /** Mensagem de uma só vez (snackbar). */
    val mensagem: String? = null
)

class LimitesViewModel(
    pendencias: PendenciaRepository,
    private val limites: LimitesRepository
) : ViewModel() {

    /** Rascunho editável; só vira dado salvo ao tocar em "Salvar limites". */
    private val rascunho = MutableStateFlow<Limites?>(null)
    private val extra = MutableStateFlow(Pair(false, null as String?))

    val estado: StateFlow<LimitesUiState> = combine(
        rascunho,
        pendencias.observar(),
        extra
    ) { rasc, lista, (salvando, mensagem) ->
        if (rasc == null) {
            LimitesUiState(carregando = true)
        } else {
            LimitesUiState(
                carregando = false,
                linhas = ContextoTipo.entries.map { contexto ->
                    LinhaLimite(
                        contexto = contexto,
                        limite = rasc.de(contexto),
                        ocupadas = lista.count { it.contexto == contexto && it.status.ocupaVaga }
                    )
                },
                salvando = salvando,
                mensagem = mensagem
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LimitesUiState())

    init {
        viewModelScope.launch { rascunho.value = limites.observar().first() }
    }

    fun alterar(contexto: ContextoTipo, delta: Int) = rascunho.update { atual ->
        atual?.com(contexto, (atual.de(contexto) + delta).coerceIn(Limites.MINIMO, Limites.MAXIMO))
    }

    fun salvar() {
        val atual = rascunho.value ?: return
        if (extra.value.first) return
        viewModelScope.launch {
            extra.value = true to null
            limites.salvar(atual)
                .onSuccess { extra.value = false to "Limites salvos." }
                .onFailure { extra.value = false to "Não foi possível salvar os limites." }
        }
    }

    fun mensagemExibida() = extra.update { it.copy(second = null) }
}
