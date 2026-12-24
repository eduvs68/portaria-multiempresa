package com.portariamultiempresa.domain.entrega

import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

/** Cliente que recebe a carga. Não confundir com a empresa, que é cliente da plataforma. */
data class Destinatario(
    val id: UUID,
    val empresaId: UUID,
    val nome: String,
    val endereco: Endereco,
    val telefone: String? = null,
) {
    init {
        exigir(nome.isNotBlank()) { "O cliente precisa de um nome" }
    }

    fun mudarEndereco(novo: Endereco) = copy(endereco = novo)
}

data class Endereco(
    val logradouro: String,
    val numero: String,
    val bairro: String,
    val cidade: String,
    val uf: String,
    val cep: String,
    val complemento: String? = null,
) {
    init {
        exigir(logradouro.isNotBlank() && cidade.isNotBlank()) { "O endereço precisa de rua e cidade" }
        exigir(Regex("[A-Z]{2}").matches(uf)) { "A UF deve ter 2 letras maiúsculas" }
        exigir(Regex("[0-9]{8}").matches(cep)) { "O CEP deve ter 8 números" }
    }
}
