package br.edu.ifpi.backlog.security

import br.edu.ifpi.backlog.model.Usuario
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class UsuarioDetail(
    val usuario: Usuario
) : UserDetails {
    override fun getAuthorities(): MutableCollection<out GrantedAuthority> = usuario.roles

    override fun getPassword(): String = usuario.senha

    override fun getUsername(): String = usuario.email

    override fun isAccountNonExpired(): Boolean = true
    override fun isAccountNonLocked(): Boolean = true
    override fun isCredentialsNonExpired(): Boolean = true
    override fun isEnabled(): Boolean = true
}
