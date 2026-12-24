package com.portariamultiempresa.domain.frota

import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

enum class CategoriaVeiculo { CAMINHAO, CAVALO, CARRETA, FIORINO }

enum class SituacaoVeiculo { NO_PATIO, NA_RUA, FORA_DE_USO }

/** Veículo da empresa. Só sai se estiver no pátio, então nunca faz duas rotas ao mesmo tempo. */
data class Veiculo(
    val id: UUID,
    val empresaId: UUID,
    val placa: Placa,
    val categoria: CategoriaVeiculo,
    val modelo: String,
    val situacao: SituacaoVeiculo = SituacaoVeiculo.NO_PATIO,
    val motivoForaDeUso: String? = null,
) {
    init {
        exigir((situacao == SituacaoVeiculo.FORA_DE_USO) == !motivoForaDeUso.isNullOrBlank()) {
            "O motivo é obrigatório para veículo fora de uso, e só para ele"
        }
    }

    val disponivel get() = situacao == SituacaoVeiculo.NO_PATIO

    fun sair(): Veiculo {
        exigir(disponivel) { "O veículo $placa não está disponível para sair" }
        return copy(situacao = SituacaoVeiculo.NA_RUA)
    }

    fun voltar(): Veiculo {
        exigir(situacao == SituacaoVeiculo.NA_RUA) { "O veículo $placa não está na rua" }
        return copy(situacao = SituacaoVeiculo.NO_PATIO)
    }

    fun retirarDeUso(motivo: String): Veiculo {
        exigir(situacao != SituacaoVeiculo.NA_RUA) { "O veículo $placa está na rua" }
        return copy(situacao = SituacaoVeiculo.FORA_DE_USO, motivoForaDeUso = motivo)
    }

    fun devolverAoUso(): Veiculo {
        exigir(situacao == SituacaoVeiculo.FORA_DE_USO) { "O veículo $placa não está fora de uso" }
        return copy(situacao = SituacaoVeiculo.NO_PATIO, motivoForaDeUso = null)
    }
}
