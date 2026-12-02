package br.edu.ifpi.backlog.service

import br.edu.ifpi.backlog.dto.JogoDesejadoResponse
import br.edu.ifpi.backlog.dto.JogoRequest
import br.edu.ifpi.backlog.dto.JogoResponse
import br.edu.ifpi.backlog.dto.RankingJogoResponse
import br.edu.ifpi.backlog.dto.copyTo
import br.edu.ifpi.backlog.dto.toEntity
import br.edu.ifpi.backlog.dto.toResponse
import br.edu.ifpi.backlog.exception.ConflictException
import br.edu.ifpi.backlog.exception.NotFoundException
import br.edu.ifpi.backlog.model.GeneroJogo
import br.edu.ifpi.backlog.model.Jogo
import br.edu.ifpi.backlog.repository.ItemBacklogRepository
import br.edu.ifpi.backlog.repository.JogoRepository
import org.slf4j.LoggerFactory
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Cacheable
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.math.roundToInt

@Service
class JogoService(
    private val jogoRepository: JogoRepository,
    private val itemBacklogRepository: ItemBacklogRepository,
    private val desenvolvedoraService: DesenvolvedoraService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Cacheable(cacheNames = [CACHE_JOGOS])
    @Transactional(readOnly = true)
    fun listar(titulo: String?, genero: GeneroJogo?, pageable: Pageable): Page<JogoResponse> {
        log.info(">>> Cache MISS: buscando jogos no BANCO (titulo={}, genero={}, pagina={})",
            titulo, genero, pageable.pageNumber)
        return jogoRepository
            .buscarComFiltro(titulo?.trim() ?: "", genero, pageable.comDesempatePorId())
            .map { it.toResponse() }
    }

    @Transactional(readOnly = true)
    fun buscarPorId(id: Long): JogoResponse = buscarEntidade(id).toResponse()

    @Transactional(readOnly = true)
    fun ranking(minimoNotas: Long, limite: Int): List<RankingJogoResponse> =
        itemBacklogRepository.ranking(minimoNotas, PageRequest.of(0, limite))
            .mapIndexed { indice, linha ->
                RankingJogoResponse(
                    posicao = indice + 1,
                    jogoId = linha.getJogoId(),
                    titulo = linha.getTitulo(),
                    notaMedia = (linha.getMedia() * 10).roundToInt() / 10.0,
                    totalNotas = linha.getTotalNotas()
                )
            }

    @Transactional(readOnly = true)
    fun maisDesejados(): List<JogoDesejadoResponse> =
        itemBacklogRepository.maisDesejados().map { JogoDesejadoResponse(it.getTitulo(), it.getInteressados()) }

    @CacheEvict(cacheNames = [CACHE_JOGOS], allEntries = true)
    @Transactional
    fun cadastrar(request: JogoRequest): JogoResponse {
        if (jogoRepository.existsByTituloIgnoreCase(request.titulo!!.trim())) {
            throw ConflictException("O jogo '${request.titulo}' já está no catálogo.")
        }
        val desenvolvedora = desenvolvedoraService.buscarEntidade(request.desenvolvedoraId!!)
        return jogoRepository.save(request.toEntity(desenvolvedora)).toResponse()
    }

    @CacheEvict(cacheNames = [CACHE_JOGOS, ItemBacklogService.CACHE_BACKLOG], allEntries = true)
    @Transactional
    fun atualizar(id: Long, request: JogoRequest): JogoResponse {
        val jogo = buscarEntidade(id)
        if (jogoRepository.existsByTituloIgnoreCaseAndIdNot(request.titulo!!.trim(), id)) {
            throw ConflictException("Já existe outro jogo chamado '${request.titulo}' no catálogo.")
        }
        val desenvolvedora = desenvolvedoraService.buscarEntidade(request.desenvolvedoraId!!)
        request.copyTo(jogo, desenvolvedora)
        return jogoRepository.save(jogo).toResponse()
    }

    @CacheEvict(cacheNames = [CACHE_JOGOS], allEntries = true)
    @Transactional
    fun deletar(id: Long) {
        val jogo = buscarEntidade(id)
        if (itemBacklogRepository.existsByJogoId(id)) {
            throw ConflictException("'${jogo.titulo}' está no backlog de algum usuário e não pode ser excluído.")
        }
        jogoRepository.delete(jogo)
    }

    fun buscarEntidade(id: Long): Jogo =
        jogoRepository.findById(id).orElseThrow {
            NotFoundException("Jogo de id $id não encontrado.")
        }

    companion object {
        const val CACHE_JOGOS = "jogos"
    }
}
