package com.twitter.api.business.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "imagenes")
public class Imagen extends BaseEntity {

    @Column(name = "ref_s3", length = 1024, nullable = false, unique = true)
    private String refS3;

    @Column(name = "content_type", length = 100, nullable = false)
    private String contentType;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creado;

    protected Imagen() {
    }

    public Imagen(String refS3, String contentType) {
        this.refS3 = refS3.trim();
        this.contentType = contentType.trim().toLowerCase();
    }

    @PrePersist
    void completarDatos() {
        if (creado == null) {
            creado = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public String getRefS3() {
        return refS3;
    }

    public void setRefS3(String refS3) {
        this.refS3 = refS3;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public void setCreado(LocalDateTime creado) {
        this.creado = creado;
    }
}
