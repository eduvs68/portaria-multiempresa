package com.portariamultiempresa.data.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "TB_PAGAMENTO")
class PagamentoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PAGAMENTO")
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ASSINATURA")
    var assinatura: AssinaturaEntity,
    @Column(name = "DT_MES_REFERENCIA")
    var mesDeReferencia: LocalDate,
    @Column(name = "VL_PAGAMENTO")
    var valor: BigDecimal,
    @Column(name = "DT_PAGAMENTO")
    var pagoEm: LocalDate,
)
