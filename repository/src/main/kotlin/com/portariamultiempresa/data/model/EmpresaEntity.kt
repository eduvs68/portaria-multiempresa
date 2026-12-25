package com.portariamultiempresa.data.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "TB_EMPRESA")
class EmpresaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_EMPRESA")
    var id: Long? = null,
    @Column(name = "CD_EMPRESA")
    var codigo: UUID,
    @Column(name = "NM_EMPRESA")
    var nome: String,
    @Column(name = "CD_CNPJ")
    var cnpj: String,
    @Column(name = "ST_EMPRESA")
    var situacao: String,
)
