package com.portariamultiempresa.domain.auditoria

import com.portariamultiempresa.domain.comum.Documento
import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant
import java.util.UUID

/**
 * Quem fez o quê, e quando. Não tem métodos que mudam nada, porque um registro nunca é alterado.
 * O autor é a conta do usuário ou, para quem não tem conta, como um terceiro, o documento.
 */
data class RegistroDeAuditoria(
    val id: UUID,
    val acao: Acao,
    val item: String,
    val itemId: UUID,
    val em: Instant,
    val autorId: UUID? = null,
    val documentoDoAutor: Documento? = null,
    val empresaId: UUID? = null,
    val filialId: UUID? = null,
    val detalhes: String? = null,
) {
    init {
        exigir(item.isNotBlank()) { "O registro precisa do item afetado" }
        exigir(autorId != null || documentoDoAutor != null) { "O registro precisa da conta ou do documento de quem fez" }
    }
}
