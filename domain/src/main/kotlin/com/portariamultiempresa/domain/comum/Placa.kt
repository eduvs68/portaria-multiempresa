package com.portariamultiempresa.domain.comum

/** Placa no formato antigo (ABC1234) ou Mercosul (ABC1D23), sempre sem hífen e em maiúsculas. */
@JvmInline
value class Placa private constructor(
    val valor: String,
) {
    override fun toString() = valor

    companion object {
        private val FORMATO = Regex("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")

        fun de(texto: String): Placa {
            val valor = texto.trim().replace("-", "").uppercase()
            exigir(FORMATO.matches(valor)) { "Placa inválida: $texto" }
            return Placa(valor)
        }
    }
}
