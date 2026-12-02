INSERT INTO role (id, nome) VALUES (1, 'ADMIN');
INSERT INTO role (id, nome) VALUES (2, 'CURADOR');
INSERT INTO role (id, nome) VALUES (3, 'JOGADOR');

-- Senha de todos os usuários: 123456 (hash BCrypt)
INSERT INTO usuario (id, nome, email, senha) VALUES
    (1, 'Ana Admin',      'admin@backlog.com',    '$2a$10$FRVyav/zdV8mFvY6PzhKLe1rnWOBnDUz3viCJdNNK0nNA9rKs64/S'),
    (2, 'Caio Curador',   'curador@backlog.com',  '$2a$10$FRVyav/zdV8mFvY6PzhKLe1rnWOBnDUz3viCJdNNK0nNA9rKs64/S'),
    (3, 'Julia Jogadora', 'jogadora@backlog.com', '$2a$10$FRVyav/zdV8mFvY6PzhKLe1rnWOBnDUz3viCJdNNK0nNA9rKs64/S'),
    (4, 'Pedro Jogador',  'pedro@backlog.com',    '$2a$10$FRVyav/zdV8mFvY6PzhKLe1rnWOBnDUz3viCJdNNK0nNA9rKs64/S');

INSERT INTO usuario_role (usuario_id, role_id) VALUES (1, 1);
INSERT INTO usuario_role (usuario_id, role_id) VALUES (1, 2);
INSERT INTO usuario_role (usuario_id, role_id) VALUES (1, 3);
INSERT INTO usuario_role (usuario_id, role_id) VALUES (2, 2);
INSERT INTO usuario_role (usuario_id, role_id) VALUES (3, 3);
INSERT INTO usuario_role (usuario_id, role_id) VALUES (4, 3);

INSERT INTO desenvolvedora (id, nome, pais) VALUES
    (1, 'Rockstar Games',      'Estados Unidos'),
    (2, 'Nintendo',            'Japão'),
    (3, 'CD Projekt Red',      'Polônia'),
    (4, 'FromSoftware',        'Japão'),
    (5, 'Naughty Dog',         'Estados Unidos'),
    (6, 'Santa Monica Studio', 'Estados Unidos'),
    (7, 'ConcernedApe',        'Estados Unidos'),
    (8, 'Supergiant Games',    'Estados Unidos'),
    (9, 'Team Cherry',         'Austrália');

INSERT INTO jogo (id, titulo, ano_lancamento, genero, desenvolvedora_id, data_cadastro) VALUES
    (1,  'Red Dead Redemption 2',                    2018, 'AVENTURA',   1, NOW()),
    (2,  'Grand Theft Auto V',                       2013, 'ACAO',       1, NOW()),
    (3,  'The Legend of Zelda: Breath of the Wild',  2017, 'AVENTURA',   2, NOW()),
    (4,  'Super Mario Odyssey',                      2017, 'PLATAFORMA', 2, NOW()),
    (5,  'The Witcher 3: Wild Hunt',                 2015, 'RPG',        3, NOW()),
    (6,  'Cyberpunk 2077',                           2020, 'RPG',        3, NOW()),
    (7,  'Elden Ring',                               2022, 'RPG',        4, NOW()),
    (8,  'Sekiro: Shadows Die Twice',                2019, 'ACAO',       4, NOW()),
    (9,  'The Last of Us Part II',                   2020, 'ACAO',       5, NOW()),
    (10, 'God of War Ragnarök',                      2022, 'ACAO',       6, NOW()),
    (11, 'Stardew Valley',                           2016, 'SIMULACAO',  7, NOW()),
    (12, 'Hades',                                    2020, 'ROGUELIKE',  8, NOW()),
    (13, 'Hollow Knight',                            2017, 'PLATAFORMA', 9, NOW()),
    (14, 'Hollow Knight: Silksong',                  2025, 'PLATAFORMA', 9, NOW());

INSERT INTO item_backlog (id, usuario_id, jogo_id, status, plataforma, nota, horas_jogadas, data_inicio, data_conclusao, comentario, data_cadastro, data_atualizacao) VALUES
    (1,  3, 7,  'PLATINADO',   'PS5',    10, 140, '2025-02-10', '2025-05-20', 'Melhor jogo que já joguei.',            NOW(), NOW()),
    (2,  3, 12, 'ZERADO',      'PC',      9,  45, '2025-06-01', '2025-06-28', 'Viciante, uma run por noite.',          NOW(), NOW()),
    (3,  3, 1,  'JOGANDO',     'PS4',  NULL,  30, '2026-10-15', NULL,         NULL,                                    NOW(), NOW()),
    (4,  3, 5,  'ABANDONADO',  'PC',      6,  12, '2024-11-03', NULL,         'Muito texto, vou tentar de novo um dia.', NOW(), NOW()),
    (5,  3, 14, 'QUERO_JOGAR', 'SWITCH', NULL,  0, NULL,         NULL,         NULL,                                    NOW(), NOW()),
    (6,  3, 6,  'QUERO_JOGAR', 'PC',   NULL,   0, NULL,         NULL,         'Esperando promoção.',                   NOW(), NOW()),
    (7,  4, 7,  'ZERADO',      'PC',      9,  95, '2024-03-01', '2024-04-15', NULL,                                    NOW(), NOW()),
    (8,  4, 11, 'JOGANDO',     'SWITCH', NULL, 60, '2026-08-20', NULL,         'Já estou no terceiro ano da fazenda.',  NOW(), NOW()),
    (9,  4, 2,  'PLATINADO',   'PS5',     8, 120, '2023-01-05', '2023-06-30', NULL,                                    NOW(), NOW()),
    (10, 4, 8,  'ABANDONADO',  'PS4',     7,  20, '2025-09-10', NULL,         'Difícil demais pra mim.',               NOW(), NOW()),
    (11, 4, 3,  'QUERO_JOGAR', 'SWITCH', NULL,  0, NULL,         NULL,         NULL,                                    NOW(), NOW()),
    (14, 4, 14, 'QUERO_JOGAR', 'PC',     NULL,  0, NULL,         NULL,         NULL,                                    NOW(), NOW()),
    (12, 1, 10, 'ZERADO',      'PS5',     9,  35, '2025-01-02', '2025-02-01', NULL,                                    NOW(), NOW()),
    (13, 1, 12, 'QUERO_JOGAR', 'SWITCH', NULL,  0, NULL,         NULL,         NULL,                                    NOW(), NOW()),
    (15, 1, 14, 'QUERO_JOGAR', 'SWITCH', NULL,  0, NULL,         NULL,         NULL,                                    NOW(), NOW());
