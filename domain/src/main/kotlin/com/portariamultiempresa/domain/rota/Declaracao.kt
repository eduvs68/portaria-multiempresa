package com.portariamultiempresa.domain.rota

import java.time.Instant
import java.util.UUID

enum class Momento { INICIO, VOLTA }

/**
 * Alguém declarou que a rota começou ou voltou. Só vale de fato depois que outra pessoa confirma.
 * A hora em que aconteceu pode ser anterior à hora do registro.
 */
data class Declaracao(
    val declaradaPor: UUID,
    val aconteceuEm: Instant,
    val registradaEm: Instant,
    val motivo: String? = null,
    val confirmacao: Confirmacao? = null,
) {
    val confirmada get() = confirmacao != null
}

data class Confirmacao(
    val confirmadaPor: UUID,
    val em: Instant,
)

/** Quem deveria confirmar não aceitou, e a rota voltou para a situação anterior. */
data class Recusa(
    val momento: Momento,
    val declaracao: Declaracao,
    val recusadaPor: UUID,
    val motivo: String,
    val em: Instant,
)
