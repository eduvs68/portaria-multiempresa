package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.entrega.EtapaEntrega
import com.portariamultiempresa.domain.entrega.TipoEntrega
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EntregaTest {
    @Test
    fun `so conclui na volta e guarda a chegada separada`() {
        val entregue = entrega().marcarPronta().sairEmRota().registrarEntregue(depois(60))
        assertEquals(EtapaEntrega.ENTREGUE_NO_CLIENTE, entregue.etapa)

        val concluida = entregue.concluir(depois(120))
        assertEquals(depois(60), concluida.chegadaNoClienteEm)
        assertEquals(depois(120), concluida.concluidaEm)
    }

    @Test
    fun `nao pula etapas`() {
        assertFailsWith<RegraDeNegocioException> { entrega().sairEmRota() }
        assertFailsWith<RegraDeNegocioException> { entrega().marcarPronta().sairEmRota().concluir(depois(60)) }
    }

    @Test
    fun `entrega exige nota fiscal e coleta exige quem autorizou`() {
        val semNota = entrega().copy(notaFiscal = null)
        assertFailsWith<RegraDeNegocioException> { semNota.marcarPronta() }

        val coleta = semNota.copy(tipo = TipoEntrega.COLETA)
        assertFailsWith<RegraDeNegocioException> { coleta.marcarPronta() }
        assertEquals(EtapaEntrega.PRONTA, coleta.copy(autorizadaPor = "Responsável").marcarPronta().etapa)
    }

    @Test
    fun `a que falhou pode sair de novo`() {
        val falhou = entrega().marcarPronta().sairEmRota().registrarFalha("Cliente ausente", depois(60))
        assertFailsWith<RegraDeNegocioException> { falhou.concluir(depois(120)) }
        assertEquals(
            EtapaEntrega.EM_ROTA,
            falhou
                .prepararNovaSaida()
                .marcarPronta()
                .sairEmRota()
                .etapa,
        )
    }
}
