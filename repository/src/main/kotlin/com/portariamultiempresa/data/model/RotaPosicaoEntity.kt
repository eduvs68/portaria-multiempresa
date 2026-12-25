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
@Table(name = "TB_ROTA_POSICAO")
class RotaPosicaoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ROTA_POSICAO")
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ROTA")
    var rota: RotaEntity,
    @Column(name = "NR_LATITUDE")
    var latitude: Double,
    @Column(name = "NR_LONGITUDE")
    var longitude: Double,
    @Column(name = "DT_POSICAO")
    var em: Instant,
)
