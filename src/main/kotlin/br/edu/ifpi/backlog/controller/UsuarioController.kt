package br.edu.ifpi.backlog.controller

import br.edu.ifpi.backlog.dto.UsuarioRequest
import br.edu.ifpi.backlog.dto.UsuarioResponse
import br.edu.ifpi.backlog.dto.toResponse
import br.edu.ifpi.backlog.security.UsuarioDetail
import br.edu.ifpi.backlog.service.UsuarioService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.util.UriComponentsBuilder

@RestController
@RequestMapping("/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService
) {
    @PostMapping
    fun cadastrar(
        @RequestBody @Valid request: UsuarioRequest,
        uriBuilder: UriComponentsBuilder
    ): ResponseEntity<UsuarioResponse> {
        val usuario = usuarioService.cadastrar(request)
        val uri = uriBuilder.path("/usuarios/me").build().toUri()
        return ResponseEntity.created(uri).body(usuario)
    }

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal usuarioLogado: UsuarioDetail): UsuarioResponse =
        usuarioLogado.usuario.toResponse()
}
