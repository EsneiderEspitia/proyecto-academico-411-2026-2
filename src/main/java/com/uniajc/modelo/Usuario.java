package com.uniajc.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un usuario con credenciales seguras (hash SHA-512 o MD5)
 * para acceso y administración del sistema académico.
 * Coincide con la tabla "practica-mvc".usuarios.
 */
public class Usuario {

    private int id;
    private String username;
    private String nombreCompleto;
    private String email;
    private String passwordHash;
    private String algoritmo;
    private String rol;
    private boolean activo;
    private Timestamp createdAt;

    public Usuario() {
        this.algoritmo = "SHA-512";
        this.rol = "ADMIN";
        this.activo = true;
    }

    public Usuario(String username, String nombreCompleto, String email, String passwordHash, String algoritmo, String rol) {
        this.username = username;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.passwordHash = passwordHash;
        this.algoritmo = algoritmo != null ? algoritmo : "SHA-512";
        this.rol = rol != null ? rol : "ADMIN";
        this.activo = true;
    }

    public Usuario(int id, String username, String nombreCompleto, String email,
                   String passwordHash, String algoritmo, String rol, boolean activo, Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.nombreCompleto = nombreCompleto;
        this.email = email;
        this.passwordHash = passwordHash;
        this.algoritmo = algoritmo;
        this.rol = rol;
        this.activo = activo;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public void setAlgoritmo(String algoritmo) {
        this.algoritmo = algoritmo;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", email='" + email + '\'' +
                ", algoritmo='" + algoritmo + '\'' +
                ", rol='" + rol + '\'' +
                ", activo=" + activo +
                '}';
    }
}
