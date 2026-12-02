package br.edu.ifpi.backlog.model

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany

@Entity
class Desenvolvedora(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    var nome: String,

    var pais: String,

    @OneToMany(mappedBy = "desenvolvedora")
    var jogos: MutableList<Jogo> = mutableListOf()
)
