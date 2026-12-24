package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.assinatura.Assinatura
import com.portariamultiempresa.domain.assinatura.Pagamento
import com.portariamultiempresa.domain.comum.Documento
import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.comum.RegraDeNegocioException
import com.portariamultiempresa.domain.empresa.Cnpj
import com.portariamultiempresa.domain.empresa.Empresa
import com.portariamultiempresa.domain.empresa.Filial
import com.portariamultiempresa.domain.usuario.Papel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EmpresaEUsuarioTest {
    private val empresa = Empresa(EMPRESA, "Empresa", Cnpj.de("12.ABC.345/01DE-35"))

    @Test
    fun `empresa suspensa nao da acesso`() {
        assertTrue(empresa.ativar().permiteAcesso)
        assertFalse(empresa.ativar().suspender().permiteAcesso)
    }

    @Test
    fun `codigo da filial nao se repete na empresa`() {
        val comFilial = empresa.adicionarFilial(Filial(FILIAL, "SAO", "São Paulo"))
        assertFailsWith<RegraDeNegocioException> {
            comFilial.adicionarFilial(Filial(UUID.randomUUID(), "SAO", "Outra"))
        }
    }

    @Test
    fun `so o admin alcanca outras empresas`() {
        val outra = UUID.randomUUID()
        assertTrue(usuario(Papel.ADMIN, null).alcancaEmpresa(outra))
        assertFalse(empresario.alcancaEmpresa(outra))
        assertFailsWith<RegraDeNegocioException> { usuario(Papel.ESCRITORIO, null) }
    }

    @Test
    fun `oficina cuida da manutencao e nao monta rota`() {
        val oficina = usuario(Papel.OFICINA)
        assertTrue(oficina.podeCuidarDaManutencao)
        assertFalse(oficina.podeMontarRota)
        assertFalse(escritorio.podeCuidarDaManutencao)
    }

    @Test
    fun `assinatura atrasa depois do vencimento sem pagamento`() {
        val vencimento = LocalDate.of(2026, 10, 31)
        val assinatura = Assinatura(UUID.randomUUID(), EMPRESA, BigDecimal("100"), vencimento)
        assertTrue(assinatura.emDia(vencimento))

        val hoje = LocalDate.of(2026, 12, 1)
        assertEquals(listOf(YearMonth.of(2026, 10), YearMonth.of(2026, 11)), assinatura.mesesEmAtraso(hoje))

        val pagou = assinatura.registrarPagamento(Pagamento(YearMonth.of(2026, 10), BigDecimal("100"), hoje))
        assertEquals(listOf(YearMonth.of(2026, 11)), pagou.mesesEmAtraso(hoje))
    }

    @Test
    fun `placa e documento recusam formato errado`() {
        assertEquals("ABC1234", Placa.de("abc-1234").valor)
        assertFailsWith<RegraDeNegocioException> { Placa.de("AB12345") }
        assertEquals("12345678900", Documento.de("123.456.789-00").numero)
        assertFailsWith<RegraDeNegocioException> { Documento.de("123456789012") }
    }
}
