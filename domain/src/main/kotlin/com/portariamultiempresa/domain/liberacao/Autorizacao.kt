package com.portariamultiempresa.domain.liberacao

import com.portariamultiempresa.domain.pessoa.Agregado
import com.portariamultiempresa.domain.pessoa.Funcionario
import com.portariamultiempresa.domain.pessoa.Motorista
import com.portariamultiempresa.domain.pessoa.Pessoa
import com.portariamultiempresa.domain.pessoa.SituacaoFuncionario
import com.portariamultiempresa.domain.pessoa.Terceiro
import com.portariamultiempresa.domain.pessoa.Visitante
import java.time.LocalDate

/** Resposta à pergunta da portaria: esta pessoa pode entrar? */
sealed interface Autorizacao {
    data object Permitida : Autorizacao

    data class Negada(
        val motivo: String,
    ) : Autorizacao

    companion object {
        fun avaliar(
            pessoa: Pessoa,
            hoje: LocalDate,
            consulta: ConsultaDeRisco? = null,
            processo: ProcessoDoAgregado? = null,
        ): Autorizacao =
            when (pessoa) {
                is Visitante -> Permitida
                is Motorista -> if (pessoa.ativo) Permitida else Negada("Motorista inativo")
                is Funcionario -> avaliarFuncionario(pessoa)
                is Terceiro -> avaliarTerceiro(consulta?.takeIf { it.terceiroId == pessoa.id }, hoje)
                is Agregado -> avaliarAgregado(processo?.takeIf { it.agregadoId == pessoa.id })
            }

        private fun avaliarFuncionario(funcionario: Funcionario) =
            when (funcionario.situacao) {
                SituacaoFuncionario.ATIVO, SituacaoFuncionario.CONVITE_ENVIADO -> Permitida
                SituacaoFuncionario.EM_ADMISSAO -> Negada("Admissão ainda não concluída")
                SituacaoFuncionario.AFASTADO -> Negada("Funcionário afastado")
                SituacaoFuncionario.INATIVO -> Negada("Funcionário inativo")
            }

        private fun avaliarTerceiro(
            consulta: ConsultaDeRisco?,
            hoje: LocalDate,
        ) = when (consulta?.situacao(hoje)) {
            null -> Negada("Terceiro nunca consultado")
            SituacaoConsulta.NAO_LIBERADO -> Negada("Terceiro não liberado")
            SituacaoConsulta.A_CONSULTAR -> Negada("Consulta vencida")
            SituacaoConsulta.ATIVO -> Permitida
        }

        private fun avaliarAgregado(processo: ProcessoDoAgregado?) =
            if (processo?.liberado == true) Permitida else Negada("Agregado com cadastro em processo")
    }
}
