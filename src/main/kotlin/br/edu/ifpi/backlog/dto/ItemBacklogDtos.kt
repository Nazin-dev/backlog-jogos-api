package br.edu.ifpi.backlog.dto

import br.edu.ifpi.backlog.model.GeneroJogo
import br.edu.ifpi.backlog.model.ItemBacklog
import br.edu.ifpi.backlog.model.Jogo
import br.edu.ifpi.backlog.model.Plataforma
import br.edu.ifpi.backlog.model.StatusJogo
import br.edu.ifpi.backlog.model.Usuario
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.PastOrPresent
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.time.LocalDateTime

data class ItemBacklogRequest(
    @field:NotNull(message = "O jogoId é obrigatório")
    val jogoId: Long?,

    @field:NotNull(message = "O status é obrigatório")
    val status: StatusJogo?,

    @field:NotNull(message = "A plataforma é obrigatória")
    val plataforma: Plataforma?,

    @field:Min(value = 0, message = "A nota mínima é 0")
    @field:Max(value = 10, message = "A nota máxima é 10")
    val nota: Int? = null,

    @field:PositiveOrZero(message = "As horas jogadas não podem ser negativas")
    @field:Max(value = 10000, message = "As horas jogadas devem ser no máximo 10000")
    val horasJogadas: Int? = 0,

    @field:PastOrPresent(message = "A data de início não pode estar no futuro")
    val dataInicio: LocalDate? = null,

    @field:PastOrPresent(message = "A data de conclusão não pode estar no futuro")
    val dataConclusao: LocalDate? = null,

    @field:Size(max = 500, message = "O comentário deve ter no máximo 500 caracteres")
    val comentario: String? = null
)

data class ItemBacklogResponse(
    val id: Long,
    val jogo: JogoResumoResponse,
    val status: StatusJogo,
    val plataforma: Plataforma,
    val nota: Int?,
    val horasJogadas: Int,
    val dataInicio: LocalDate?,
    val dataConclusao: LocalDate?,
    val comentario: String?,
    val dataAtualizacao: LocalDateTime
)

data class JogoResumoResponse(
    val id: Long,
    val titulo: String,
    val genero: GeneroJogo
)

data class ResumoBacklogResponse(
    val totalJogos: Long,
    val totalHoras: Long,
    val porStatus: Map<StatusJogo, Long>
)

fun ItemBacklogRequest.toEntity(usuario: Usuario, jogo: Jogo) = ItemBacklog(
    usuario = usuario,
    jogo = jogo,
    status = status!!,
    plataforma = plataforma!!,
    nota = nota,
    horasJogadas = horasJogadas ?: 0,
    dataInicio = dataInicio,
    dataConclusao = dataConclusao,
    comentario = comentario?.trim()?.ifBlank { null }
)

fun ItemBacklogRequest.copyTo(item: ItemBacklog, jogo: Jogo) {
    item.jogo = jogo
    item.status = status!!
    item.plataforma = plataforma!!
    item.nota = nota
    item.horasJogadas = horasJogadas ?: 0
    item.dataInicio = dataInicio
    item.dataConclusao = dataConclusao
    item.comentario = comentario?.trim()?.ifBlank { null }
    item.dataAtualizacao = LocalDateTime.now()
}

fun ItemBacklog.toResponse() = ItemBacklogResponse(
    id = id!!,
    jogo = JogoResumoResponse(id = jogo.id!!, titulo = jogo.titulo, genero = jogo.genero),
    status = status,
    plataforma = plataforma,
    nota = nota,
    horasJogadas = horasJogadas,
    dataInicio = dataInicio,
    dataConclusao = dataConclusao,
    comentario = comentario,
    dataAtualizacao = dataAtualizacao
)
