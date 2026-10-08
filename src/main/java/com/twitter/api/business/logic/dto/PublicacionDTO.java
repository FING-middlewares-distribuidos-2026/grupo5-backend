package com.twitter.api.business.logic.dto;

import java.time.LocalDateTime;

public class PublicacionDTO extends BaseDTO {

    private final String texto;
    private final LocalDateTime creado;
    private final UsuarioDTO usuario;
    private final ImagenDTO imagen;

    public PublicacionDTO(String id, boolean eliminado, String texto, LocalDateTime creado,
                          UsuarioDTO usuario, ImagenDTO imagen) {
        super(id, eliminado);
        this.texto = texto;
        this.creado = creado;
        this.usuario = usuario;
        this.imagen = imagen;
    }

    public boolean isActivo() {
        return !eliminado;
    }

    public String getTexto() {
        return texto;
    }

    public LocalDateTime getCreado() {
        return creado;
    }

    public UsuarioDTO getUsuario() {
        return usuario;
    }

    public ImagenDTO getImagen() {
        return imagen;
    }
}
