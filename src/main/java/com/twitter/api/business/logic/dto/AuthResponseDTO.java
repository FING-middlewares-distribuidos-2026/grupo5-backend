package com.twitter.api.business.logic.dto;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn,
        UsuarioDTO usuario
) {
}
