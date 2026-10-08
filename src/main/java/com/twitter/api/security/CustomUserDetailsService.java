package com.twitter.api.security;

import com.twitter.api.business.persistence.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return usuarioRepository.findByEmailIgnoreCaseAndEliminadoFalse(email)
                .map(usuario -> new UserPrincipal(usuario.getId(), usuario.getEmail(), usuario.getPassword(),
                        List.of(), true))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }
}
