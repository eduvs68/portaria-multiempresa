package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.rota.ResultadoParada
import com.portariamultiempresa.domain.rota.Rota
import com.portariamultiempresa.domain.rota.SituacaoRota
import com.portariamultiempresa.domain.usuario.Papel
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RotaTest {
    @Test
    fun `vai da montagem ao encerramento com duas pessoas em cada ponta`() {
        val montada = rota()
        assertEquals(SituacaoRota.PLANEJADA, montada.situacao)

        val declarada = montada.declararInicio(caminhoneiro, OITO_HORAS, OITO_HORAS)
        assertEquals(SituacaoRota.INICIO_DECLARADO, declarada.situacao)
        assertTrue(declarada.deveSerRastreada)

        val emAndamento = declarada.confirmarInicio(escritorio, depois(5))
        assertEquals(SituacaoRota.EM_ANDAMENTO, emAndamento.situacao)

        val voltando =
            emAndamento
                .comTudoEntregue()
                .declararVolta(caminhoneiro, depois(120), depois(120))
        assertEquals(SituacaoRota.VOLTA_DECLARADA, voltando.situacao)
        assertEquals(SituacaoRota.ENCERRADA, voltando.confirmarVolta(escritorio, depois(125)).situacao)
    }

    @Test
    fun `quem declarou nao confirma`() {
        val declarada = rota().declararInicio(escritorio, OITO_HORAS, OITO_HORAS, "Falha no celular")
        assertFailsWith<RegraDeNegocioException> { declarada.confirmarInicio(escritorio, depois(5)) }
        assertEquals(
            SituacaoRota.EM_ANDAMENTO,
            declarada.confirmarInicio(outroEscritorio, depois(5)).situacao,
        )
    }

    @Test
    fun `motorista nao confirma o que outra pessoa declarou`() {
        val declarada = rota().declararInicio(escritorio, OITO_HORAS, OITO_HORAS, "Esqueceu")
        assertFailsWith<RegraDeNegocioException> { declarada.confirmarInicio(caminhoneiro, depois(5)) }
    }

    @Test
    fun `no lugar do motorista so declara quem montou ou alguem acima e com motivo`() {
        val montada = rota()
        assertFailsWith<RegraDeNegocioException> {
            montada.declararInicio(outroEscritorio, OITO_HORAS, OITO_HORAS, "Esqueceu")
        }
        assertFailsWith<RegraDeNegocioException> { montada.declararInicio(empresario, OITO_HORAS, OITO_HORAS) }
        montada.declararInicio(empresario, OITO_HORAS, OITO_HORAS, "Esqueceu")
    }

    @Test
    fun `usuario de outra empresa nao declara nem confirma`() {
        val deFora = usuario(Papel.EMPRESARIO, UUID.randomUUID())
        assertFailsWith<RegraDeNegocioException> {
            rota().declararInicio(deFora, OITO_HORAS, OITO_HORAS, "Esqueceu")
        }
        val declarada = rota().declararInicio(caminhoneiro, OITO_HORAS, OITO_HORAS)
        assertFailsWith<RegraDeNegocioException> { declarada.confirmarInicio(deFora, depois(5)) }
    }

    @Test
    fun `recusa volta para a situacao anterior e fica registrada`() {
        val inicioRecusado =
            rota()
                .declararInicio(caminhoneiro, OITO_HORAS, OITO_HORAS)
                .recusarInicio(escritorio, "O caminhão ainda está no pátio", depois(5))
        assertEquals(SituacaoRota.PLANEJADA, inicioRecusado.situacao)
        assertEquals(1, inicioRecusado.recusas.size)

        val voltaRecusada =
            rotaEmAndamento()
                .comTudoEntregue()
                .declararVolta(caminhoneiro, depois(120), depois(120))
                .recusarVolta(escritorio, "O caminhão não chegou", depois(125))
        assertEquals(SituacaoRota.EM_ANDAMENTO, voltaRecusada.situacao)
    }

    @Test
    fun `so volta depois do resultado de todas as entregas`() {
        assertFailsWith<RegraDeNegocioException> {
            rotaEmAndamento().declararVolta(caminhoneiro, depois(120), depois(120))
        }
    }

    @Test
    fun `volta nao pode ser no futuro nem antes da ultima entrega`() {
        val rota = rotaEmAndamento().comTudoEntregue()
        assertFailsWith<RegraDeNegocioException> { rota.declararVolta(caminhoneiro, depois(130), depois(120)) }
        assertFailsWith<RegraDeNegocioException> { rota.declararVolta(caminhoneiro, depois(30), depois(120)) }
    }

    @Test
    fun `atraso compara a previsao com a volta ou com agora`() {
        val rota = rotaEmAndamento(previsaoDeVolta = depois(100)).comTudoEntregue()
        assertFalse(rota.estaAtrasada(depois(100)))
        assertTrue(rota.estaAtrasada(depois(101)))

        val voltouNoPrazo = rota.declararVolta(caminhoneiro, depois(90), depois(110))
        assertFalse(voltouNoPrazo.estaAtrasada(depois(500)))
    }

    @Test
    fun `nao monta com veiculo fora de uso nem com motorista inativo nem pelo caminhoneiro`() {
        val entregas = listOf(entrega())
        val id = UUID.randomUUID()
        assertFailsWith<RegraDeNegocioException> {
            Rota.montar(id, FILIAL, motorista(), veiculo().retirarDeUso("Freio"), entregas, escritorio)
        }
        assertFailsWith<RegraDeNegocioException> {
            Rota.montar(id, FILIAL, motorista().desativar(), veiculo(), entregas, escritorio)
        }
        assertFailsWith<RegraDeNegocioException> {
            Rota.montar(id, FILIAL, motorista(), veiculo(), entregas, caminhoneiro)
        }
    }

    private fun Rota.comTudoEntregue() =
        paradas.fold(this) { rota, parada ->
            rota.registrarParada(parada.entregaId, ResultadoParada(depois(60), entregue = true), depois(60))
        }
}
