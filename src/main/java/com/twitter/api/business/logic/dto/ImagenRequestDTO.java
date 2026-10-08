package com.twitter.api.business.logic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ImagenRequestDTO(
        @NotBlank(message = "La referencia S3 es obligatoria.")
        @Size(max = 1024, message = "La referencia S3 no puede superar los 1024 caracteres.")
        String refS3,

        @NotBlank(message = "El content type es obligatorio.")
        @Size(max = 100, message = "El content type no puede superar los 100 caracteres.")
        String contentType
) {
}
