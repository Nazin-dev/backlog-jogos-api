package br.edu.ifpi.backlog.repository

import br.edu.ifpi.backlog.model.Desenvolvedora
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface DesenvolvedoraRepository : JpaRepository<Desenvolvedora, Long> {
    fun findByNomeContainingIgnoreCase(nome: String, pageable: Pageable): Page<Desenvolvedora>

    fun existsByNomeIgnoreCase(nome: String): Boolean

    fun existsByNomeIgnoreCaseAndIdNot(nome: String, id: Long): Boolean
}
