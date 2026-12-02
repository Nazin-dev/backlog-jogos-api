package br.edu.ifpi.backlog.service

import br.edu.ifpi.backlog.dto.ItemBacklogRequest
import br.edu.ifpi.backlog.dto.ItemBacklogResponse
import br.edu.ifpi.backlog.dto.ResumoBacklogResponse
import br.edu.ifpi.backlog.dto.copyTo
import br.edu.ifpi.backlog.dto.toEntity
import br.edu.ifpi.backlog.dto.toResponse
import br.edu.ifpi.backlog.exception.BusinessException
import br.edu.ifpi.backlog.exception.ConflictException
import br.edu.ifpi.backlog.exception.NotFoundException
import br.edu.ifpi.backlog.model.ItemBacklog
import br.edu.ifpi.backlog.model.Jogo
import br.edu.ifpi.backlog.model.Plataforma
import br.edu.ifpi.backlog.model.StatusJogo
import br.edu.ifpi.backlog.model.Usuario
import br.edu.ifpi.backlog.repository.ItemBacklogRepository
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.Year

@Service
class ItemBacklogService(
    private val itemBacklogRepository: ItemBacklogRepository,
    private val jogoService: JogoService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    // Recebe o id, e não o Usuario, porque a chave do cache precisa ser comparável
    @Cacheable(cacheNames = [CACHE_BACKLOG])
    @Transactional(readOnly = true)
    fun listar(
        usuarioId: Long,
        titulo: String?,
        status: StatusJogo?,
        plataforma: Plataforma?,
        pageable: Pageable
    ): Page<ItemBacklogResponse> {
        log.info(">>> Cache MISS: buscando backlog no BANCO (usuario={}, titulo={}, status={}, plataforma={}, pagina={})",
            usuarioId, titulo, status, plataforma, pageable.pageNumber)
        return itemBacklogRepository
            .buscarDoUsuario(usuarioId, titulo?.trim() ?: "", status, plataforma, pageable.comDesempatePorId())
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun buscarPorId(id: Long, usuario: Usuario): ItemBacklogResponse =
        buscarItemDoUsuario(id, usuario).toResponse()

    @Transactional(readOnly = true)
    fun resumo(usuario: Usuario): ResumoBacklogResponse {
        val linhas = itemBacklogRepository.resumoPorStatus(usuario.id!!)
        val porStatus = StatusJogo.entries.associateWith { 0L }.toMutableMap()
        linhas.forEach { porStatus[it.getStatus()] = it.getQuantidade() }
        return ResumoBacklogResponse(
            totalJogos = linhas.sumOf { it.getQuantidade() },
            totalHoras = linhas.sumOf { it.getHoras() },
            porStatus = porStatus
        )
    }

    @CacheEvict(cacheNames = [CACHE_BACKLOG], allEntries = true)
    @Transactional
    fun adicionar(request: ItemBacklogRequest, usuario: Usuario): ItemBacklogResponse {
        val jogo = jogoService.buscarEntidade(request.jogoId!!)
        if (itemBacklogRepository.existsByUsuarioIdAndJogoIdAndPlataforma(usuario.id!!, jogo.id!!, request.plataforma!!)) {
            throw ConflictException("'${jogo.titulo}' já está no seu backlog na plataforma ${request.plataforma}.")
        }
        val item = request.toEntity(usuario, jogo)
        aplicarRegras(item, jogo)
        return itemBacklogRepository.save(item).toResponse()
    }

    @CacheEvict(cacheNames = [CACHE_BACKLOG], allEntries = true)
    @Transactional
    fun atualizar(id: Long, request: ItemBacklogRequest, usuario: Usuario): ItemBacklogResponse {
        val item = buscarItemDoUsuario(id, usuario)
        val jogo = jogoService.buscarEntidade(request.jogoId!!)
        if (itemBacklogRepository.existsByUsuarioIdAndJogoIdAndPlataformaAndIdNot(
                usuario.id!!, jogo.id!!, request.plataforma!!, id)
        ) {
            throw ConflictException("'${jogo.titulo}' já está no seu backlog na plataforma ${request.plataforma}.")
        }
        request.copyTo(item, jogo)
        aplicarRegras(item, jogo)
        return itemBacklogRepository.save(item).toResponse()
    }

    @CacheEvict(cacheNames = [CACHE_BACKLOG], allEntries = true)
    @Transactional
    fun remover(id: Long, usuario: Usuario) {
        itemBacklogRepository.delete(buscarItemDoUsuario(id, usuario))
    }

    private fun aplicarRegras(item: ItemBacklog, jogo: Jogo) {
        if (jogo.anoLancamento > Year.now().value && item.status != StatusJogo.QUERO_JOGAR) {
            throw BusinessException("'${jogo.titulo}' só sai em ${jogo.anoLancamento}: por enquanto só pode estar em QUERO_JOGAR.")
        }
        if (item.status == StatusJogo.QUERO_JOGAR && (item.horasJogadas > 0 || item.dataInicio != null)) {
            throw BusinessException("Um jogo em QUERO_JOGAR ainda não foi iniciado: não pode ter horas jogadas nem data de início.")
        }
        if (item.nota != null && !item.status.permiteNota()) {
            throw BusinessException("Só dá para dar nota a jogos ZERADO, PLATINADO ou ABANDONADO (status atual: ${item.status}).")
        }
        if (item.dataConclusao != null && !item.status.concluido()) {
            throw BusinessException("Data de conclusão só vale para jogos ZERADO ou PLATINADO.")
        }

        if (item.status == StatusJogo.JOGANDO && item.dataInicio == null) {
            item.dataInicio = LocalDate.now()
        }
        if (item.status.concluido() && item.dataConclusao == null) {
            item.dataConclusao = LocalDate.now()
        }

        val inicio = item.dataInicio
        val conclusao = item.dataConclusao
        if (inicio != null && conclusao != null && conclusao.isBefore(inicio)) {
            throw BusinessException("A data de conclusão ($conclusao) não pode ser antes da data de início ($inicio).")
        }
    }

    private fun buscarItemDoUsuario(id: Long, usuario: Usuario): ItemBacklog {
        val item = itemBacklogRepository.findById(id).orElseThrow {
            NotFoundException("Item de backlog de id $id não encontrado.")
        }
        if (item.usuario.id != usuario.id) {
            throw AccessDeniedException("O item $id pertence ao backlog de outro usuário.")
        }
        return item
    }

    companion object {
        const val CACHE_BACKLOG = "backlog"
    }
}
