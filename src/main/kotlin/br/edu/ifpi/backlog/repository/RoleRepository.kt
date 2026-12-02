package br.edu.ifpi.backlog.repository

import br.edu.ifpi.backlog.model.Role
import org.springframework.data.jpa.repository.JpaRepository

interface RoleRepository : JpaRepository<Role, Long> {
    fun findByNome(nome: String): Role?
}
