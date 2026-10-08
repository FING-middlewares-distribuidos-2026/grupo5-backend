package com.twitter.api.business.logic.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

public record CrearPublicacionRequestDTO(
        @Size(max = 500, message = "El texto no puede superar los 500 caracteres.")
        String texto,

        @Valid
        ImagenRequestDTO imagen
) {
}
