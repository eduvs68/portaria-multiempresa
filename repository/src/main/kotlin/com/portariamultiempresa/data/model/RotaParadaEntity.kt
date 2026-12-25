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
import java.time.Instant

@Entity
@Table(name = "TB_ROTA_PARADA")
class RotaParadaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ROTA_PARADA")
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ROTA")
    var rota: RotaEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ENTREGA")
    var entrega: EntregaEntity,
    @Column(name = "NR_ORDEM")
    var ordem: Int,
    @Column(name = "ST_RESULTADO")
    var resultado: String? = null,
    @Column(name = "DT_CHEGADA")
    var chegouEm: Instant? = null,
    @Column(name = "TX_MOTIVO_FALHA")
    var motivoDaFalha: String? = null,
)
