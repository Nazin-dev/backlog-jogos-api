package br.edu.ifpi.backlog.dto

import br.edu.ifpi.backlog.model.Usuario
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class UsuarioRequest(
    @field:NotBlank(message = "O nome é obrigatório")
    @field:Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    val nome: String?,

    @field:NotBlank(message = "O e-mail é obrigatório")
    @field:Email(message = "O e-mail deve ser válido")
    @field:Size(max = 100, message = "O e-mail deve ter no máximo 100 caracteres")
    val email: String?,

    @field:NotBlank(message = "A senha é obrigatória")
    @field:Size(min = 6, max = 50, message = "A senha deve ter entre 6 e 50 caracteres")
    val senha: String?
)

data class UsuarioResponse(
    val id: Long,
    val nome: String,
    val email: String,
    val perfis: List<String>
)

fun UsuarioRequest.toEntity(senhaCriptografada: String) = Usuario(
    nome = nome!!.trim(),
    email = email!!.trim().lowercase(),
    senha = senhaCriptografada
)

fun Usuario.toResponse() = UsuarioResponse(
    id = id!!,
    nome = nome,
    email = email,
    perfis = roles.map { it.nome }
)
