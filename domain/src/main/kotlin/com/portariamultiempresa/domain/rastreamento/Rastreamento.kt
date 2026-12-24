package com.portariamultiempresa.domain.rastreamento

import com.portariamultiempresa.domain.comum.exigir
import com.portariamultiempresa.domain.rota.Rota
import java.time.Duration
import java.time.Instant
import java.util.UUID

/** Onde o motorista esteve durante uma rota, em ordem de hora. */
data class Rastreamento(
    val rotaId: UUID,
    val percurso: List<Posicao> = emptyList(),
) {
    val ultimaPosicao get() = percurso.lastOrNull()

    /** Só guarda posição durante a rota. Um sinal atrasado entra no lugar certo do percurso. */
    fun registrar(
        posicao: Posicao,
        rota: Rota,
    ): Rastreamento {
        exigir(rota.id == rotaId) { "A posição é de outra rota" }
        exigir(rota.deveSerRastreada) { "A rota não está na rua" }
        exigir(rota.inicio != null && !posicao.em.isBefore(rota.inicio.aconteceuEm)) {
            "A posição é anterior ao início da rota"
        }
        return copy(percurso = (percurso + posicao).sortedBy { it.em })
    }

    /** Verdadeiro quando nada chegou, ou quando a última posição já passou da tolerância. */
    fun semSinal(
        agora: Instant,
        tolerancia: Duration,
    ): Boolean {
        val ultima = ultimaPosicao ?: return true
        return Duration.between(ultima.em, agora) > tolerancia
    }
}
