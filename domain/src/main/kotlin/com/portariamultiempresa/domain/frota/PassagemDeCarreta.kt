package com.portariamultiempresa.domain.frota

import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant
import java.util.UUID

/** Entrada e saída de uma carreta, própria ou de fora. O cavalo da saída pode ser outro. */
data class PassagemDeCarreta(
    val id: UUID,
    val empresaId: UUID,
    val filialId: UUID,
    val carreta: Placa,
    val transportadora: String,
    val entrada: Travessia,
    val saida: Travessia? = null,
    val liberadaPor: UUID? = null,
) {
    val dentro get() = saida == null

    fun registrarSaida(
        saida: Travessia,
        liberadaPor: UUID,
    ): PassagemDeCarreta {
        exigir(dentro) { "A carreta $carreta já saiu" }
        exigir(!saida.em.isBefore(entrada.em)) { "A saída não pode ser antes da entrada" }
        return copy(saida = saida, liberadaPor = liberadaPor)
    }
}

/** O que passou pelo portão com a carreta, na entrada ou na saída. */
data class Travessia(
    val cavalo: Placa,
    val motorista: String,
    val carregada: Boolean,
    val em: Instant,
)
