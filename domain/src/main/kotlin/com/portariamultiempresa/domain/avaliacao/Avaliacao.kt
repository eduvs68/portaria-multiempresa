package com.portariamultiempresa.domain.avaliacao

import com.portariamultiempresa.domain.comum.exigir
import com.portariamultiempresa.domain.entrega.Entrega
import com.portariamultiempresa.domain.usuario.Usuario
import java.time.Instant
import java.util.UUID

/** Como foi uma entrega, com nota de 1 a 5. */
data class Avaliacao(
    val id: UUID,
    val empresaId: UUID,
    val entregaId: UUID,
    val motoristaId: UUID,
    val nota: Int,
    val avaliadaPor: UUID,
    val em: Instant,
    val comentario: String? = null,
) {
    init {
        exigir(nota in 1..5) { "A nota deve ser de 1 a 5" }
    }

    companion object {
        fun avaliar(
            id: UUID,
            entrega: Entrega,
            motoristaId: UUID,
            nota: Int,
            por: Usuario,
            agora: Instant,
            comentario: String? = null,
        ): Avaliacao {
            exigir(por.podeAvaliarEntrega && por.alcancaEmpresa(entrega.empresaId)) {
                "${por.nome} não pode avaliar esta entrega"
            }
            exigir(entrega.passouPeloCliente) { "Só dá para avaliar depois da chegada no cliente" }
            return Avaliacao(id, entrega.empresaId, entrega.id, motoristaId, nota, por.id, agora, comentario)
        }
    }
}
