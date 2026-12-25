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
@Table(name = "TB_REPARO")
class ReparoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_REPARO")
    var id: Long? = null,
    @Column(name = "CD_REPARO")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_VEICULO")
    var veiculo: VeiculoEntity,
    @Column(name = "TX_MOTIVO")
    var motivo: String,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO_PEDIU")
    var pedidoPor: UsuarioEntity,
    @Column(name = "DT_PEDIDO")
    var pedidoEm: Instant,
    @Column(name = "DT_INICIO")
    var iniciadoEm: Instant? = null,
    @Column(name = "DT_CONCLUSAO")
    var concluidoEm: Instant? = null,
    @Column(name = "TX_PARECER")
    var parecer: String? = null,
)
