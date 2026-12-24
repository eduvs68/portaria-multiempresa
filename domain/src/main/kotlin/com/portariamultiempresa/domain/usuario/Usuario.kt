package com.portariamultiempresa.domain.usuario

import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

/** Quem entra no sistema. O admin não pertence a uma empresa e alcança todas. */
data class Usuario(
    val id: UUID,
    val nome: String,
    val email: String,
    val papel: Papel,
    val empresaId: UUID?,
    val ativo: Boolean = true,
) {
    init {
        exigir(nome.isNotBlank()) { "O usuário precisa de um nome" }
        exigir("@" in email) { "E-mail inválido: $email" }
        exigir((papel == Papel.ADMIN) == (empresaId == null)) {
            "Todo usuário pertence a uma empresa, menos o admin"
        }
    }

    val podeMontarRota get() = ativo && papel.alcanca(Papel.ESCRITORIO)

    val podeConfirmarRota get() = ativo && papel.alcanca(Papel.ESCRITORIO)

    val podeAvaliarEntrega get() = ativo && papel.alcanca(Papel.ESCRITORIO)

    val podeCuidarDaManutencao get() = ativo && (papel == Papel.OFICINA || papel.alcanca(Papel.EMPRESARIO))

    fun alcancaEmpresa(empresaId: UUID) = papel == Papel.ADMIN || this.empresaId == empresaId

    fun desativar() = copy(ativo = false)

    fun reativar() = copy(ativo = true)
}
