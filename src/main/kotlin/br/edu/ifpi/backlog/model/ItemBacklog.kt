package br.edu.ifpi.backlog.model

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
class ItemBacklog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    var usuario: Usuario,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jogo_id")
    var jogo: Jogo,

    @Enumerated(EnumType.STRING)
    var status: StatusJogo,

    @Enumerated(EnumType.STRING)
    var plataforma: Plataforma,

    var nota: Int? = null,

    var horasJogadas: Int = 0,

    var dataInicio: LocalDate? = null,

    var dataConclusao: LocalDate? = null,

    var comentario: String? = null,

    var dataCadastro: LocalDateTime = LocalDateTime.now(),

    var dataAtualizacao: LocalDateTime = LocalDateTime.now()
)
