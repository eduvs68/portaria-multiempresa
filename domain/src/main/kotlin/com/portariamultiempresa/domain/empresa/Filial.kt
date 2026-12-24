package com.portariamultiempresa.domain.empresa

import com.portariamultiempresa.domain.comum.exigir
import java.util.UUID

/** Unidade da empresa. O código, como SAO, só é único dentro da própria empresa. */
data class Filial(
    val id: UUID,
    val codigo: String,
    val nome: String,
) {
    init {
        exigir(Regex("[A-Z]{3}").matches(codigo)) { "O código da filial deve ter 3 letras maiúsculas" }
        exigir(nome.isNotBlank()) { "A filial precisa de um nome" }
    }
}
