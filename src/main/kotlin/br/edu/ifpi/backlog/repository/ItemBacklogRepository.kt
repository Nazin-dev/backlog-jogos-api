package br.edu.ifpi.backlog.repository

import br.edu.ifpi.backlog.model.ItemBacklog
import br.edu.ifpi.backlog.model.Plataforma
import br.edu.ifpi.backlog.model.StatusJogo
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ItemBacklogRepository : JpaRepository<ItemBacklog, Long> {
    @Query(
        """
        SELECT i FROM ItemBacklog i
        JOIN FETCH i.jogo j
        WHERE i.usuario.id = :usuarioId
          AND LOWER(j.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
          AND (:status IS NULL OR i.status = :status)
          AND (:plataforma IS NULL OR i.plataforma = :plataforma)
        """
    )
    fun buscarDoUsuario(
        @Param("usuarioId") usuarioId: Long,
        @Param("titulo") titulo: String,
        @Param("status") status: StatusJogo?,
        @Param("plataforma") plataforma: Plataforma?,
        pageable: Pageable
    ): Page<ItemBacklog>

    @Query(
        """
        SELECT i.status AS status, COUNT(i) AS quantidade, COALESCE(SUM(i.horasJogadas), 0) AS horas
        FROM ItemBacklog i
        WHERE i.usuario.id = :usuarioId
        GROUP BY i.status
        """
    )
    fun resumoPorStatus(@Param("usuarioId") usuarioId: Long): List<ResumoStatus>

    @Query(
        """
        SELECT j.id AS jogoId, j.titulo AS titulo, AVG(i.nota) AS media, COUNT(i.nota) AS totalNotas
        FROM ItemBacklog i
        JOIN i.jogo j
        WHERE i.nota IS NOT NULL
        GROUP BY j.id, j.titulo
        HAVING COUNT(i.nota) >= :minimoNotas
        ORDER BY AVG(i.nota) DESC, COUNT(i.nota) DESC, j.titulo
        """
    )
    fun ranking(@Param("minimoNotas") minimoNotas: Long, pageable: Pageable): List<RankingJogo>

    @Query(
        value = """
        SELECT j.titulo AS titulo, COUNT(*) AS interessados
        FROM item_backlog i
        INNER JOIN jogo j ON j.id = i.jogo_id
        WHERE i.status = 'QUERO_JOGAR'
        GROUP BY j.id, j.titulo
        ORDER BY interessados DESC, j.titulo
        LIMIT 10
        """,
        nativeQuery = true
    )
    fun maisDesejados(): List<JogoDesejado>

    fun existsByUsuarioIdAndJogoIdAndPlataforma(usuarioId: Long, jogoId: Long, plataforma: Plataforma): Boolean

    fun existsByUsuarioIdAndJogoIdAndPlataformaAndIdNot(
        usuarioId: Long, jogoId: Long, plataforma: Plataforma, id: Long
    ): Boolean

    fun existsByJogoId(jogoId: Long): Boolean
}

interface ResumoStatus {
    fun getStatus(): StatusJogo
    fun getQuantidade(): Long
    fun getHoras(): Long
}

interface RankingJogo {
    fun getJogoId(): Long
    fun getTitulo(): String
    fun getMedia(): Double
    fun getTotalNotas(): Long
}

interface JogoDesejado {
    fun getTitulo(): String
    fun getInteressados(): Long
}
