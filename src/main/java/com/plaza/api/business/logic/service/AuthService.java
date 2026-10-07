package com.plaza.api.business.logic.service;

import com.plaza.api.business.domain.entity.Usuario;
import com.plaza.api.business.logic.dto.AuthResponseDTO;
import com.plaza.api.business.logic.dto.LoginRequestDTO;
import com.plaza.api.business.logic.dto.RegisterRequestDTO;
import com.plaza.api.business.logic.dto.adapter.UsuarioAdapter;
import com.plaza.api.business.logic.error.ErrorServiceException;
import com.plaza.api.business.persistence.repository.UsuarioRepository;
import com.plaza.api.security.JwtIssuer;
import com.plaza.api.security.UserPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private final JwtIssuer jwtIssuer;
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioAdapter usuarioAdapter;
    private final PasswordEncoder passwordEncoder;

    public AuthService(JwtIssuer jwtIssuer, AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository, UsuarioAdapter usuarioAdapter,
                       PasswordEncoder passwordEncoder) {
        this.jwtIssuer = jwtIssuer;
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.usuarioAdapter = usuarioAdapter;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponseDTO registrar(RegisterRequestDTO request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmailIgnoreCaseAndEliminadoFalse(email)) {
            throw new ErrorServiceException(HttpStatus.CONFLICT, "email_in_use",
                    "Ya existe una cuenta con ese email.");
        }

        Usuario usuario = new Usuario(request.nombre(), email, passwordEncoder.encode(request.password()));
        try {
            usuario = usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException exception) {
            throw new ErrorServiceException(HttpStatus.CONFLICT, "email_in_use",
                    "Ya existe una cuenta con ese email.");
        }
        return respuesta(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponseDTO iniciarSesion(LoginRequestDTO request) {
        String email = normalizarEmail(request.email());
        try {
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.password()));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
            Usuario usuario = usuarioRepository.findById(principal.getUserId())
                    .filter(actual -> !actual.isEliminado())
                    .orElseThrow(() -> credencialesInvalidas());
            return respuesta(usuario, principal);
        } catch (AuthenticationException exception) {
            throw credencialesInvalidas();
        }
    }

    private AuthResponseDTO respuesta(Usuario usuario) {
        UserPrincipal principal = new UserPrincipal(usuario.getId(), usuario.getEmail(), usuario.getPassword(),
                List.of(), true);
        return respuesta(usuario, principal);
    }

    private AuthResponseDTO respuesta(Usuario usuario, UserPrincipal principal) {
        return new AuthResponseDTO(jwtIssuer.issue(principal), "Bearer",
                jwtIssuer.expiracionEnSegundos(), usuarioAdapter.toDTO(usuario));
    }

    private ErrorServiceException credencialesInvalidas() {
        return new ErrorServiceException(HttpStatus.UNAUTHORIZED, "invalid_credentials",
                "Email o contraseña incorrectos.");
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
