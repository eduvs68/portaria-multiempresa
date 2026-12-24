package com.portariamultiempresa.domain.rota

import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant
import java.util.UUID

/** Uma entrega dentro da rota, com o que aconteceu no cliente. */
data class Parada(
    val entregaId: UUID,
    val resultado: ResultadoParada? = null,
)

data class ResultadoParada(
    val chegouEm: Instant,
    val entregue: Boolean,
    val motivoDaFalha: String? = null,
) {
    init {
        exigir(entregue == motivoDaFalha.isNullOrBlank()) {
            "O motivo é obrigatório quando a entrega falha, e só nesse caso"
        }
    }
}
