package com.twitter.api.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtIssuer {

    private final JwtProperties properties;
    private final Algorithm algorithm;
    private final Clock clock = Clock.systemUTC();

    public JwtIssuer(JwtProperties properties) {
        this.properties = properties;
        this.algorithm = Algorithm.HMAC256(properties.getSecret());
    }

    public String issue(UserPrincipal principal) {
        Instant emitido = clock.instant();
        return JWT.create()
                .withIssuer(properties.getIssuer())
                .withAudience(properties.getAudience())
                .withSubject(principal.getUserId())
                .withClaim("u", principal.getUsername())
                .withArrayClaim("a", principal.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).toArray(String[]::new))
                .withIssuedAt(Date.from(emitido))
                .withExpiresAt(Date.from(emitido.plus(properties.getExpiration())))
                .sign(algorithm);
    }

    public long expiracionEnSegundos() {
        return properties.getExpiration().toSeconds();
    }
}
