package br.edu.ifpi.backlog.controller

import br.edu.ifpi.backlog.dto.LoginRequest
import br.edu.ifpi.backlog.dto.TokenResponse
import br.edu.ifpi.backlog.security.TokenService
import br.edu.ifpi.backlog.security.UsuarioDetail
import jakarta.validation.Valid
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/login")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val tokenService: TokenService
) {
    @PostMapping
    fun login(@RequestBody @Valid request: LoginRequest): TokenResponse {
        val credenciais = UsernamePasswordAuthenticationToken(
            request.email!!.trim().lowercase(),
            request.senha
        )
        val authentication = authenticationManager.authenticate(credenciais)
        val usuario = (authentication.principal as UsuarioDetail).usuario
        val perfis = usuario.roles.map { it.nome }

        return TokenResponse(
            token = tokenService.gerarToken(usuario.email, perfis),
            expiraEmSegundos = tokenService.expirationMillis / 1000,
            usuario = usuario.nome,
            perfis = perfis
        )
    }
}
