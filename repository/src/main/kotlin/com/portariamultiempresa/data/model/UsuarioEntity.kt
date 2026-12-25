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
@Table(name = "TB_USUARIO")
class UsuarioEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_USUARIO")
    var id: Long? = null,
    @Column(name = "CD_USUARIO")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity? = null,
    @Column(name = "NM_USUARIO")
    var nome: String,
    @Column(name = "TX_EMAIL")
    var email: String,
    @Column(name = "TP_PAPEL")
    var papel: String,
    @Column(name = "FL_ATIVO")
    var ativo: Boolean,
)
