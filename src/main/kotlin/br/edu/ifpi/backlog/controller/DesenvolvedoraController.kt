package br.edu.ifpi.backlog.controller

import br.edu.ifpi.backlog.dto.DesenvolvedoraRequest
import br.edu.ifpi.backlog.dto.DesenvolvedoraResponse
import br.edu.ifpi.backlog.service.DesenvolvedoraService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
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
@RequestMapping("/desenvolvedoras")
class DesenvolvedoraController(
    private val desenvolvedoraService: DesenvolvedoraService
) {
    @GetMapping
    fun listar(
        @RequestParam(required = false) nome: String?,
        @PageableDefault(size = 10, sort = ["nome"]) pageable: Pageable
    ): Page<DesenvolvedoraResponse> = desenvolvedoraService.listar(nome, pageable)

    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): DesenvolvedoraResponse = desenvolvedoraService.buscarPorId(id)

    @PostMapping
    fun cadastrar(
        @RequestBody @Valid request: DesenvolvedoraRequest,
        uriBuilder: UriComponentsBuilder
    ): ResponseEntity<DesenvolvedoraResponse> {
        val desenvolvedora = desenvolvedoraService.cadastrar(request)
        val uri = uriBuilder.path("/desenvolvedoras/{id}").buildAndExpand(desenvolvedora.id).toUri()
        return ResponseEntity.created(uri).body(desenvolvedora)
    }

    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @RequestBody @Valid request: DesenvolvedoraRequest
    ): DesenvolvedoraResponse = desenvolvedoraService.atualizar(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deletar(@PathVariable id: Long) = desenvolvedoraService.deletar(id)
}
