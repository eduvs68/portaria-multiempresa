package com.portariamultiempresa.domain.comum

/** Uma regra do negócio foi violada. A mensagem pode ser mostrada a quem usa o sistema. */
class RegraDeNegocioException(
    mensagem: String,
) : RuntimeException(mensagem)

inline fun exigir(
    condicao: Boolean,
    mensagem: () -> String,
) {
    if (!condicao) throw RegraDeNegocioException(mensagem())
}
