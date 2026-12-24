package com.portariamultiempresa.domain.pessoa

import com.portariamultiempresa.domain.comum.Documento
import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

/** Quem se relaciona com a empresa. Ter cadastro aqui não significa ter login no sistema. */
sealed interface Pessoa {
    val id: UUID
    val empresaId: UUID
    val filialId: UUID
    val nome: String
}

/** Dirige as rotas. O usuário é o login com que ele declara o início e a volta. */
data class Motorista(
    override val id: UUID,
    override val empresaId: UUID,
    override val filialId: UUID,
    override val nome: String,
    val documento: Documento,
    val usuarioId: UUID? = null,
    val ativo: Boolean = true,
) : Pessoa {
    init {
        exigirNome(nome)
    }

    fun vincularUsuario(usuarioId: UUID) = copy(usuarioId = usuarioId)

    fun desativar() = copy(ativo = false)

    fun reativar() = copy(ativo = true)
}

enum class SituacaoFuncionario { EM_ADMISSAO, CONVITE_ENVIADO, ATIVO, AFASTADO, INATIVO }

/** Funcionário da empresa. O gestor é um funcionário com cargo. */
data class Funcionario(
    override val id: UUID,
    override val empresaId: UUID,
    override val filialId: UUID,
    override val nome: String,
    val area: String,
    val cargo: String? = null,
    val documento: Documento? = null,
    val situacao: SituacaoFuncionario = SituacaoFuncionario.EM_ADMISSAO,
) : Pessoa {
    init {
        exigirNome(nome)
    }

    fun mudarSituacao(nova: SituacaoFuncionario) = copy(situacao = nova)
}

/** Motorista com veículo próprio, que presta serviço à empresa. */
data class Agregado(
    override val id: UUID,
    override val empresaId: UUID,
    override val filialId: UUID,
    override val nome: String,
    val documento: Documento,
    val placa: Placa,
    val modelo: String,
    val rastreado: Boolean = false,
    val ajudante: String? = null,
) : Pessoa {
    init {
        exigirNome(nome)
    }

    fun trocarVeiculo(
        placa: Placa,
        modelo: String,
        rastreado: Boolean,
    ) = copy(placa = placa, modelo = modelo, rastreado = rastreado)
}

/** Pessoa de fora, que depende de uma consulta de risco para entrar. */
data class Terceiro(
    override val id: UUID,
    override val empresaId: UUID,
    override val filialId: UUID,
    override val nome: String,
    val documento: Documento,
) : Pessoa {
    init {
        exigirNome(nome)
    }
}

/** Vem falar com um responsável, em uma área. */
data class Visitante(
    override val id: UUID,
    override val empresaId: UUID,
    override val filialId: UUID,
    override val nome: String,
    val documento: Documento,
    val area: String,
    val responsavel: String,
    val placa: Placa? = null,
) : Pessoa {
    init {
        exigirNome(nome)
        exigir(area.isNotBlank() && responsavel.isNotBlank()) { "O visitante precisa de área e responsável" }
    }
}

private fun exigirNome(nome: String) = exigir(nome.isNotBlank()) { "A pessoa precisa de um nome" }
