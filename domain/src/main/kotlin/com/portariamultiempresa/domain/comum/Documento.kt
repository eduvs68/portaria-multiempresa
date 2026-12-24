package com.portariamultiempresa.domain.comum

/** Documento de uma pessoa: só números, no máximo 11. Aceita a entrada com pontos e traço. */
@JvmInline
value class Documento private constructor(
    val numero: String,
) {
    override fun toString() = numero

    companion object {
        private val FORMATO = Regex("[0-9]{1,11}")

        fun de(texto: String): Documento {
            val numero = texto.filterNot { it in " .-" }
            exigir(FORMATO.matches(numero)) { "Documento deve ter só números, no máximo 11" }
            return Documento(numero)
        }
    }
}
