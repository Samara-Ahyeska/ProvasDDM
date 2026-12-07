package com.emdia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.data.repository.PendenciaRepository
import com.emdia.app.ui.util.Datas
import com.emdia.app.ui.util.PrazoRotulo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ItemLista(
    val id: String,
    val titulo: String,
    val contexto: ContextoTipo,
    val prioridade: Prioridade,
    val status: StatusPendencia,
    val rotulo: PrazoRotulo
)

data class ListaUiState(
    val carregando: Boolean = true,
    /** null = "Todos". */
    val filtroStatus: StatusPendencia? = null,
    /** null = "Todas". */
    val filtroPrioridade: Prioridade? = null,
    val itens: List<ItemLista> = emptyList()
)

class ListaViewModel(pendencias: PendenciaRepository) : ViewModel() {

    private val filtroStatus = MutableStateFlow<StatusPendencia?>(null)
    private val filtroPrioridade = MutableStateFlow<Prioridade?>(null)

    val estado: StateFlow<ListaUiState> = combine(
        pendencias.observar(),
        filtroStatus,
        filtroPrioridade
    ) { lista, status, prioridade ->
        val agora = System.currentTimeMillis()
        val itens = lista
            .filter { status == null || it.status == status }
            .filter { prioridade == null || it.prioridade == prioridade }
            // Por prazo; concluídas vão para o fim.
            .sortedWith(compareBy({ it.status == StatusPendencia.CONCLUIDA }, { it.prazo }))
            .map {
                ItemLista(
                    id = it.id,
                    titulo = it.titulo,
                    contexto = it.contexto,
                    prioridade = it.prioridade,
                    status = it.status,
                    rotulo = Datas.rotuloPrazo(it.prazo, it.status == StatusPendencia.CONCLUIDA, agora)
                )
            }
        ListaUiState(false, status, prioridade, itens)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListaUiState())

    fun filtrarStatus(status: StatusPendencia?) = filtroStatus.update { status }
    fun filtrarPrioridade(prioridade: Prioridade?) = filtroPrioridade.update { prioridade }
}
