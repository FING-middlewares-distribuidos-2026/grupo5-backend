package com.twitter.api.business.logic.dto;

import java.time.LocalDateTime;

public class ImagenDTO extends BaseDTO {

    private final String refS3;
    private final String contentType;
    private final LocalDateTime creado;

    public ImagenDTO(String id, boolean eliminado, String refS3, String contentType, LocalDateTime creado) {
        super(id, eliminado);
        this.refS3 = refS3;
        this.contentType = contentType;
        this.creado = creado;
    }

    public String getRefS3() {
        return refS3;
    }

    public String getContentType() {
        return contentType;
    }

    public LocalDateTime getCreado() {
        return creado;
    }
}
