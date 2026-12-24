package com.portariamultiempresa.domain.liberacao

import com.portariamultiempresa.domain.comum.exigir
import java.time.LocalDate
import java.util.UUID

enum class SituacaoConsulta { ATIVO, A_CONSULTAR, NAO_LIBERADO }

/** Verificação de um terceiro. Vale 93 dias, e o último dia ainda conta. */
data class ConsultaDeRisco(
    val id: UUID,
    val terceiroId: UUID,
    val feitaEm: LocalDate,
    val aprovada: Boolean,
) {
    val validaAte: LocalDate get() = feitaEm.plusDays(DIAS_DE_VALIDADE)

    /** A reprovação vale sempre, seja qual for a data. */
    fun situacao(hoje: LocalDate) =
        when {
            !aprovada -> SituacaoConsulta.NAO_LIBERADO
            hoje.isAfter(validaAte) -> SituacaoConsulta.A_CONSULTAR
            else -> SituacaoConsulta.ATIVO
        }

    companion object {
        const val DIAS_DE_VALIDADE = 93L

        fun registrar(
            id: UUID,
            terceiroId: UUID,
            feitaEm: LocalDate,
            aprovada: Boolean,
            hoje: LocalDate,
        ): ConsultaDeRisco {
            exigir(!feitaEm.isAfter(hoje)) { "A data da consulta não pode ser futura" }
            return ConsultaDeRisco(id, terceiroId, feitaEm, aprovada)
        }
    }
}
