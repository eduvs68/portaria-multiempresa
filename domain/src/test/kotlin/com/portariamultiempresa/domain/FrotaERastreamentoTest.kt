package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.avaliacao.Avaliacao
import com.portariamultiempresa.domain.avaliacao.DesempenhoDoMotorista
import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.frota.Reparo
import com.portariamultiempresa.domain.frota.SituacaoReparo
import com.portariamultiempresa.domain.ocorrencia.AlvoDoDano
import com.portariamultiempresa.domain.ocorrencia.Ocorrencia
import com.portariamultiempresa.domain.rastreamento.Posicao
import com.portariamultiempresa.domain.rastreamento.Rastreamento
import com.portariamultiempresa.domain.rota.ResultadoParada
import com.portariamultiempresa.domain.usuario.Papel
import java.time.Duration
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FrotaERastreamentoTest {
    @Test
    fun `veiculo na rua nao sai de novo nem sai de uso`() {
        val naRua = veiculo().sair()
        assertFailsWith<RegraDeNegocioException> { naRua.sair() }
        assertFailsWith<RegraDeNegocioException> { naRua.retirarDeUso("Freio") }
        assertTrue(naRua.voltar().disponivel)
        assertFailsWith<RegraDeNegocioException> { veiculo().retirarDeUso("Freio").sair() }
    }

    @Test
    fun `so a oficina ou o empresario tocam o reparo`() {
        val reparo = Reparo(UUID.randomUUID(), EMPRESA, UUID.randomUUID(), "Freio", caminhoneiro.id, OITO_HORAS)
        val oficina = usuario(Papel.OFICINA)
        assertFailsWith<RegraDeNegocioException> { reparo.iniciar(caminhoneiro, depois(10)) }
        assertFailsWith<RegraDeNegocioException> { reparo.concluir(oficina, "Trocado", depois(10)) }

        val concluido = reparo.iniciar(oficina, depois(10)).concluir(oficina, "Trocado", depois(60))
        assertEquals(SituacaoReparo.CONCLUIDO, concluido.situacao)
    }

    @Test
    fun `guarda o percurso em ordem e so durante a rota`() {
        val rota = rotaEmAndamento()
        val rastreamento =
            Rastreamento(rota.id)
                .registrar(Posicao(-23.5, -46.6, depois(20)), rota)
                .registrar(Posicao(-23.4, -46.5, depois(10)), rota)
        assertEquals(depois(20), rastreamento.ultimaPosicao?.em)
        assertFalse(rastreamento.semSinal(depois(25), Duration.ofMinutes(5)))
        assertTrue(rastreamento.semSinal(depois(26), Duration.ofMinutes(5)))

        val parada = rota()
        assertFailsWith<RegraDeNegocioException> {
            Rastreamento(parada.id).registrar(Posicao(-23.5, -46.6, depois(20)), parada)
        }
    }

    @Test
    fun `avalia so depois do cliente e com nota de 1 a 5`() {
        val pronta = entrega().marcarPronta()
        val entregue = pronta.sairEmRota().registrarEntregue(depois(60))
        val id = UUID.randomUUID()
        assertFailsWith<RegraDeNegocioException> { Avaliacao.avaliar(id, pronta, id, 5, escritorio, depois(70)) }
        assertFailsWith<RegraDeNegocioException> { Avaliacao.avaliar(id, entregue, id, 6, escritorio, depois(70)) }
        assertFailsWith<RegraDeNegocioException> { Avaliacao.avaliar(id, entregue, id, 5, caminhoneiro, depois(70)) }
        assertEquals(5, Avaliacao.avaliar(id, entregue, id, 5, escritorio, depois(70)).nota)
    }

    @Test
    fun `desempenho soma rotas entregas ocorrencias e notas do motorista`() {
        val entregas = listOf(entrega(), entrega())
        val rota =
            rotaEmAndamento(entregas, previsaoDeVolta = depois(90))
                .registrarParada(entregas[0].id, ResultadoParada(depois(30), true), depois(30))
                .registrarParada(entregas[1].id, ResultadoParada(depois(60), false, "Cliente ausente"), depois(60))
        val notas =
            listOf(5, 4).map {
                Avaliacao(UUID.randomUUID(), EMPRESA, entregas[0].id, rota.motoristaId, it, escritorio.id, depois(70))
            }
        val dano =
            Ocorrencia(
                id = UUID.randomUUID(),
                empresaId = EMPRESA,
                rotaId = rota.id,
                alvo = AlvoDoDano.CARGA,
                descricao = "Caixa amassada",
                registradaPor = caminhoneiro.id,
                aconteceuEm = depois(30),
                entregaId = entregas[0].id,
            )

        val resumo =
            DesempenhoDoMotorista.calcular(rota.motoristaId, listOf(rota, rota()), notas, listOf(dano), depois(100))

        assertEquals(DesempenhoDoMotorista(rota.motoristaId, 1, 1, 1, 1, 1, 4.5), resumo)
    }
}
