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
import java.util.UUID

@Entity
@Table(name = "TB_ASSINATURA")
class AssinaturaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ASSINATURA")
    var id: Long? = null,
    @Column(name = "CD_ASSINATURA")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @Column(name = "VL_MENSALIDADE")
    var mensalidade: BigDecimal,
    @Column(name = "DT_PRIMEIRO_VENCIMENTO")
    var primeiroVencimento: LocalDate,
)
