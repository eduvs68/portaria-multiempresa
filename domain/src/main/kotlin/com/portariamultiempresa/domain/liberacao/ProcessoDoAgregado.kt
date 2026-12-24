package com.portariamultiempresa.domain.liberacao

import com.portariamultiempresa.domain.comum.exigir
import java.time.LocalDate
import java.util.UUID

enum class EtapaDoProcesso { CADASTRO, DOCUMENTOS, CONSULTA_DE_RISCO, LIBERADO }

/** Caminho do agregado até ser liberado. Uma pendência, como "Falta CNH", impede de avançar. */
data class ProcessoDoAgregado(
    val id: UUID,
    val agregadoId: UUID,
    val etapa: EtapaDoProcesso = EtapaDoProcesso.CADASTRO,
    val pendencias: List<String> = emptyList(),
    val liberadoEm: LocalDate? = null,
    val ultimaEntradaEm: LocalDate? = null,
) {
    init {
        exigir((etapa == EtapaDoProcesso.LIBERADO) == (liberadoEm != null)) {
            "A data de liberação é obrigatória para quem está liberado, e só para ele"
        }
    }

    val liberado get() = etapa == EtapaDoProcesso.LIBERADO

    fun avancar(hoje: LocalDate): ProcessoDoAgregado {
        exigir(!liberado) { "O agregado já está liberado" }
        exigir(pendencias.isEmpty()) { "Resolva antes: ${pendencias.joinToString()}" }
        val proxima = EtapaDoProcesso.entries[etapa.ordinal + 1]
        return copy(etapa = proxima, liberadoEm = hoje.takeIf { proxima == EtapaDoProcesso.LIBERADO })
    }

    fun adicionarPendencia(pendencia: String): ProcessoDoAgregado {
        exigir(pendencia.isNotBlank()) { "Descreva a pendência" }
        return copy(pendencias = pendencias + pendencia)
    }

    fun resolverPendencia(pendencia: String): ProcessoDoAgregado {
        exigir(pendencia in pendencias) { "Pendência não encontrada: $pendencia" }
        return copy(pendencias = pendencias - pendencia)
    }

    fun registrarEntrada(hoje: LocalDate): ProcessoDoAgregado {
        exigir(liberado) { "O agregado ainda não está liberado" }
        return copy(ultimaEntradaEm = hoje)
    }

    /** Fica inativo depois de 30 dias sem entrada. É só um aviso: não impede a entrada. */
    fun inativo(hoje: LocalDate): Boolean {
        val referencia = listOfNotNull(liberadoEm, ultimaEntradaEm).maxOrNull() ?: return false
        return hoje.isAfter(referencia.plusDays(DIAS_ATE_INATIVAR))
    }

    companion object {
        const val DIAS_ATE_INATIVAR = 30L
    }
}
