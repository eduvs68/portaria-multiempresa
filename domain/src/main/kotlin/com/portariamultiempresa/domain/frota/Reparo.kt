package com.portariamultiempresa.domain.frota

import com.portariamultiempresa.domain.comum.exigir
import com.portariamultiempresa.domain.usuario.Usuario
import java.time.Instant
import java.util.UUID

enum class SituacaoReparo { PEDIDO, EM_ANDAMENTO, CONCLUIDO }

/** O que um veículo precisa consertar. Qualquer pessoa pode pedir, e a oficina executa. */
data class Reparo(
    val id: UUID,
    val empresaId: UUID,
    val veiculoId: UUID,
    val motivo: String,
    val pedidoPor: UUID,
    val pedidoEm: Instant,
    val iniciadoEm: Instant? = null,
    val concluidoEm: Instant? = null,
    val parecer: String? = null,
) {
    init {
        exigir(motivo.isNotBlank()) { "O reparo precisa de um motivo" }
    }

    val situacao
        get() =
            when {
                concluidoEm != null -> SituacaoReparo.CONCLUIDO
                iniciadoEm != null -> SituacaoReparo.EM_ANDAMENTO
                else -> SituacaoReparo.PEDIDO
            }

    fun iniciar(
        por: Usuario,
        agora: Instant,
    ): Reparo {
        exigirOficina(por)
        exigir(situacao == SituacaoReparo.PEDIDO) { "O reparo já foi iniciado" }
        return copy(iniciadoEm = agora)
    }

    fun concluir(
        por: Usuario,
        parecer: String,
        agora: Instant,
    ): Reparo {
        exigirOficina(por)
        exigir(situacao == SituacaoReparo.EM_ANDAMENTO) { "Só um reparo em andamento pode ser concluído" }
        return copy(concluidoEm = agora, parecer = parecer)
    }

    private fun exigirOficina(usuario: Usuario) =
        exigir(usuario.podeCuidarDaManutencao && usuario.alcancaEmpresa(empresaId)) {
            "${usuario.nome} não pode cuidar deste reparo"
        }
}
