package br.edu.ifpi.backlog.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank

data class LoginRequest(
    @field:NotBlank(message = "O e-mail é obrigatório")
    @field:Email(message = "O e-mail deve ser válido")
    val email: String?,

    @field:NotBlank(message = "A senha é obrigatória")
    val senha: String?
)

data class TokenResponse(
    val token: String,
    val tipo: String = "Bearer",
    val expiraEmSegundos: Long,
    val usuario: String,
    val perfis: List<String>
)
