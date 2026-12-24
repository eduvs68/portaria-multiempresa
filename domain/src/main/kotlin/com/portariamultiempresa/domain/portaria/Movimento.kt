package com.portariamultiempresa.domain.portaria

import com.portariamultiempresa.domain.comum.exigir
import com.portariamultiempresa.domain.frota.SituacaoVeiculo
import com.portariamultiempresa.domain.frota.Veiculo
import com.portariamultiempresa.domain.liberacao.Autorizacao
import com.portariamultiempresa.domain.pessoa.Pessoa
import java.time.Instant
import java.util.UUID

enum class Sentido { ENTRADA, SAIDA }

enum class QuemPassa { PESSOA, VEICULO }

/** Quem está no portão e quem registra. */
data class Portao(
    val filialId: UUID,
    val porteiroId: UUID,
)

/** Uma tentativa de entrar ou sair. Quando é barrada, fica registrada com o motivo. */
data class Movimento(
    val id: UUID,
    val empresaId: UUID,
    val portao: Portao,
    val sentido: Sentido,
    val quemPassa: QuemPassa,
    val referenciaId: UUID,
    val identificacao: String,
    val em: Instant,
    val bloqueio: String? = null,
) {
    init {
        exigir(bloqueio == null || bloqueio.isNotBlank()) { "O bloqueio precisa de um motivo" }
    }

    val passou get() = bloqueio == null

    companion object {
        fun entradaDe(
            id: UUID,
            pessoa: Pessoa,
            autorizacao: Autorizacao,
            portao: Portao,
            em: Instant,
        ): Movimento {
            val motivo = (autorizacao as? Autorizacao.Negada)?.motivo
            return dePessoa(id, pessoa, Sentido.ENTRADA, portao, em).copy(bloqueio = motivo)
        }

        /** A saída de uma pessoa que está dentro nunca é barrada. */
        fun saidaDe(
            id: UUID,
            pessoa: Pessoa,
            portao: Portao,
            em: Instant,
        ) = dePessoa(id, pessoa, Sentido.SAIDA, portao, em)

        fun entradaDe(
            id: UUID,
            veiculo: Veiculo,
            portao: Portao,
            em: Instant,
        ) = deVeiculo(id, veiculo, Sentido.ENTRADA, portao, em)

        /** Veículo fora de uso não sai. */
        fun saidaDe(
            id: UUID,
            veiculo: Veiculo,
            portao: Portao,
            em: Instant,
        ): Movimento {
            val foraDeUso = veiculo.situacao == SituacaoVeiculo.FORA_DE_USO
            val motivo = if (foraDeUso) "Veículo fora de uso: ${veiculo.motivoForaDeUso}" else null
            return deVeiculo(id, veiculo, Sentido.SAIDA, portao, em).copy(bloqueio = motivo)
        }

        private fun dePessoa(
            id: UUID,
            pessoa: Pessoa,
            sentido: Sentido,
            portao: Portao,
            em: Instant,
        ) = Movimento(id, pessoa.empresaId, portao, sentido, QuemPassa.PESSOA, pessoa.id, pessoa.nome, em)

        private fun deVeiculo(
            id: UUID,
            veiculo: Veiculo,
            sentido: Sentido,
            portao: Portao,
            em: Instant,
        ) = Movimento(id, veiculo.empresaId, portao, sentido, QuemPassa.VEICULO, veiculo.id, veiculo.placa.valor, em)
    }
}

/** Quem ou o que está dentro agora: o último movimento que passou foi uma entrada. */
fun List<Movimento>.quemEstaDentro(): List<Movimento> =
    filter { it.passou }
        .groupBy { it.referenciaId }
        .mapNotNull { (_, movimentos) -> movimentos.maxBy { it.em }.takeIf { it.sentido == Sentido.ENTRADA } }
