package com.portariamultiempresa.domain.assinatura

import com.portariamultiempresa.domain.comum.exigir
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

/** Mensalidade que a empresa paga à plataforma. Não trata do dinheiro das entregas. */
data class Assinatura(
    val id: UUID,
    val empresaId: UUID,
    val mensalidade: BigDecimal,
    val primeiroVencimento: LocalDate,
    val pagamentos: List<Pagamento> = emptyList(),
) {
    init {
        exigir(mensalidade.signum() > 0) { "A mensalidade deve ser maior que zero" }
        exigir(pagamentos.distinctBy { it.mes }.size == pagamentos.size) { "Há dois pagamentos para o mesmo mês" }
        exigir(pagamentos.none { it.mes < YearMonth.from(primeiroVencimento) }) {
            "O pagamento é de um mês anterior ao início da assinatura"
        }
    }

    fun registrarPagamento(pagamento: Pagamento) = copy(pagamentos = pagamentos + pagamento)

    /** Meses já vencidos e sem pagamento. No próprio dia do vencimento ainda não há atraso. */
    fun mesesEmAtraso(hoje: LocalDate): List<YearMonth> {
        val pagos = pagamentos.map { it.mes }.toSet()
        return generateSequence(0L) { it + 1 }
            .map { primeiroVencimento.plusMonths(it) }
            .takeWhile { it.isBefore(hoje) }
            .map { YearMonth.from(it) }
            .filterNot { it in pagos }
            .toList()
    }

    fun emDia(hoje: LocalDate) = mesesEmAtraso(hoje).isEmpty()
}

data class Pagamento(
    val mes: YearMonth,
    val valor: BigDecimal,
    val pagoEm: LocalDate,
) {
    init {
        exigir(valor.signum() > 0) { "O valor pago deve ser maior que zero" }
    }
}
