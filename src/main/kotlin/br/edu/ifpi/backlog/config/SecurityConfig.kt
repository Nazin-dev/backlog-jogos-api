package br.edu.ifpi.backlog.config

import br.edu.ifpi.backlog.security.JwtAuthenticationFilter
import br.edu.ifpi.backlog.security.SecurityErrorHandlers
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class SecurityConfig {
    private val admin = "ADMIN"
    private val curador = "CURADOR"
    private val jogador = "JOGADOR"

    @Bean
    fun filterChain(
        http: HttpSecurity,
        jwtAuthenticationFilter: JwtAuthenticationFilter,
        securityErrorHandlers: SecurityErrorHandlers
    ): SecurityFilterChain {
        http
            .csrf { it.disable() }

            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }

            .authorizeHttpRequests { auth ->
                auth.requestMatchers(HttpMethod.POST, "/login").permitAll()
                auth.requestMatchers(HttpMethod.POST, "/usuarios").permitAll()
                auth.requestMatchers("/error").permitAll()

                auth.requestMatchers(HttpMethod.GET, "/jogos/**", "/desenvolvedoras/**")
                    .hasAnyRole(jogador, curador, admin)
                auth.requestMatchers(HttpMethod.POST, "/jogos", "/desenvolvedoras")
                    .hasAnyRole(curador, admin)
                auth.requestMatchers(HttpMethod.PUT, "/jogos/**", "/desenvolvedoras/**")
                    .hasAnyRole(curador, admin)
                auth.requestMatchers(HttpMethod.DELETE, "/jogos/**", "/desenvolvedoras/**")
                    .hasRole(admin)

                auth.requestMatchers("/backlog/**").hasRole(jogador)

                auth.requestMatchers(HttpMethod.GET, "/usuarios/me").authenticated()

                auth.anyRequest().authenticated()
            }

            .exceptionHandling {
                it.authenticationEntryPoint(securityErrorHandlers)
                it.accessDeniedHandler(securityErrorHandlers)
            }

            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }

    // Mantém o filtro JWT só dentro da cadeia de segurança, e não também como filtro comum do servidor
    @Bean
    fun jwtFilterRegistration(filter: JwtAuthenticationFilter): FilterRegistrationBean<JwtAuthenticationFilter> =
        FilterRegistrationBean(filter).apply { isEnabled = false }

    @Bean
    fun authenticationManager(configuration: AuthenticationConfiguration): AuthenticationManager =
        configuration.authenticationManager

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()
}
