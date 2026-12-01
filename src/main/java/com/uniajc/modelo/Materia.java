package com.uniajc.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa una materia o asignatura académica.
 * Coincide con la tabla "practica-mvc".materias.
 */
public class Materia {
    private int id;
    private String nombre;
    private int creditos;
    private Timestamp createdAt;

    public Materia() {
    }

    public Materia(String nombre, int creditos) {
        this.nombre = nombre;
        this.creditos = creditos;
    }

    public Materia(int id, String nombre, int creditos) {
        this.id = id;
        this.nombre = nombre;
        this.creditos = creditos;
    }

    public Materia(int id, String nombre, int creditos, Timestamp createdAt) {
        this.id = id;
        this.nombre = nombre;
        this.creditos = creditos;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdMateria() {
        return id;
    }

    public void setIdMateria(int idMateria) {
        this.id = idMateria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNombreMateria() {
        return nombre;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombre = nombreMateria;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Materia{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", creditos=" + creditos +
                ", createdAt=" + createdAt +
                '}';
    }
}
