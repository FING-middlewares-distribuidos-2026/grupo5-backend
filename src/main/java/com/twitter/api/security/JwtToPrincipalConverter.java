package com.twitter.api.security;

import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JwtToPrincipalConverter {

    public UserPrincipal convert(DecodedJWT jwt) {
        return new UserPrincipal(jwt.getSubject(), jwt.getClaim("u").asString(), null,
                extractAuthorities(jwt), true);
    }

    private List<SimpleGrantedAuthority> extractAuthorities(DecodedJWT jwt) {
        List<String> authorities = jwt.getClaim("a").asList(String.class);
        if (authorities == null) {
            return List.of();
        }
        return authorities.stream().map(SimpleGrantedAuthority::new).toList();
    }
}
