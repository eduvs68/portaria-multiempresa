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
@Table(name = "TB_DESTINATARIO")
class DestinatarioEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_DESTINATARIO")
    var id: Long? = null,
    @Column(name = "CD_DESTINATARIO")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @Column(name = "NM_DESTINATARIO")
    var nome: String,
    @Column(name = "NM_RUA")
    var rua: String,
    @Column(name = "NR_ENDERECO")
    var numero: String,
    @Column(name = "NM_BAIRRO")
    var bairro: String,
    @Column(name = "NM_CIDADE")
    var cidade: String,
    @Column(name = "CD_UF")
    var uf: String,
    @Column(name = "CD_CEP")
    var cep: String,
    @Column(name = "TX_COMPLEMENTO")
    var complemento: String? = null,
    @Column(name = "NR_TELEFONE")
    var telefone: String? = null,
)
