package com.twitter.api.business.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "publicaciones")
public class Publicacion extends BaseEntity {

    @Column(length = 500)
    private String texto;

    @Column(nullable = false, updatable = false)
    private LocalDateTime creado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "imagen_id", unique = true)
    private Imagen imagen;

    protected Publicacion() {
    }

    public Publicacion(String texto, Usuario usuario, Imagen imagen) {
        this.texto = texto == null ? null : texto.trim();
        this.usuario = usuario;
        this.imagen = imagen;
    }

    @PrePersist
    void completarDatos() {
        if (creado == null) {
            creado = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public boolean isActivo() {
        return !eliminado;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public void setCreado(LocalDateTime creado) {
        this.creado = creado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Imagen getImagen() {
        return imagen;
    }

    public void setImagen(Imagen imagen) {
        this.imagen = imagen;
    }
}
