package br.com.climatrack.adapter.in.web;

import br.com.climatrack.domain.model.Tecnico;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Principal do Spring Security com o id do tecnico, para que os controllers
 * nao precisem consultar o banco a cada requisicao.
 */
public record TecnicoPrincipal(Long id, String nome, String email, String senhaHash) implements UserDetails {

    public static TecnicoPrincipal de(Tecnico tecnico) {
        return new TecnicoPrincipal(tecnico.getId(), tecnico.getNome(), tecnico.getEmail(), tecnico.getSenhaHash());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_TECNICO"));
    }

    @Override
    public String getPassword() {
        return senhaHash;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
