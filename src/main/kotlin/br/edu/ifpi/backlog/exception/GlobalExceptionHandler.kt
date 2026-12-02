package br.edu.ifpi.backlog.exception

import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException
import java.net.URI
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {
    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(ex: NotFoundException, request: HttpServletRequest): ProblemDetail =
        problem(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.message, request)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException, request: HttpServletRequest): ProblemDetail {
        val problem = problem(
            HttpStatus.BAD_REQUEST,
            "Erro de validação",
            "Um ou mais campos estão inválidos.",
            request
        )
        problem.setProperty("erros", ex.bindingResult.fieldErrors.map {
            mapOf("campo" to it.field, "mensagem" to (it.defaultMessage ?: "inválido"))
        })
        return problem
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(ex: HttpMessageNotReadableException, request: HttpServletRequest): ProblemDetail =
        problem(
            HttpStatus.BAD_REQUEST,
            "Corpo da requisição inválido",
            "O JSON enviado está malformado ou contém um valor inválido.",
            request
        )

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(ex: MethodArgumentTypeMismatchException, request: HttpServletRequest): ProblemDetail =
        problem(
            HttpStatus.BAD_REQUEST,
            "Parâmetro inválido",
            "Valor '${ex.value}' inválido para o parâmetro '${ex.name}'.",
            request
        )

    @ExceptionHandler(BusinessException::class)
    fun handleBusiness(ex: BusinessException, request: HttpServletRequest): ProblemDetail =
        problem(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", ex.message, request)

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException, request: HttpServletRequest): ProblemDetail =
        problem(HttpStatus.CONFLICT, "Conflito", ex.message, request)

    @ExceptionHandler(BadCredentialsException::class)
    fun handleBadCredentials(ex: BadCredentialsException, request: HttpServletRequest): ProblemDetail =
        problem(HttpStatus.UNAUTHORIZED, "Falha na autenticação", "E-mail ou senha inválidos.", request)

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(ex: AccessDeniedException, request: HttpServletRequest): ProblemDetail =
        problem(
            HttpStatus.FORBIDDEN,
            "Acesso negado",
            ex.message?.takeIf { it != "Access Denied" }
                ?: "Você não tem permissão para acessar este recurso.",
            request
        )

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNoResource(ex: NoResourceFoundException, request: HttpServletRequest): ProblemDetail =
        problem(HttpStatus.NOT_FOUND, "Rota não encontrada", "A rota ${request.requestURI} não existe.", request)

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception, request: HttpServletRequest): ProblemDetail {
        // Erros do próprio Spring MVC (405, 415...) já trazem um ProblemDetail com o status certo
        if (ex is ErrorResponse) {
            return ex.body.apply {
                instance = URI.create(request.requestURI)
                setProperty("timestamp", Instant.now())
            }
        }
        log.error("Erro inesperado em ${request.method} ${request.requestURI}", ex)
        return problem(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Erro interno",
            "Ocorreu um erro inesperado no servidor.",
            request
        )
    }

    private fun problem(
        status: HttpStatus,
        title: String,
        detail: String?,
        request: HttpServletRequest
    ): ProblemDetail {
        val problem = ProblemDetail.forStatusAndDetail(status, detail ?: title)
        problem.title = title
        problem.instance = URI.create(request.requestURI)
        problem.setProperty("timestamp", Instant.now())
        return problem
    }
}
