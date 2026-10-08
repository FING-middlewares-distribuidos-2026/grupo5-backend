package com.twitter.api.business.logic.dto;

public class UsuarioDTO extends BaseDTO {

    private final String nombre;
    private final String email;

    public UsuarioDTO(String id, boolean eliminado, String nombre, String email) {
        super(id, eliminado);
        this.nombre = nombre;
        this.email = email;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEmail() {
        return email;
    }
}
