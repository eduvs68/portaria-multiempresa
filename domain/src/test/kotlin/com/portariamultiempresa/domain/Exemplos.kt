package com.portariamultiempresa.domain

import com.portariamultiempresa.domain.comum.Documento
import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.entrega.Carga
import com.portariamultiempresa.domain.entrega.Endereco
import com.portariamultiempresa.domain.entrega.Entrega
import com.portariamultiempresa.domain.frota.CategoriaVeiculo
import com.portariamultiempresa.domain.frota.Veiculo
import com.portariamultiempresa.domain.pessoa.Motorista
import com.portariamultiempresa.domain.rota.Rota
import com.portariamultiempresa.domain.usuario.Papel
import com.portariamultiempresa.domain.usuario.Usuario
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/** Objetos prontos para os testes. */
val EMPRESA: UUID = UUID.randomUUID()
val FILIAL: UUID = UUID.randomUUID()
val OITO_HORAS: Instant = Instant.parse("2026-12-24T08:00:00Z")

fun depois(minutos: Long): Instant = OITO_HORAS.plusSeconds(minutos * 60)

fun usuario(
    papel: Papel,
    empresaId: UUID? = EMPRESA,
) = Usuario(UUID.randomUUID(), papel.name, "${papel.name}@exemplo.com", papel, empresaId)

val caminhoneiro = usuario(Papel.CAMINHONEIRO)
val escritorio = usuario(Papel.ESCRITORIO)
val outroEscritorio = usuario(Papel.ESCRITORIO)
val empresario = usuario(Papel.EMPRESARIO)

fun motorista() = Motorista(UUID.randomUUID(), EMPRESA, FILIAL, "Motorista", Documento.de("123.456.789-00"), caminhoneiro.id)

fun veiculo() = Veiculo(UUID.randomUUID(), EMPRESA, Placa.de("ABC-1D23"), CategoriaVeiculo.CAMINHAO, "Modelo")

fun entrega() =
    Entrega(
        id = UUID.randomUUID(),
        empresaId = EMPRESA,
        filialId = FILIAL,
        destinatarioId = UUID.randomUUID(),
        endereco = Endereco("Rua A", "10", "Centro", "São Paulo", "SP", "01000000"),
        carga = Carga("Caixas"),
        valor = BigDecimal("100.00"),
        notaFiscal = "123",
    )

fun rota(
    entregas: List<Entrega> = listOf(entrega()),
    previsaoDeVolta: Instant? = null,
) = Rota.montar(UUID.randomUUID(), FILIAL, motorista(), veiculo(), entregas, escritorio, previsaoDeVolta)

fun rotaEmAndamento(
    entregas: List<Entrega> = listOf(entrega()),
    previsaoDeVolta: Instant? = null,
) = rota(entregas, previsaoDeVolta)
    .declararInicio(caminhoneiro, OITO_HORAS, OITO_HORAS)
    .confirmarInicio(escritorio, depois(5))
