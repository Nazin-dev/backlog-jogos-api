package br.edu.ifpi.backlog.repository

import br.edu.ifpi.backlog.model.GeneroJogo
import br.edu.ifpi.backlog.model.Jogo
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface JogoRepository : JpaRepository<Jogo, Long> {
    @Query(
        """
        SELECT j FROM Jogo j
        JOIN FETCH j.desenvolvedora
        WHERE LOWER(j.titulo) LIKE LOWER(CONCAT('%', :titulo, '%'))
          AND (:genero IS NULL OR j.genero = :genero)
        """
    )
    fun buscarComFiltro(
        @Param("titulo") titulo: String,
        @Param("genero") genero: GeneroJogo?,
        pageable: Pageable
    ): Page<Jogo>

    fun existsByTituloIgnoreCase(titulo: String): Boolean

    fun existsByTituloIgnoreCaseAndIdNot(titulo: String, id: Long): Boolean

    fun existsByDesenvolvedoraId(desenvolvedoraId: Long): Boolean
}
