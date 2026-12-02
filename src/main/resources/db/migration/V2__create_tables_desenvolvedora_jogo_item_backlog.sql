CREATE TABLE desenvolvedora (
    id   BIGINT       NOT NULL AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    pais VARCHAR(50)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_desenvolvedora_nome UNIQUE (nome)
);

CREATE TABLE jogo (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    titulo            VARCHAR(150) NOT NULL,
    ano_lancamento    INT          NOT NULL,
    genero            VARCHAR(30)  NOT NULL,
    desenvolvedora_id BIGINT       NOT NULL,
    data_cadastro     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_jogo_titulo UNIQUE (titulo),
    CONSTRAINT fk_jogo_desenvolvedora FOREIGN KEY (desenvolvedora_id) REFERENCES desenvolvedora (id)
);

CREATE TABLE item_backlog (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id       BIGINT       NOT NULL,
    jogo_id          BIGINT       NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    plataforma       VARCHAR(20)  NOT NULL,
    nota             INT          NULL,
    horas_jogadas    INT          NOT NULL DEFAULT 0,
    data_inicio      DATE         NULL,
    data_conclusao   DATE         NULL,
    comentario       VARCHAR(500) NULL,
    data_cadastro    DATETIME(6)  NOT NULL,
    data_atualizacao DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_item_usuario_jogo_plataforma UNIQUE (usuario_id, jogo_id, plataforma),
    CONSTRAINT fk_item_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_item_jogo    FOREIGN KEY (jogo_id)    REFERENCES jogo (id)
);
