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
@Table(name = "TB_OCORRENCIA")
class OcorrenciaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_OCORRENCIA")
    var id: Long? = null,
    @Column(name = "CD_OCORRENCIA")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ROTA")
    var rota: RotaEntity,
    @Column(name = "TP_ALVO")
    var alvo: String,
    @Column(name = "TX_OCORRENCIA")
    var descricao: String,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO_REGISTROU")
    var registradaPor: UsuarioEntity,
    @Column(name = "DT_OCORRENCIA")
    var aconteceuEm: Instant,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_ENTREGA")
    var entrega: EntregaEntity? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_VEICULO")
    var veiculo: VeiculoEntity? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_USUARIO_RESOLVEU")
    var resolvidaPor: UsuarioEntity? = null,
    @Column(name = "DT_RESOLUCAO")
    var resolvidaEm: Instant? = null,
    @Column(name = "TX_RESOLUCAO")
    var resolucao: String? = null,
)
