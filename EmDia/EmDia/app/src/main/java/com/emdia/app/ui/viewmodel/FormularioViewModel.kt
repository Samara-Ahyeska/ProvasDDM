package com.emdia.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emdia.app.data.model.ContextoTipo
import com.emdia.app.data.model.Pendencia
import com.emdia.app.data.model.Prioridade
import com.emdia.app.data.model.StatusPendencia
import com.emdia.app.data.repository.LimitesRepository
import com.emdia.app.data.repository.PendenciaRepository
import com.emdia.app.ui.util.Datas
import com.emdia.app.ui.util.PrazoInterpretado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioUiState(
    val editando: Boolean = false,
    val carregandoInicial: Boolean = false,
    val titulo: String = "",
    val contexto: ContextoTipo = ContextoTipo.CASA_PESSOAL,
    val prioridade: Prioridade = Prioridade.MEDIA,
    /** Apenas dígitos "ddMMyyyyHHmm"; a máscara é aplicada na UI. */
    val prazoDigitos: String = "",
    val status: StatusPendencia = StatusPendencia.PENDENTE,
    val erroTitulo: String? = null,
    val erroPrazo: String? = null,
    val tentouSalvar: Boolean = false,
    val salvando: Boolean = false,
    val erroGeral: String? = null,
    val concluido: Boolean = false,
    // Preenchidos a partir dos repositórios:
    val vagasOcupadas: Int = 0,
    val vagasLimite: Int = 0
) {
    /** Só pendências ativas consomem vaga; concluir sempre é permitido. */
    val semVaga: Boolean get() = status.ocupaVaga && vagasOcupadas >= vagasLimite

    val mostrarBanner: Boolean
        get() = erroTitulo != null || erroPrazo != null || (tentouSalvar && semVaga)
}

class FormularioViewModel(
    savedStateHandle: SavedStateHandle,
    private val pendencias: PendenciaRepository,
    limites: LimitesRepository
) : ViewModel() {

    private val idEditando: String? = savedStateHandle.get<String>("id")?.takeIf { it.isNotBlank() }
    private var original: Pendencia? = null

    private val campos = MutableStateFlow(
        FormularioUiState(
            editando = idEditando != null,
            carregandoInicial = idEditando != null,
            prazoDigitos = Datas.paraDigitos(Datas.prazoPadrao(System.currentTimeMillis()))
        )
    )

    val estado: StateFlow<FormularioUiState> = combine(
        campos,
        pendencias.observar(),
        limites.observar()
    ) { c, lista, lim ->
        c.copy(
            vagasOcupadas = lista.count {
                it.contexto == c.contexto && it.status.ocupaVaga && it.id != idEditando
            },
            vagasLimite = lim.de(c.contexto)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), campos.value)

    init {
        if (idEditando != null) {
            viewModelScope.launch {
                val encontrada = pendencias.obter(idEditando)
                original = encontrada
                campos.update { atual ->
                    if (encontrada == null) {
                        atual.copy(carregandoInicial = false, erroGeral = "Pendência não encontrada.")
                    } else atual.copy(
                        carregandoInicial = false,
                        titulo = encontrada.titulo,
                        contexto = encontrada.contexto,
                        prioridade = encontrada.prioridade,
                        status = encontrada.status,
                        prazoDigitos = Datas.paraDigitos(encontrada.prazo)
                    )
                }
            }
        }
    }

    fun aoMudarTitulo(valor: String) =
        campos.update { it.copy(titulo = valor.take(80), erroTitulo = null, erroGeral = null) }

    fun aoMudarContexto(valor: ContextoTipo) = campos.update { it.copy(contexto = valor, erroGeral = null) }
    fun aoMudarPrioridade(valor: Prioridade) = campos.update { it.copy(prioridade = valor) }
    fun aoMudarStatus(valor: StatusPendencia) = campos.update { it.copy(status = valor, erroGeral = null) }

    fun aoMudarPrazo(entrada: String) = campos.update {
        it.copy(prazoDigitos = entrada.filter(Char::isDigit).take(12), erroPrazo = null)
    }

    fun aoEscolherDataHora(millis: Long) = campos.update {
        it.copy(prazoDigitos = Datas.paraDigitos(millis), erroPrazo = null)
    }

    fun salvar() {
        val atual = estado.value
        if (atual.salvando || atual.carregandoInicial) return

        val titulo = atual.titulo.trim()
        val erroTitulo = if (titulo.isEmpty()) "Informe um título para a pendência." else null
        val prazo = Datas.interpretar(atual.prazoDigitos)
        val erroPrazo = (prazo as? PrazoInterpretado.Erro)?.mensagem

        campos.update { it.copy(erroTitulo = erroTitulo, erroPrazo = erroPrazo, tentouSalvar = true) }
        if (erroTitulo != null || prazo !is PrazoInterpretado.Ok || atual.semVaga) return

        viewModelScope.launch {
            campos.update { it.copy(salvando = true, erroGeral = null) }
            val agora = System.currentTimeMillis()
            val base = original ?: Pendencia(
                titulo = titulo,
                contexto = atual.contexto,
                prioridade = atual.prioridade,
                status = StatusPendencia.PENDENTE,
                prazo = prazo.millis,
                criadoEm = agora
            )
            val nova = base.copy(
                titulo = titulo,
                contexto = atual.contexto,
                prioridade = atual.prioridade,
                prazo = prazo.millis
            ).comStatus(atual.status, agora)

            pendencias.salvar(nova)
                .onSuccess { campos.update { it.copy(salvando = false, concluido = true) } }
                .onFailure {
                    campos.update {
                        it.copy(salvando = false, erroGeral = "Não foi possível salvar. Tente novamente.")
                    }
                }
        }
    }

    fun excluir() {
        val id = idEditando ?: return
        viewModelScope.launch {
            campos.update { it.copy(salvando = true) }
            pendencias.excluir(id)
                .onSuccess { campos.update { it.copy(salvando = false, concluido = true) } }
                .onFailure {
                    campos.update {
                        it.copy(salvando = false, erroGeral = "Não foi possível excluir. Tente novamente.")
                    }
                }
        }
    }
}
