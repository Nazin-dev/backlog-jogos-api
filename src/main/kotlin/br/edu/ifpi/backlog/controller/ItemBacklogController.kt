package br.edu.ifpi.backlog.controller

import br.edu.ifpi.backlog.dto.ItemBacklogRequest
import br.edu.ifpi.backlog.dto.ItemBacklogResponse
import br.edu.ifpi.backlog.dto.ResumoBacklogResponse
import br.edu.ifpi.backlog.model.Plataforma
import br.edu.ifpi.backlog.model.StatusJogo
import br.edu.ifpi.backlog.security.UsuarioDetail
import br.edu.ifpi.backlog.service.ItemBacklogService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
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
@RequestMapping("/backlog")
class ItemBacklogController(
    private val itemBacklogService: ItemBacklogService
) {
    @GetMapping
    fun listar(
        @AuthenticationPrincipal usuarioLogado: UsuarioDetail,
        @RequestParam(required = false) titulo: String?,
        @RequestParam(required = false) status: StatusJogo?,
        @RequestParam(required = false) plataforma: Plataforma?,
        @PageableDefault(size = 10, sort = ["dataAtualizacao"], direction = Sort.Direction.DESC) pageable: Pageable
    ): Page<ItemBacklogResponse> =
        itemBacklogService.listar(usuarioLogado.usuario.id!!, titulo, status, plataforma, pageable)

    @GetMapping("/resumo")
    fun resumo(@AuthenticationPrincipal usuarioLogado: UsuarioDetail): ResumoBacklogResponse =
        itemBacklogService.resumo(usuarioLogado.usuario)

    @GetMapping("/{id}")
    fun buscarPorId(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioLogado: UsuarioDetail
    ): ItemBacklogResponse = itemBacklogService.buscarPorId(id, usuarioLogado.usuario)

    @PostMapping
    fun adicionar(
        @RequestBody @Valid request: ItemBacklogRequest,
        @AuthenticationPrincipal usuarioLogado: UsuarioDetail,
        uriBuilder: UriComponentsBuilder
    ): ResponseEntity<ItemBacklogResponse> {
        val item = itemBacklogService.adicionar(request, usuarioLogado.usuario)
        val uri = uriBuilder.path("/backlog/{id}").buildAndExpand(item.id).toUri()
        return ResponseEntity.created(uri).body(item)
    }

    @PutMapping("/{id}")
    fun atualizar(
        @PathVariable id: Long,
        @RequestBody @Valid request: ItemBacklogRequest,
        @AuthenticationPrincipal usuarioLogado: UsuarioDetail
    ): ItemBacklogResponse = itemBacklogService.atualizar(id, request, usuarioLogado.usuario)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun remover(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioLogado: UsuarioDetail
    ) = itemBacklogService.remover(id, usuarioLogado.usuario)
}
