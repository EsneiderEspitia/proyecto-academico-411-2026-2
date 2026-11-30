package com.uniajc.modelo;

import java.sql.Timestamp;

/**
 * Entidad que representa un grupo académico ofertado (materia + docente + aula + horario).
 * Coincide con la tabla "practica-mvc".grupos.
 */
public class Grupo {

    private int id;
    private int idMateria;
    private int idDocente;
    private String aula;
    private String horario;
    private Timestamp createdAt;

    // Atributos informativos de JOIN para visualización en vistas y tablas
    private String nombreMateria;
    private String nombreDocente;

    public Grupo() {
    }

    public Grupo(int idMateria, int idDocente, String aula, String horario) {
        this.idMateria = idMateria;
        this.idDocente = idDocente;
        this.aula = aula;
        this.horario = horario;
    }

    public Grupo(int id, int idMateria, int idDocente, String aula, String horario) {
        this.id = id;
        this.idMateria = idMateria;
        this.idDocente = idDocente;
        this.aula = aula;
        this.horario = horario;
    }

    public Grupo(int id, int idMateria, int idDocente, String aula, String horario, Timestamp createdAt) {
        this.id = id;
        this.idMateria = idMateria;
        this.idDocente = idDocente;
        this.aula = aula;
        this.horario = horario;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdGrupo() {
        return id;
    }

    public void setIdGrupo(int idGrupo) {
        this.id = idGrupo;
    }

    public int getIdMateria() {
        return idMateria;
    }

    public void setIdMateria(int idMateria) {
        this.idMateria = idMateria;
    }

    public int getIdDocente() {
        return idDocente;
    }

    public void setIdDocente(int idDocente) {
        this.idDocente = idDocente;
    }

    public String getAula() {
        return aula;
    }

    public void setAula(String aula) {
        this.aula = aula;
    }

    public String getClassroom() {
        return aula;
    }

    public void setClassroom(String classroom) {
        this.aula = classroom;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getSchedule() {
        return horario;
    }

    public void setSchedule(String schedule) {
        this.horario = schedule;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getNombreMateria() {
        return nombreMateria;
    }

    public void setNombreMateria(String nombreMateria) {
        this.nombreMateria = nombreMateria;
    }

    public String getNombreDocente() {
        return nombreDocente;
    }

    public void setNombreDocente(String nombreDocente) {
        this.nombreDocente = nombreDocente;
    }

    @Override
    public String toString() {
        return "Grupo{" +
                "id=" + id +
                ", idMateria=" + idMateria +
                ", idDocente=" + idDocente +
                ", aula='" + aula + '\'' +
                ", horario='" + horario + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
