package com.twitter.api.business.logic.service;

import com.twitter.api.business.domain.entity.Usuario;
import com.twitter.api.business.logic.dto.LoginRequestDTO;
import com.twitter.api.business.logic.dto.RegisterRequestDTO;
import com.twitter.api.business.logic.dto.adapter.UsuarioAdapter;
import com.twitter.api.business.logic.error.ErrorServiceException;
import com.twitter.api.business.persistence.repository.UsuarioRepository;
import com.twitter.api.security.JwtIssuer;
import com.twitter.api.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private UsuarioRepository repository;
    private JwtIssuer jwtIssuer;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder encoder;
    private AuthService service;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        jwtIssuer = mock(JwtIssuer.class);
        authenticationManager = mock(AuthenticationManager.class);
        encoder = new BCryptPasswordEncoder(4);
        service = new AuthService(jwtIssuer, authenticationManager, repository,
                new UsuarioAdapter(), encoder);
    }

    @Test
    void registraConEmailNormalizadoYPasswordBcrypt() {
        when(repository.existsByEmailIgnoreCaseAndEliminadoFalse("ana@example.com")).thenReturn(false);
        when(repository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtIssuer.issue(any(UserPrincipal.class))).thenReturn("jwt");
        when(jwtIssuer.expiracionEnSegundos()).thenReturn(900L);

        var response = service.registrar(new RegisterRequestDTO(
                "Ana", " ANA@Example.COM ", "password-segura"));

        assertThat(response.accessToken()).isEqualTo("jwt");
        assertThat(response.usuario().getEmail()).isEqualTo("ana@example.com");
        ArgumentCaptor<Usuario> usuario = ArgumentCaptor.forClass(Usuario.class);
        verify(repository).saveAndFlush(usuario.capture());
        assertThat(usuario.getValue().getPassword()).isNotEqualTo("password-segura");
        assertThat(encoder.matches("password-segura", usuario.getValue().getPassword())).isTrue();
    }

    @Test
    void rechazaCredencialesInvalidasSinDistinguirUsuarioInexistente() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("credenciales inválidas"));

        assertThatThrownBy(() -> service.iniciarSesion(
                new LoginRequestDTO("nadie@example.com", "incorrecta")))
                .isInstanceOf(ErrorServiceException.class)
                .hasMessage("Email o contraseña incorrectos.");
    }
}
