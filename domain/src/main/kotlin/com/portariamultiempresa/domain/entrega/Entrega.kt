package com.portariamultiempresa.domain.entrega

import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.comum.exigir
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class TipoEntrega { ENTREGA, COLETA }

enum class EtapaEntrega { EM_PREPARACAO, PRONTA, EM_ROTA, ENTREGUE_NO_CLIENTE, NAO_ENTREGUE, CONCLUIDA }

data class Carga(
    val descricao: String,
    val volumes: Int = 1,
    val pesoKg: BigDecimal? = null,
) {
    init {
        exigir(descricao.isNotBlank()) { "A carga precisa de uma descrição" }
        exigir(volumes > 0) { "A carga precisa de ao menos um volume" }
        exigir(pesoKg == null || pesoKg.signum() > 0) { "O peso deve ser maior que zero" }
    }
}

/**
 * O ciclo do pedido de um cliente, da preparação da carga até a volta do veículo.
 * Se falhar, pode sair de novo em outra rota.
 * O endereço é uma cópia: se o cliente mudar depois, a entrega continua mostrando para onde foi.
 */
data class Entrega(
    val id: UUID,
    val empresaId: UUID,
    val filialId: UUID,
    val destinatarioId: UUID,
    val endereco: Endereco,
    val carga: Carga,
    val valor: BigDecimal,
    val tipo: TipoEntrega = TipoEntrega.ENTREGA,
    val notaFiscal: String? = null,
    val autorizadaPor: String? = null,
    val etapa: EtapaEntrega = EtapaEntrega.EM_PREPARACAO,
    val chegadaNoClienteEm: Instant? = null,
    val motivoDaFalha: String? = null,
    val concluidaEm: Instant? = null,
) {
    init {
        exigir(valor.signum() >= 0) { "O valor da entrega não pode ser negativo" }
    }

    val passouPeloCliente
        get() =
            etapa in setOf(EtapaEntrega.ENTREGUE_NO_CLIENTE, EtapaEntrega.NAO_ENTREGUE, EtapaEntrega.CONCLUIDA)

    /** Entrega exige nota fiscal. Coleta exige quem autorizou. */
    fun marcarPronta(): Entrega {
        exigirEtapa(EtapaEntrega.EM_PREPARACAO)
        when (tipo) {
            TipoEntrega.ENTREGA -> exigir(!notaFiscal.isNullOrBlank()) { "A entrega precisa da nota fiscal" }
            TipoEntrega.COLETA -> exigir(!autorizadaPor.isNullOrBlank()) { "A coleta precisa de quem autorizou" }
        }
        return copy(etapa = EtapaEntrega.PRONTA)
    }

    fun sairEmRota(): Entrega {
        exigirEtapa(EtapaEntrega.PRONTA)
        return copy(etapa = EtapaEntrega.EM_ROTA)
    }

    fun registrarEntregue(chegouEm: Instant): Entrega {
        exigirEtapa(EtapaEntrega.EM_ROTA)
        return copy(etapa = EtapaEntrega.ENTREGUE_NO_CLIENTE, chegadaNoClienteEm = chegouEm)
    }

    fun registrarFalha(
        motivo: String,
        chegouEm: Instant,
    ): Entrega {
        exigirEtapa(EtapaEntrega.EM_ROTA)
        exigir(motivo.isNotBlank()) { "Informe por que a entrega não foi feita" }
        return copy(etapa = EtapaEntrega.NAO_ENTREGUE, chegadaNoClienteEm = chegouEm, motivoDaFalha = motivo)
    }

    /** Só conclui quando o veículo volta. A hora fica separada da chegada no cliente. */
    fun concluir(voltaEm: Instant): Entrega {
        exigirEtapa(EtapaEntrega.ENTREGUE_NO_CLIENTE)
        exigir(chegadaNoClienteEm == null || !voltaEm.isBefore(chegadaNoClienteEm)) {
            "A volta não pode ser antes da chegada no cliente"
        }
        return copy(etapa = EtapaEntrega.CONCLUIDA, concluidaEm = voltaEm)
    }

    /** A entrega que falhou volta para a preparação. O histórico da tentativa fica na rota. */
    fun prepararNovaSaida(): Entrega {
        exigirEtapa(EtapaEntrega.NAO_ENTREGUE)
        return copy(etapa = EtapaEntrega.EM_PREPARACAO, chegadaNoClienteEm = null, motivoDaFalha = null)
    }

    private fun exigirEtapa(esperada: EtapaEntrega) {
        if (etapa != esperada) {
            throw RegraDeNegocioException("A entrega está na etapa $etapa, e deveria estar em $esperada")
        }
    }
}
