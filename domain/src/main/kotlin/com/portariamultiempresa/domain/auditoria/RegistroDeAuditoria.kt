package com.portariamultiempresa.domain.auditoria

import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant
import java.util.UUID

/** Quem fez o quê, e quando. Não tem métodos que mudam nada, porque um registro nunca é alterado. */
data class RegistroDeAuditoria(
    val id: UUID,
    val autorId: UUID,
    val acao: String,
    val item: String,
    val itemId: UUID,
    val em: Instant,
    val empresaId: UUID? = null,
    val filialId: UUID? = null,
    val detalhes: String? = null,
) {
    init {
        exigir(acao.isNotBlank() && item.isNotBlank()) { "O registro precisa da ação e do item afetado" }
    }
}
