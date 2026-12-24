package com.portariamultiempresa.domain.ocorrencia

import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant
import java.util.UUID

enum class AlvoDoDano { CARGA, VEICULO }

/** Dano ou problema em uma rota, na carga ou no veículo. As fotos são os endereços dos arquivos. */
data class Ocorrencia(
    val id: UUID,
    val empresaId: UUID,
    val rotaId: UUID,
    val alvo: AlvoDoDano,
    val descricao: String,
    val registradaPor: UUID,
    val aconteceuEm: Instant,
    val entregaId: UUID? = null,
    val veiculoId: UUID? = null,
    val fotos: List<String> = emptyList(),
    val resolucao: Resolucao? = null,
) {
    init {
        exigir(descricao.isNotBlank()) { "Descreva o que aconteceu" }
        when (alvo) {
            AlvoDoDano.CARGA -> exigir(entregaId != null) { "Dano na carga precisa indicar a entrega" }
            AlvoDoDano.VEICULO -> exigir(veiculoId != null) { "Dano no veículo precisa indicar o veículo" }
        }
    }

    val aberta get() = resolucao == null

    fun resolver(resolucao: Resolucao): Ocorrencia {
        exigir(aberta) { "A ocorrência já foi resolvida" }
        return copy(resolucao = resolucao)
    }
}

data class Resolucao(
    val resolvidaPor: UUID,
    val em: Instant,
    val descricao: String,
) {
    init {
        exigir(descricao.isNotBlank()) { "Descreva como foi resolvida" }
    }
}
