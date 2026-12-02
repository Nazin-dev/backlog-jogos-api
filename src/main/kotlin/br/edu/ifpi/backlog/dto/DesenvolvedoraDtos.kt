package br.edu.ifpi.backlog.dto

import br.edu.ifpi.backlog.model.Desenvolvedora
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class DesenvolvedoraRequest(
    @field:NotBlank(message = "O nome é obrigatório")
    @field:Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres")
    val nome: String?,

    @field:NotBlank(message = "O país é obrigatório")
    @field:Size(max = 50, message = "O país deve ter no máximo 50 caracteres")
    val pais: String?
)

data class DesenvolvedoraResponse(
    val id: Long,
    val nome: String,
    val pais: String
)

fun DesenvolvedoraRequest.toEntity() = Desenvolvedora(
    nome = nome!!.trim(),
    pais = pais!!.trim()
)

fun DesenvolvedoraRequest.copyTo(desenvolvedora: Desenvolvedora) {
    desenvolvedora.nome = nome!!.trim()
    desenvolvedora.pais = pais!!.trim()
}

fun Desenvolvedora.toResponse() = DesenvolvedoraResponse(
    id = id!!,
    nome = nome,
    pais = pais
)
