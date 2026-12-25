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
@Table(name = "TB_ENTREGA_HISTORICO")
class EntregaHistoricoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ENTREGA_HISTORICO")
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ENTREGA")
    var entrega: EntregaEntity,
    @Column(name = "ST_ETAPA")
    var etapa: String,
    @Column(name = "DT_MUDANCA")
    var mudouEm: Instant,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ROTA")
    var rota: RotaEntity? = null,
    @Column(name = "TX_MOTIVO")
    var motivo: String? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO")
    var usuario: UsuarioEntity? = null,
)
