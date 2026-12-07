package com.emdia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Limites
import com.emdia.app.data.model.Pendencia
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.data.repository.LimitesRepository
import com.emdia.app.data.repository.PendenciaRepository
import com.emdia.app.ui.util.Datas
import com.emdia.app.ui.util.PrazoRotulo
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.concurrent.TimeUnit

data class ResumoSemana(val emAberto: Int, val concluidasNaSemana: Int, val taxaResolucao: Int)

data class CargaContexto(
    val contexto: ContextoTipo,
    val concluidas: Int,
    val total: Int,
    val percentual: Int,
    val ativas: Int,
    val limite: Int
) {
    val noLimite: Boolean get() = ativas >= limite
}

data class PrazoDestaque(
    val id: String,
    val titulo: String,
    val contexto: ContextoTipo,
    val rotulo: PrazoRotulo
)

data class HomeUiState(
    val carregando: Boolean = true,
    val cabecalhoData: String = "",
    val atrasadas: Int = 0,
    val resumo: ResumoSemana = ResumoSemana(0, 0, 0),
    val cargas: List<CargaContexto> = emptyList(),
    val prazos: List<PrazoDestaque> = emptyList()
) {
    val emDia: Boolean get() = atrasadas == 0
}

class HomeViewModel(
    pendencias: PendenciaRepository,
    limites: LimitesRepository
) : ViewModel() {

    val estado: StateFlow<HomeUiState> = combine(
        pendencias.observar(),
        limites.observar()
    ) { lista, lim -> calcular(lista, lim, System.currentTimeMillis()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun calcular(lista: List<Pendencia>, limites: Limites, agora: Long): HomeUiState {
        val ativas = lista.filter { it.status.ocupaVaga }
        val inicioDaSemana = agora - TimeUnit.DAYS.toMillis(7)
        val concluidasSemana = lista.count {
            it.status == StatusPendencia.CONCLUIDA && (it.concluidaEm ?: 0L) >= inicioDaSemana
        }
        val base = ativas.size + concluidasSemana
        val taxa = if (base == 0) 0 else Math.round(concluidasSemana * 100f / base)

        val cargas = ContextoTipo.entries.map { contexto ->
            val doContexto = lista.filter { it.contexto == contexto }
            val concluidas = doContexto.count { it.status == StatusPendencia.CONCLUIDA }
            CargaContexto(
                contexto = contexto,
                concluidas = concluidas,
                total = doContexto.size,
                percentual = if (doContexto.isEmpty()) 0 else Math.round(concluidas * 100f / doContexto.size),
                ativas = doContexto.count { it.status.ocupaVaga },
                limite = limites.de(contexto)
            )
        }

        val prazos = ativas.sortedBy { it.prazo }.take(3).map {
            PrazoDestaque(it.id, it.titulo, it.contexto, Datas.rotuloPrazo(it.prazo, false, agora))
        }

        return HomeUiState(
            carregando = false,
            cabecalhoData = Datas.cabecalho(agora),
            atrasadas = ativas.count { it.prazo < agora && Datas.dia(it.prazo) < Datas.dia(agora) },
            resumo = ResumoSemana(ativas.size, concluidasSemana, taxa),
            cargas = cargas,
            prazos = prazos
        )
    }
}
