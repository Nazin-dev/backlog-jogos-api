package br.edu.ifpi.backlog.service

import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort

/** Desempata a ordenação pelo id, para a paginação não repetir nem pular registros. */
fun Pageable.comDesempatePorId(): Pageable =
    if (isUnpaged || sort.getOrderFor("id") != null) this
    else PageRequest.of(pageNumber, pageSize, sort.and(Sort.by("id")))
