package br.edu.ifpi.backlog.dto

import br.edu.ifpi.backlog.model.Desenvolvedora
import br.edu.ifpi.backlog.model.GeneroJogo
import br.edu.ifpi.backlog.model.Jogo
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

data class JogoRequest(
    @field:NotBlank(message = "O título é obrigatório")
    @field:Size(min = 2, max = 150, message = "O título deve ter entre 2 e 150 caracteres")
    val titulo: String?,

    @field:NotNull(message = "O ano de lançamento é obrigatório")
    @field:Min(value = 1958, message = "O ano de lançamento deve ser a partir de 1958")
    @field:Max(value = 2100, message = "O ano de lançamento deve ser até 2100")
    val anoLancamento: Int?,

    @field:NotNull(message = "O gênero é obrigatório")
    val genero: GeneroJogo?,

    @field:NotNull(message = "O desenvolvedoraId é obrigatório")
    val desenvolvedoraId: Long?
)

data class JogoResponse(
    val id: Long,
    val titulo: String,
    val anoLancamento: Int,
    val genero: GeneroJogo,
    val desenvolvedora: DesenvolvedoraResumoResponse,
    val dataCadastro: LocalDateTime
)

data class DesenvolvedoraResumoResponse(
    val id: Long,
    val nome: String
)

data class RankingJogoResponse(
    val posicao: Int,
    val jogoId: Long,
    val titulo: String,
    val notaMedia: Double,
    val totalNotas: Long
)

data class JogoDesejadoResponse(
    val titulo: String,
    val interessados: Long
)

fun JogoRequest.toEntity(desenvolvedora: Desenvolvedora) = Jogo(
    titulo = titulo!!.trim(),
    anoLancamento = anoLancamento!!,
    genero = genero!!,
    desenvolvedora = desenvolvedora
)

fun JogoRequest.copyTo(jogo: Jogo, desenvolvedora: Desenvolvedora) {
    jogo.titulo = titulo!!.trim()
    jogo.anoLancamento = anoLancamento!!
    jogo.genero = genero!!
    jogo.desenvolvedora = desenvolvedora
}

fun Jogo.toResponse() = JogoResponse(
    id = id!!,
    titulo = titulo,
    anoLancamento = anoLancamento,
    genero = genero,
    desenvolvedora = DesenvolvedoraResumoResponse(id = desenvolvedora.id!!, nome = desenvolvedora.nome),
    dataCadastro = dataCadastro
)
