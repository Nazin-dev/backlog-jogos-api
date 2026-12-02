# Backlog de Jogos API

API REST em Kotlin e Spring Boot para registrar os jogos que você quer jogar, está jogando ou já terminou.

## Requisitos

- JDK 21 ou mais novo
- MySQL 8 na porta 3306

## Como rodar

1. No MySQL, como root, execute o script `criar-usuario.sql` (uma vez só).
2. Na pasta do projeto, rode:

   ```bash
   ./mvnw spring-boot:run
   ```

   No Windows, use `mvnw.cmd spring-boot:run`. Pelo IntelliJ, rode `BacklogJogosApiApplication.kt`.

O banco `backlog_jogos` é criado na primeira execução. A API fica em `http://localhost:8080`.

## Usuários de teste

Senha de todos: `123456`

| E-mail | Perfis |
|---|---|
| admin@backlog.com | ADMIN, CURADOR, JOGADOR |
| curador@backlog.com | CURADOR |
| jogadora@backlog.com | JOGADOR |
| pedro@backlog.com | JOGADOR |

O login é em `POST /login`. As requisições estão em `postman/backlog-jogos-api.postman_collection.json`.
