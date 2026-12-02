package br.edu.ifpi.backlog.controller

import br.edu.ifpi.backlog.dto.JogoDesejadoResponse
import br.edu.ifpi.backlog.dto.JogoRequest
import br.edu.ifpi.backlog.dto.JogoResponse
import br.edu.ifpi.backlog.dto.RankingJogoResponse
import br.edu.ifpi.backlog.model.GeneroJogo
import br.edu.ifpi.backlog.service.JogoService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.util.UriComponentsBuilder

@RestController
@RequestMapping("/jogos")
class JogoController(
    private val jogoService: JogoService
) {
    @GetMapping
    fun listar(
        @RequestParam(required = false) titulo: String?,
        @RequestParam(required = false) genero: GeneroJogo?,
        @PageableDefault(size = 10, sort = ["titulo"], direction = Sort.Direction.ASC) pageable: Pageable
    ): Page<JogoResponse> = jogoService.listar(titulo, genero, pageable)

    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): JogoResponse = jogoService.buscarPorId(id)

    @GetMapping("/ranking")
    fun ranking(
        @RequestParam(defaultValue = "1") minimoNotas: Long,
        @RequestParam(defaultValue = "10") limite: Int
    ): List<RankingJogoResponse> = jogoService.ranking(minimoNotas, limite.coerceIn(1, 50))

    @GetMapping("/relatorio/mais-desejados")
    @PreAuthorize("hasRole('ADMIN')")
    fun maisDesejados(): List<JogoDesejadoResponse> = jogoService.maisDesejados()

    @PostMapping
    fun cadastrar(
        @RequestBody @Valid request: JogoRequest,
        uriBuilder: UriComponentsBuilder
    ): ResponseEntity<JogoResponse> {
        val jogo = jogoService.cadastrar(request)
        val uri = uriBuilder.path("/jogos/{id}").buildAndExpand(jogo.id).toUri()
        return ResponseEntity.created(uri).body(jogo)
    }

    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @RequestBody @Valid request: JogoRequest
    ): JogoResponse = jogoService.atualizar(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) = jogoService.deletar(id)
}
