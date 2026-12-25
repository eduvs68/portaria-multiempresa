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
import java.util.UUID

@Entity
@Table(name = "TB_VEICULO")
class VeiculoEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_VEICULO")
    var id: Long? = null,
    @Column(name = "CD_VEICULO")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @Column(name = "CD_PLACA")
    var placa: String,
    @Column(name = "TP_VEICULO")
    var tipo: String,
    @Column(name = "NM_MODELO")
    var modelo: String,
    @Column(name = "ST_VEICULO")
    var situacao: String,
    @Column(name = "TX_MOTIVO_FORA_DE_USO")
    var motivoForaDeUso: String? = null,
)
