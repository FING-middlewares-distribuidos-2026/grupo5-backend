package com.twitter.api.business.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.Locale;

@Entity
@Table(name = "usuarios")
public class Usuario extends BaseEntity {

    @Column(length = 50, nullable = false)
    private String nombre;

    @Column(length = 254, nullable = false, unique = true)
    private String email;

    @Column(length = 100, nullable = false)
    private String password;

    protected Usuario() {
    }

    public Usuario(String nombre, String email, String password) {
        this.nombre = nombre.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
