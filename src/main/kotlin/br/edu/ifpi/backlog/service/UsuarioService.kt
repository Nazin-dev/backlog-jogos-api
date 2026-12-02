package br.edu.ifpi.backlog.service

import br.edu.ifpi.backlog.dto.UsuarioRequest
import br.edu.ifpi.backlog.dto.UsuarioResponse
import br.edu.ifpi.backlog.dto.toEntity
import br.edu.ifpi.backlog.dto.toResponse
import br.edu.ifpi.backlog.exception.ConflictException
import br.edu.ifpi.backlog.repository.RoleRepository
import br.edu.ifpi.backlog.repository.UsuarioRepository
import br.edu.ifpi.backlog.security.UsuarioDetail
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val roleRepository: RoleRepository,
    private val passwordEncoder: PasswordEncoder
) : UserDetailsService {
    override fun loadUserByUsername(username: String): UserDetails {
        val usuario = usuarioRepository.findByEmail(username.trim().lowercase())
            ?: throw UsernameNotFoundException("Usuário não encontrado com o e-mail: $username")
        return UsuarioDetail(usuario)
    }

    @Transactional
    fun cadastrar(request: UsuarioRequest): UsuarioResponse {
        val email = request.email!!.trim().lowercase()
        if (usuarioRepository.existsByEmail(email)) {
            throw ConflictException("Já existe um usuário cadastrado com o e-mail $email.")
        }
        val usuario = request.toEntity(passwordEncoder.encode(request.senha))
        val perfilJogador = roleRepository.findByNome("JOGADOR")
            ?: throw IllegalStateException("Perfil JOGADOR não cadastrado no banco.")
        usuario.roles.add(perfilJogador)
        return usuarioRepository.save(usuario).toResponse()
    }
}
