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
import java.util.UUID

@Entity
@Table(name = "TB_EVENTO")
class EventoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_EVENTO")
    var id: Long? = null,
    @Column(name = "CD_EVENTO")
    var codigo: UUID,
    @Column(name = "TP_ACAO")
    var acao: String,
    @Column(name = "TP_ITEM")
    var item: String,
    @Column(name = "CD_ITEM")
    var codigoDoItem: UUID,
    @Column(name = "DT_EVENTO")
    var em: Instant,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO")
    var usuario: UsuarioEntity? = null,
    @Column(name = "CD_DOCUMENTO")
    var documento: String? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_FILIAL")
    var filial: FilialEntity? = null,
    @Column(name = "TX_DETALHES")
    var detalhes: String? = null,
)
