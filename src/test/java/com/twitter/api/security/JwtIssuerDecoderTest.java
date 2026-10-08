package com.twitter.api.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtIssuerDecoderTest {

    @Test
    void creaYValidaTokenConIssuerAudienceYFirma() {
        JwtProperties properties = properties();
        JwtIssuer issuer = new JwtIssuer(properties);
        JwtDecoder decoder = new JwtDecoder(properties);
        UserPrincipal principal = new UserPrincipal(
                "usuario-id", "ana@example.com", "hash", List.of(), true);

        var token = issuer.issue(principal);
        var jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo("usuario-id");
        assertThat(jwt.getClaim("u").asString()).isEqualTo("ana@example.com");
        assertThat(issuer.expiracionEnSegundos()).isEqualTo(900);
    }

    @Test
    void rechazaTokenAlterado() {
        JwtProperties properties = properties();
        JwtIssuer issuer = new JwtIssuer(properties);
        JwtDecoder decoder = new JwtDecoder(properties);
        String token = issuer.issue(new UserPrincipal(
                "usuario-id", "ana@example.com", "hash", List.of(), true));
        String[] partes = token.split("\\.");
        partes[2] = (partes[2].startsWith("a") ? "b" : "a") + partes[2].substring(1);

        assertThatThrownBy(() -> decoder.decode(String.join(".", partes)))
                .isInstanceOf(JWTVerificationException.class);
    }

    private JwtProperties properties() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("secreto-de-pruebas-con-mas-de-treinta-y-dos-caracteres-seguros");
        properties.setIssuer("twitter-api-test");
        properties.setAudience("twitter-tests");
        properties.setExpiration(Duration.ofMinutes(15));
        return properties;
    }
}
