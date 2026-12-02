package br.edu.ifpi.backlog.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import javax.crypto.SecretKey

@Service
class TokenService(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") val expirationMillis: Long
) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val signingKey: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(Charsets.UTF_8))

    fun gerarToken(email: String, perfis: List<String>): String {
        val agora = Date()
        return Jwts.builder()
            .issuer("backlog-jogos-api")
            .subject(email)
            .claim("perfis", perfis)
            .issuedAt(agora)
            .expiration(Date(agora.time + expirationMillis))
            .signWith(signingKey)
            .compact()
    }

    fun validarTokenEObterEmail(token: String): String? =
        try {
            Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .payload
                .subject
        } catch (e: Exception) {
            log.debug("Token JWT inválido: {}", e.message)
            null
        }
}
