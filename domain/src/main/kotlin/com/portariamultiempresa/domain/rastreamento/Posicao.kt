package com.portariamultiempresa.domain.rastreamento

import com.portariamultiempresa.domain.comum.exigir
import java.time.Instant

data class Posicao(
    val latitude: Double,
    val longitude: Double,
    val em: Instant,
) {
    init {
        exigir(latitude in -90.0..90.0 && longitude in -180.0..180.0) { "Posição inválida" }
    }
}
