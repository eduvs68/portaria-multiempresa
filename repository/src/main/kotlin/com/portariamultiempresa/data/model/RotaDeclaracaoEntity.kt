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
@Table(name = "TB_ROTA_DECLARACAO")
class RotaDeclaracaoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ROTA_DECLARACAO")
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ROTA")
    var rota: RotaEntity,
    @Column(name = "TP_MOMENTO")
    var momento: String,
    @Column(name = "ST_DECLARACAO")
    var situacao: String,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO_DECLAROU")
    var declaradaPor: UsuarioEntity,
    @Column(name = "DT_ACONTECIMENTO")
    var aconteceuEm: Instant,
    @Column(name = "DT_REGISTRO")
    var registradaEm: Instant,
    @Column(name = "TX_MOTIVO")
    var motivo: String? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO_RESPONDEU")
    var respondidaPor: UsuarioEntity? = null,
    @Column(name = "DT_RESPOSTA")
    var respondidaEm: Instant? = null,
    @Column(name = "TX_MOTIVO_RECUSA")
    var motivoDaRecusa: String? = null,
)
