package com.portariamultiempresa.domain.rota

import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.comum.exigir
import com.portariamultiempresa.domain.entrega.Entrega
import com.portariamultiempresa.domain.entrega.EtapaEntrega
import com.portariamultiempresa.domain.frota.SituacaoVeiculo
import com.portariamultiempresa.domain.frota.Veiculo
import com.portariamultiempresa.domain.pessoa.Motorista
import com.portariamultiempresa.domain.usuario.Papel
import com.portariamultiempresa.domain.usuario.Usuario
import java.time.Instant
import java.util.UUID

enum class SituacaoRota { PLANEJADA, INICIO_DECLARADO, EM_ANDAMENTO, VOLTA_DECLARADA, ENCERRADA }

/**
 * A viagem de um motorista, da saída até a volta, com uma ou mais entregas.
 * Uma pessoa declara o início e a volta, e outra confirma.
 */
data class Rota(
    val id: UUID,
    val empresaId: UUID,
    val filialId: UUID,
    val motoristaId: UUID,
    val usuarioDoMotorista: UUID?,
    val veiculoId: UUID,
    val montadaPor: UUID,
    val papelDeQuemMontou: Papel,
    val paradas: List<Parada>,
    val previsaoDeVolta: Instant? = null,
    val inicio: Declaracao? = null,
    val volta: Declaracao? = null,
    val recusas: List<Recusa> = emptyList(),
) {
    init {
        exigir(paradas.isNotEmpty()) { "A rota precisa de ao menos uma entrega" }
        exigir(paradas.distinctBy { it.entregaId }.size == paradas.size) { "A mesma entrega está repetida na rota" }
        exigir(volta == null || inicio?.confirmada == true) { "A rota não pode voltar sem ter começado" }
    }

    val situacao
        get() =
            when {
                volta?.confirmada == true -> SituacaoRota.ENCERRADA
                volta != null -> SituacaoRota.VOLTA_DECLARADA
                inicio?.confirmada == true -> SituacaoRota.EM_ANDAMENTO
                inicio != null -> SituacaoRota.INICIO_DECLARADO
                else -> SituacaoRota.PLANEJADA
            }

    /** O rastreamento começa já na declaração do início, para não perder o começo do trajeto. */
    val deveSerRastreada get() = inicio != null && volta == null

    fun estaAtrasada(agora: Instant) = previsaoDeVolta != null && (volta?.aconteceuEm ?: agora).isAfter(previsaoDeVolta)

    fun declararInicio(
        por: Usuario,
        aconteceuEm: Instant,
        agora: Instant,
        motivo: String? = null,
    ): Rota {
        exigirSituacao(SituacaoRota.PLANEJADA)
        return copy(inicio = declarar(por, aconteceuEm, agora, motivo))
    }

    fun confirmarInicio(
        por: Usuario,
        agora: Instant,
    ): Rota {
        val declaracao = pendente(Momento.INICIO)
        return copy(inicio = confirmar(declaracao, por, agora))
    }

    fun recusarInicio(
        por: Usuario,
        motivo: String,
        agora: Instant,
    ): Rota {
        val recusa = recusar(Momento.INICIO, por, motivo, agora)
        return copy(inicio = null, recusas = recusas + recusa)
    }

    fun registrarParada(
        entregaId: UUID,
        resultado: ResultadoParada,
        agora: Instant,
    ): Rota {
        exigirSituacao(SituacaoRota.EM_ANDAMENTO)
        val parada =
            paradas.find { it.entregaId == entregaId }
                ?: throw RegraDeNegocioException("Esta entrega não faz parte da rota")
        exigir(parada.resultado == null) { "O resultado desta parada já foi registrado" }
        exigirDentroDaRota(resultado.chegouEm, agora)
        return copy(paradas = paradas.map { if (it == parada) it.copy(resultado = resultado) else it })
    }

    fun declararVolta(
        por: Usuario,
        aconteceuEm: Instant,
        agora: Instant,
        motivo: String? = null,
    ): Rota {
        exigirSituacao(SituacaoRota.EM_ANDAMENTO)
        exigir(paradas.all { it.resultado != null }) { "Registre o resultado de todas as entregas antes da volta" }
        exigirDentroDaRota(aconteceuEm, agora)
        exigir(paradas.none { it.resultado?.chegouEm?.isAfter(aconteceuEm) == true }) {
            "A volta não pode ser antes da última entrega"
        }
        return copy(volta = declarar(por, aconteceuEm, agora, motivo))
    }

    fun confirmarVolta(
        por: Usuario,
        agora: Instant,
    ): Rota {
        val declaracao = pendente(Momento.VOLTA)
        return copy(volta = confirmar(declaracao, por, agora))
    }

    fun recusarVolta(
        por: Usuario,
        motivo: String,
        agora: Instant,
    ): Rota {
        val recusa = recusar(Momento.VOLTA, por, motivo, agora)
        return copy(volta = null, recusas = recusas + recusa)
    }

    /** Declara o motorista da rota. No lugar dele, só quem montou a rota ou alguém acima, com um motivo. */
    private fun declarar(
        por: Usuario,
        aconteceuEm: Instant,
        agora: Instant,
        motivo: String?,
    ): Declaracao {
        val ehMotorista = por.id == usuarioDoMotorista
        val ehResponsavel = por.id == montadaPor || por.papel.estaAcimaDe(papelDeQuemMontou)
        exigir(por.ativo && por.alcancaEmpresa(empresaId) && (ehMotorista || ehResponsavel)) {
            "Só o motorista, quem montou a rota ou alguém acima pode declarar"
        }
        exigir(ehMotorista || !motivo.isNullOrBlank()) { "Informe por que o motorista não declarou" }
        exigir(!aconteceuEm.isAfter(agora)) { "A hora não pode ser no futuro" }
        return Declaracao(por.id, aconteceuEm, agora, motivo)
    }

    private fun confirmar(
        declaracao: Declaracao,
        por: Usuario,
        agora: Instant,
    ): Declaracao {
        exigirQuePodeResponder(declaracao, por)
        return declaracao.copy(confirmacao = Confirmacao(por.id, agora))
    }

    private fun recusar(
        momento: Momento,
        por: Usuario,
        motivo: String,
        agora: Instant,
    ): Recusa {
        val declaracao = pendente(momento)
        exigirQuePodeResponder(declaracao, por)
        exigir(motivo.isNotBlank()) { "Informe o motivo da recusa" }
        return Recusa(momento, declaracao, por.id, motivo, agora)
    }

    private fun exigirQuePodeResponder(
        declaracao: Declaracao,
        por: Usuario,
    ) {
        exigir(por.id != declaracao.declaradaPor) { "Quem declarou não pode confirmar nem recusar" }
        exigir(por.podeConfirmarRota && por.alcancaEmpresa(empresaId)) {
            "${por.nome} não pode confirmar nem recusar esta rota"
        }
    }

    private fun pendente(momento: Momento): Declaracao {
        val declaracao = if (momento == Momento.INICIO) inicio else volta
        return declaracao?.takeUnless { it.confirmada }
            ?: throw RegraDeNegocioException("Não há declaração de $momento esperando confirmação")
    }

    private fun exigirDentroDaRota(
        hora: Instant,
        agora: Instant,
    ) {
        exigir(inicio != null && !hora.isBefore(inicio.aconteceuEm)) { "A hora não pode ser antes do início da rota" }
        exigir(!hora.isAfter(agora)) { "A hora não pode ser no futuro" }
    }

    private fun exigirSituacao(esperada: SituacaoRota) = exigir(situacao == esperada) { "A rota está $situacao, e deveria estar $esperada" }

    companion object {
        /** O escritório monta a rota. Tudo nela precisa ser da mesma empresa. */
        fun montar(
            id: UUID,
            filialId: UUID,
            motorista: Motorista,
            veiculo: Veiculo,
            entregas: List<Entrega>,
            por: Usuario,
            previsaoDeVolta: Instant? = null,
        ): Rota {
            val empresaId = veiculo.empresaId
            exigir(por.podeMontarRota && por.alcancaEmpresa(empresaId)) { "${por.nome} não pode montar esta rota" }
            exigir(motorista.empresaId == empresaId && entregas.all { it.empresaId == empresaId }) {
                "Motorista, veículo e entregas devem ser da mesma empresa"
            }
            exigir(motorista.ativo) { "O motorista ${motorista.nome} está inativo" }
            exigir(veiculo.situacao != SituacaoVeiculo.FORA_DE_USO) { "O veículo ${veiculo.placa} está fora de uso" }
            exigir(entregas.all { it.etapa == EtapaEntrega.EM_PREPARACAO || it.etapa == EtapaEntrega.PRONTA }) {
                "Só entregas em preparação ou prontas podem entrar em uma rota"
            }
            return Rota(
                id = id,
                empresaId = empresaId,
                filialId = filialId,
                motoristaId = motorista.id,
                usuarioDoMotorista = motorista.usuarioId,
                veiculoId = veiculo.id,
                montadaPor = por.id,
                papelDeQuemMontou = por.papel,
                paradas = entregas.map { Parada(it.id) },
                previsaoDeVolta = previsaoDeVolta,
            )
        }
    }
}
