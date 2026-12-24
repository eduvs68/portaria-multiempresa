package com.portariamultiempresa.domain.avaliacao

import com.portariamultiempresa.domain.ocorrencia.Ocorrencia
import com.portariamultiempresa.domain.rota.Rota
import java.time.Instant
import java.util.UUID

/** Resumo calculado de um motorista. Não é guardado: nasce das rotas, avaliações e ocorrências. */
data class DesempenhoDoMotorista(
    val motoristaId: UUID,
    val rotas: Int,
    val rotasAtrasadas: Int,
    val entregasFeitas: Int,
    val entregasNaoFeitas: Int,
    val ocorrencias: Int,
    val notaMedia: Double?,
) {
    companion object {
        /** Conta só as rotas que já começaram. */
        fun calcular(
            motoristaId: UUID,
            rotas: List<Rota>,
            avaliacoes: List<Avaliacao>,
            ocorrencias: List<Ocorrencia>,
            agora: Instant,
        ): DesempenhoDoMotorista {
            val dele = rotas.filter { it.motoristaId == motoristaId && it.inicio?.confirmada == true }
            val idsDasRotas = dele.map { it.id }.toSet()
            val resultados = dele.flatMap { it.paradas }.mapNotNull { it.resultado }
            val notas = avaliacoes.filter { it.motoristaId == motoristaId }.map { it.nota }
            return DesempenhoDoMotorista(
                motoristaId = motoristaId,
                rotas = dele.size,
                rotasAtrasadas = dele.count { it.estaAtrasada(agora) },
                entregasFeitas = resultados.count { it.entregue },
                entregasNaoFeitas = resultados.count { !it.entregue },
                ocorrencias = ocorrencias.count { it.rotaId in idsDasRotas },
                notaMedia = notas.takeIf { it.isNotEmpty() }?.average(),
            )
        }
    }
}
