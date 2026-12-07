package com.emdia.app.data.model

/** Contextos em que uma pendência pode ser organizada. Cada um tem um limite diário de vagas ativas. */
enum class ContextoTipo(val rotulo: String, val limitePadrao: Int) {
    ESTUDOS_TRABALHO("Estudos/Trabalho", 3),
    CASA_PESSOAL("Casa/Pessoal", 4),
    URGENCIAS("Urgências", 2);

    companion object {
        fun deNome(nome: String?): ContextoTipo =
            entries.firstOrNull { it.name == nome } ?: CASA_PESSOAL
    }
}

enum class Prioridade(val rotulo: String) {
    ALTA("Alta"),
    MEDIA("Média"),
    BAIXA("Baixa");

    companion object {
        fun deNome(nome: String?): Prioridade =
            entries.firstOrNull { it.name == nome } ?: MEDIA
    }
}

enum class StatusPendencia(val rotulo: String) {
    PENDENTE("Pendente"),
    EM_ANDAMENTO("Em andamento"),
    CONCLUIDA("Concluída");

    /** Pendências pendentes e em andamento ocupam vaga no contexto; concluídas liberam espaço. */
    val ocupaVaga: Boolean get() = this != CONCLUIDA

    companion object {
        fun deNome(nome: String?): StatusPendencia =
            entries.firstOrNull { it.name == nome } ?: PENDENTE
    }
}

data class Pendencia(
    val id: String = "",
    val titulo: String,
    val contexto: ContextoTipo,
    val prioridade: Prioridade,
    val status: StatusPendencia,
    /** Prazo limite em milissegundos (epoch). */
    val prazo: Long,
    val criadoEm: Long,
    val concluidaEm: Long? = null
) {
    /** Devolve uma cópia com o novo status, mantendo `concluidaEm` coerente. */
    fun comStatus(novo: StatusPendencia, agora: Long): Pendencia = copy(
        status = novo,
        concluidaEm = when {
            novo == StatusPendencia.CONCLUIDA -> concluidaEm ?: agora
            else -> null
        }
    )
}

/** Limite de vagas ativas por contexto. */
data class Limites(val porContexto: Map<ContextoTipo, Int>) {
    fun de(contexto: ContextoTipo): Int = porContexto[contexto] ?: contexto.limitePadrao

    fun com(contexto: ContextoTipo, valor: Int): Limites =
        copy(porContexto = porContexto + (contexto to valor))

    companion object {
        val Padrao = Limites(ContextoTipo.entries.associateWith { it.limitePadrao })
        const val MINIMO = 1
        const val MAXIMO = 10
    }
}
