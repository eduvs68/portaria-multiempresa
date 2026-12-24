package com.portariamultiempresa.domain.empresa

import com.portariamultiempresa.domain.comum.exigir

/** CNPJ sem pontuação. Desde julho de 2026, as 12 primeiras posições também podem ter letras. */
@JvmInline
value class Cnpj private constructor(
    val valor: String,
) {
    override fun toString() = valor

    companion object {
        private val FORMATO = Regex("[A-Z0-9]{12}[0-9]{2}")

        fun de(texto: String): Cnpj {
            val valor = texto.filterNot { it in " ./-" }.uppercase()
            exigir(FORMATO.matches(valor)) { "CNPJ inválido: $texto" }
            return Cnpj(valor)
        }
    }
}
