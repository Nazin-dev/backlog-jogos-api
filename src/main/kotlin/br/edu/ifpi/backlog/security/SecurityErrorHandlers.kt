package br.edu.ifpi.backlog.security

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.stereotype.Component
import java.net.URI
import java.time.Instant

@Component
class SecurityErrorHandlers(
    private val objectMapper: ObjectMapper
) : AuthenticationEntryPoint, AccessDeniedHandler {
    override fun commence(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authException: AuthenticationException
    ) = escrever(
        response, request, HttpStatus.UNAUTHORIZED, "Não autenticado",
        "Envie um token JWT válido no cabeçalho 'Authorization: Bearer <token>'. Faça login em POST /login."
    )

    override fun handle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        accessDeniedException: AccessDeniedException
    ) = escrever(
        response, request, HttpStatus.FORBIDDEN, "Acesso negado",
        "Seu perfil não tem permissão para ${request.method} ${request.requestURI}."
    )

    private fun escrever(
        response: HttpServletResponse,
        request: HttpServletRequest,
        status: HttpStatus,
        title: String,
        detail: String
    ) {
        val problem = ProblemDetail.forStatusAndDetail(status, detail).apply {
            this.title = title
            instance = URI.create(request.requestURI)
            setProperty("timestamp", Instant.now())
        }
        response.status = status.value()
        response.contentType = MediaType.APPLICATION_PROBLEM_JSON_VALUE
        response.characterEncoding = "UTF-8"
        objectMapper.writeValue(response.outputStream, problem)
    }
}
