package com.portariamultiempresa.domain.empresa

import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

enum class SituacaoEmpresa { EM_IMPLANTACAO, ATIVA, SUSPENSA }

/** Empresa cliente da plataforma. Tudo no sistema pertence a uma empresa. */
data class Empresa(
    val id: UUID,
    val nome: String,
    val cnpj: Cnpj,
    val filiais: List<Filial> = emptyList(),
    val situacao: SituacaoEmpresa = SituacaoEmpresa.EM_IMPLANTACAO,
) {
    init {
        exigir(nome.isNotBlank()) { "A empresa precisa de um nome" }
        exigir(filiais.distinctBy { it.codigo }.size == filiais.size) { "Há filiais com o mesmo código" }
    }

    /** Quem é de uma empresa suspensa não entra no sistema. */
    val permiteAcesso get() = situacao != SituacaoEmpresa.SUSPENSA

    fun ativar(): Empresa {
        exigir(situacao != SituacaoEmpresa.ATIVA) { "A empresa já está ativa" }
        return copy(situacao = SituacaoEmpresa.ATIVA)
    }

    fun suspender(): Empresa {
        exigir(situacao != SituacaoEmpresa.SUSPENSA) { "A empresa já está suspensa" }
        return copy(situacao = SituacaoEmpresa.SUSPENSA)
    }

    fun adicionarFilial(filial: Filial) = copy(filiais = filiais + filial)

    fun temFilial(filialId: UUID) = filiais.any { it.id == filialId }
}
