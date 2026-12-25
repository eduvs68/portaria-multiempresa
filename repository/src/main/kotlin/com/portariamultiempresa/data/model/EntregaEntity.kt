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
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "TB_ENTREGA")
class EntregaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ENTREGA")
    var id: Long? = null,
    @Column(name = "CD_ENTREGA")
    var codigo: UUID,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_EMPRESA")
    var empresa: EmpresaEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_FILIAL")
    var filial: FilialEntity,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_DESTINATARIO")
    var destinatario: DestinatarioEntity,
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
    @Column(name = "TP_ENTREGA")
    var tipo: String,
    @Column(name = "ST_ETAPA")
    var etapa: String,
    @Column(name = "VL_ENTREGA")
    var valor: BigDecimal,
    @Column(name = "TX_CARGA")
    var carga: String,
    @Column(name = "NR_VOLUMES")
    var volumes: Int,
    @Column(name = "TX_COMPLEMENTO")
    var complemento: String? = null,
    @Column(name = "NR_PESO_KG")
    var pesoKg: BigDecimal? = null,
    @Column(name = "NR_NOTA_FISCAL")
    var notaFiscal: String? = null,
    @Column(name = "NM_AUTORIZADA_POR")
    var autorizadaPor: String? = null,
    @Column(name = "DT_CHEGADA")
    var chegadaNoClienteEm: Instant? = null,
    @Column(name = "TX_MOTIVO_FALHA")
    var motivoDaFalha: String? = null,
    @Column(name = "DT_CONCLUSAO")
    var concluidaEm: Instant? = null,
)
