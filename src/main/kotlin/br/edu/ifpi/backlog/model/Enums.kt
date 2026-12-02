package br.edu.ifpi.backlog.model

enum class GeneroJogo {
    ACAO,
    AVENTURA,
    RPG,
    TIRO,
    ESTRATEGIA,
    ESPORTE,
    CORRIDA,
    LUTA,
    SIMULACAO,
    PLATAFORMA,
    TERROR,
    ROGUELIKE
}

enum class StatusJogo {
    QUERO_JOGAR,
    JOGANDO,
    ZERADO,
    PLATINADO,
    ABANDONADO;

    fun permiteNota() = this == ZERADO || this == PLATINADO || this == ABANDONADO

    fun concluido() = this == ZERADO || this == PLATINADO
}

enum class Plataforma {
    PC,
    PS5,
    PS4,
    XBOX_SERIES,
    XBOX_ONE,
    SWITCH,
    MOBILE
}
