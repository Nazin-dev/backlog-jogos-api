package br.edu.ifpi.backlog.service

import br.edu.ifpi.backlog.dto.DesenvolvedoraRequest
import br.edu.ifpi.backlog.dto.DesenvolvedoraResponse
import br.edu.ifpi.backlog.dto.copyTo
import br.edu.ifpi.backlog.dto.toEntity
import br.edu.ifpi.backlog.dto.toResponse
import br.edu.ifpi.backlog.exception.ConflictException
import br.edu.ifpi.backlog.exception.NotFoundException
import br.edu.ifpi.backlog.model.Desenvolvedora
import br.edu.ifpi.backlog.repository.DesenvolvedoraRepository
import br.edu.ifpi.backlog.repository.JogoRepository
import org.springframework.cache.annotation.CacheEvict
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DesenvolvedoraService(
    private val desenvolvedoraRepository: DesenvolvedoraRepository,
    private val jogoRepository: JogoRepository
) {
    @Transactional(readOnly = true)
    fun listar(nome: String?, pageable: Pageable): Page<DesenvolvedoraResponse> {
        val paginacao = pageable.comDesempatePorId()
        val desenvolvedoras = if (nome.isNullOrBlank()) {
            desenvolvedoraRepository.findAll(paginacao)
        } else {
            desenvolvedoraRepository.findByNomeContainingIgnoreCase(nome.trim(), paginacao)
        }
        return desenvolvedoras.map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun buscarPorId(id: Long): DesenvolvedoraResponse = buscarEntidade(id).toResponse()

    @Transactional
    fun cadastrar(request: DesenvolvedoraRequest): DesenvolvedoraResponse {
        if (desenvolvedoraRepository.existsByNomeIgnoreCase(request.nome!!.trim())) {
            throw ConflictException("A desenvolvedora '${request.nome}' já está cadastrada.")
        }
        return desenvolvedoraRepository.save(request.toEntity()).toResponse()
    }

    @CacheEvict(cacheNames = [JogoService.CACHE_JOGOS], allEntries = true)
    @Transactional
    fun atualizar(id: Long, request: DesenvolvedoraRequest): DesenvolvedoraResponse {
        val desenvolvedora = buscarEntidade(id)
        if (desenvolvedoraRepository.existsByNomeIgnoreCaseAndIdNot(request.nome!!.trim(), id)) {
            throw ConflictException("Já existe outra desenvolvedora chamada '${request.nome}'.")
        }
        request.copyTo(desenvolvedora)
        return desenvolvedoraRepository.save(desenvolvedora).toResponse()
    }

    @Transactional
    fun deletar(id: Long) {
        val desenvolvedora = buscarEntidade(id)
        if (jogoRepository.existsByDesenvolvedoraId(id)) {
            throw ConflictException("A desenvolvedora '${desenvolvedora.nome}' possui jogos no catálogo e não pode ser excluída.")
        }
        desenvolvedoraRepository.delete(desenvolvedora)
    }

    fun buscarEntidade(id: Long): Desenvolvedora =
        desenvolvedoraRepository.findById(id).orElseThrow {
            NotFoundException("Desenvolvedora de id $id não encontrada.")
        }
}
