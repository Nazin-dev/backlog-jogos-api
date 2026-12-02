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
import java.time.LocalDateTime

@Entity
class Jogo(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var titulo: String,

    var anoLancamento: Int,

    @Enumerated(EnumType.STRING)
    var genero: GeneroJogo,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "desenvolvedora_id")
    var desenvolvedora: Desenvolvedora,

    var dataCadastro: LocalDateTime = LocalDateTime.now()
)
