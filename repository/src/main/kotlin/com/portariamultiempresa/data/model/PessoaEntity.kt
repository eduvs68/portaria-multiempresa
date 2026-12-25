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
@Table(name = "TB_PESSOA")
class PessoaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PESSOA")
    var id: Long? = null,
    @Column(name = "CD_PESSOA")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_FILIAL")
    var filial: FilialEntity,
    @Column(name = "TP_PESSOA")
    var tipo: String,
    @Column(name = "NM_PESSOA")
    var nome: String,
    @Column(name = "CD_DOCUMENTO")
    var documento: String? = null,
)
