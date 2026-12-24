package com.portariamultiempresa.domain.frota

import com.portariamultiempresa.domain.comum.Placa
import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

/** Cartão de estacionamento do veículo particular de um funcionário ou agregado. */
data class Vaga(
    val id: UUID,
    val empresaId: UUID,
    val cartao: String,
    val pessoaId: UUID,
    val placa: Placa,
    val modelo: String,
) {
    init {
        exigir(cartao.isNotBlank()) { "A vaga precisa do número do cartão" }
    }

    fun trocarVeiculo(
        placa: Placa,
        modelo: String,
    ) = copy(placa = placa, modelo = modelo)
}
