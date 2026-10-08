package com.twitter.api.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

@Component
public class JwtDecoder {

    private final JWTVerifier verifier;

    public JwtDecoder(JwtProperties properties) {
        this.verifier = JWT.require(Algorithm.HMAC256(properties.getSecret()))
                .withIssuer(properties.getIssuer())
                .withAudience(properties.getAudience())
                .build();
    }

    public DecodedJWT decode(String token) {
        return verifier.verify(token);
    }
}
