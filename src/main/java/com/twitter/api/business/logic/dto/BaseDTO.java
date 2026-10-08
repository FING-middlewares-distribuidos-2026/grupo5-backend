package com.twitter.api.business.logic.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.Serializable;

public abstract class BaseDTO implements Serializable {

    protected String id;
    protected boolean eliminado;

    protected BaseDTO(String id, boolean eliminado) {
        this.id = id;
        this.eliminado = eliminado;
    }

    public String getId() {
        return id;
    }

    @JsonIgnore
    public boolean isEliminado() {
        return eliminado;
    }
}
