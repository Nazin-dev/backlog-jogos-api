package br.edu.ifpi.backlog.repository

import br.edu.ifpi.backlog.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository

interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByEmail(email: String): Usuario?

    fun existsByEmail(email: String): Boolean
}
