package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.comum.Documento
import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.liberacao.Autorizacao
import com.portariamultiempresa.domain.liberacao.ConsultaDeRisco
import com.portariamultiempresa.domain.liberacao.ProcessoDoAgregado
import com.portariamultiempresa.domain.liberacao.SituacaoConsulta
import com.portariamultiempresa.domain.pessoa.Terceiro
import com.portariamultiempresa.domain.portaria.Movimento
import com.portariamultiempresa.domain.portaria.Portao
import com.portariamultiempresa.domain.portaria.quemEstaDentro
import java.time.LocalDate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiberacaoEPortariaTest {
    private val hoje = LocalDate.of(2026, 12, 24)
    private val portao = Portao(FILIAL, UUID.randomUUID())
    private val terceiro = Terceiro(UUID.randomUUID(), EMPRESA, FILIAL, "Terceiro", Documento.de("123"))

    @Test
    fun `consulta vale 93 dias contando o ultimo`() {
        assertEquals(SituacaoConsulta.ATIVO, consulta(hoje.minusDays(93)).situacao(hoje))
        assertEquals(SituacaoConsulta.A_CONSULTAR, consulta(hoje.minusDays(94)).situacao(hoje))
        assertFailsWith<RegraDeNegocioException> { consulta(hoje.plusDays(1)) }
    }

    @Test
    fun `reprovacao vale sempre`() {
        val reprovada = consulta(hoje.minusDays(400), aprovada = false)
        assertEquals(SituacaoConsulta.NAO_LIBERADO, reprovada.situacao(hoje))
    }

    @Test
    fun `agregado nao avanca com pendencia e fica inativo depois de 30 dias`() {
        val processo = ProcessoDoAgregado(UUID.randomUUID(), UUID.randomUUID())
        assertFailsWith<RegraDeNegocioException> { processo.adicionarPendencia("Falta CNH").avancar(hoje) }

        val liberado = processo.avancar(hoje).avancar(hoje).avancar(hoje)
        assertTrue(liberado.liberado)
        assertFalse(liberado.inativo(hoje.plusDays(30)))
        assertTrue(liberado.inativo(hoje.plusDays(31)))
        assertFalse(liberado.registrarEntrada(hoje.plusDays(20)).inativo(hoje.plusDays(50)))
    }

    @Test
    fun `barra terceiro sem consulta e nunca barra a saida`() {
        val barrado = entrada(Autorizacao.avaliar(terceiro, hoje))
        assertEquals("Terceiro nunca consultado", barrado.bloqueio)
        assertTrue(listOf(barrado).quemEstaDentro().isEmpty())

        val entrou = entrada(Autorizacao.avaliar(terceiro, hoje, consulta(hoje)))
        assertEquals(listOf(entrou), listOf(barrado, entrou).quemEstaDentro())

        val saiu = Movimento.saidaDe(UUID.randomUUID(), terceiro, portao, depois(60))
        assertTrue(saiu.passou)
        assertTrue(listOf(entrou, saiu).quemEstaDentro().isEmpty())
    }

    @Test
    fun `veiculo fora de uso nao sai`() {
        val quebrado = veiculo().retirarDeUso("Freio")
        assertFalse(Movimento.saidaDe(UUID.randomUUID(), quebrado, portao, OITO_HORAS).passou)
        assertTrue(Movimento.entradaDe(UUID.randomUUID(), quebrado, portao, OITO_HORAS).passou)
    }

    private fun entrada(autorizacao: Autorizacao) = Movimento.entradaDe(UUID.randomUUID(), terceiro, autorizacao, portao, OITO_HORAS)

    private fun consulta(
        em: LocalDate,
        aprovada: Boolean = true,
    ) = ConsultaDeRisco.registrar(UUID.randomUUID(), terceiro.id, em, aprovada, hoje)
}
