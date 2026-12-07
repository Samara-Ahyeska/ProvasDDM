package com.emdia.app.ui.util

import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/** Tom visual usado nos selos de prazo. */
enum class PrazoTom { ATRASADO, HOJE, AMANHA, NORMAL, NEUTRO }

data class PrazoRotulo(val texto: String, val tom: PrazoTom)

sealed interface PrazoInterpretado {
    data class Ok(val millis: Long) : PrazoInterpretado
    data class Erro(val mensagem: String) : PrazoInterpretado
}

object Datas {
    private val zona: ZoneId get() = ZoneId.systemDefault()
    private val meses = listOf("jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez")
    private val diasSemana = listOf("SEG", "TER", "QUA", "QUI", "SEX", "SÁB", "DOM")

    fun dia(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(zona).toLocalDate()

    /** Ex.: "20 mai". */
    fun curta(millis: Long): String {
        val d = dia(millis)
        return "${d.dayOfMonth} ${meses[d.monthValue - 1]}"
    }

    /** Ex.: "QUI, 14 MAI". */
    fun cabecalho(millis: Long): String {
        val d = dia(millis)
        return "${diasSemana[d.dayOfWeek.value - 1]}, ${d.dayOfMonth} ${meses[d.monthValue - 1].uppercase()}"
    }

    /** Selo de prazo: Ontem / Hoje / Amanhã / "20 mai". Concluídas ficam neutras. */
    fun rotuloPrazo(prazo: Long, concluida: Boolean, agora: Long): PrazoRotulo {
        val diferenca = ChronoUnit.DAYS.between(dia(agora), dia(prazo))
        val texto = when (diferenca) {
            -1L -> "Ontem"
            0L -> "Hoje"
            1L -> "Amanhã"
            else -> curta(prazo)
        }
        val tom = when {
            concluida -> PrazoTom.NEUTRO
            diferenca < 0 -> PrazoTom.ATRASADO
            diferenca == 0L -> PrazoTom.HOJE
            diferenca == 1L -> PrazoTom.AMANHA
            else -> PrazoTom.NORMAL
        }
        return PrazoRotulo(texto, tom)
    }

    /** Converte millis em 12 dígitos "ddMMyyyyHHmm" (o campo de prazo guarda só dígitos). */
    fun paraDigitos(millis: Long): String {
        val dt = Instant.ofEpochMilli(millis).atZone(zona).toLocalDateTime()
        return "%02d%02d%04d%02d%02d".format(dt.dayOfMonth, dt.monthValue, dt.year, dt.hour, dt.minute)
    }

    /** Amanhã às 18:00, usado como prazo padrão de uma nova pendência. */
    fun prazoPadrao(agora: Long): Long =
        dia(agora).plusDays(1).atTime(18, 0).atZone(zona).toInstant().toEpochMilli()

    fun interpretar(digitos: String): PrazoInterpretado {
        if (digitos.length != 12 || digitos.any { !it.isDigit() }) {
            return PrazoInterpretado.Erro("Informe a data e a hora completas (dd/mm/aaaa · hh:mm).")
        }
        val dia = digitos.substring(0, 2).toInt()
        val mes = digitos.substring(2, 4).toInt()
        val ano = digitos.substring(4, 8).toInt()
        val hora = digitos.substring(8, 10).toInt()
        val minuto = digitos.substring(10, 12).toInt()

        val data = try {
            LocalDate.of(ano, mes, dia)
        } catch (e: DateTimeException) {
            return PrazoInterpretado.Erro("Informe uma data válida.")
        }
        if (hora !in 0..23 || minuto !in 0..59) {
            return PrazoInterpretado.Erro("Informe uma hora válida entre 00:00 e 23:59.")
        }
        val millis = LocalDateTime.of(data, LocalTime.of(hora, minuto))
            .atZone(zona).toInstant().toEpochMilli()
        return PrazoInterpretado.Ok(millis)
    }
}
