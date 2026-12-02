package com.uniajc.modelo;

import java.sql.Timestamp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para las 6 entidades del paquete com.uniajc.modelo:
 * Usuario, Estudiante, Docente, Materia, Grupo e Inscripcion.
 */
public class ModeloEntidadesTest {

    @Test
    @DisplayName("Usuario debe inicializar valores por defecto y respetar todos sus atributos")
    public void testUsuario() {
        Usuario porDefecto = new Usuario();
        assertEquals("SHA-512", porDefecto.getAlgoritmo());
        assertEquals("ADMIN", porDefecto.getRol());
        assertTrue(porDefecto.isActivo());

        Usuario conNulos = new Usuario("kgarcia", "Kevin Garcia", "kgarcia@uniajc.edu.co", "hash123", null, null);
        assertEquals("SHA-512", conNulos.getAlgoritmo());
        assertEquals("ADMIN", conNulos.getRol());
        assertTrue(conNulos.isActivo());

        Timestamp fecha = Timestamp.valueOf("2026-11-30 10:00:00");
        Usuario completo = new Usuario(1, "admin", "Administrador", "admin@uniajc.edu.co",
                "hash512", "MD5", "DOCENTE", false, fecha);
        assertEquals(1, completo.getId());
        assertEquals("admin", completo.getUsername());
        assertEquals("Administrador", completo.getNombreCompleto());
        assertEquals("admin@uniajc.edu.co", completo.getEmail());
        assertEquals("hash512", completo.getPasswordHash());
        assertEquals("MD5", completo.getAlgoritmo());
        assertEquals("DOCENTE", completo.getRol());
        assertFalse(completo.isActivo());
        assertEquals(fecha, completo.getCreatedAt());

        completo.setId(9);
        completo.setUsername("nuevo");
        completo.setNombreCompleto("Nuevo Usuario");
        completo.setEmail("nuevo@uniajc.edu.co");
        completo.setPasswordHash("nuevoHash");
        completo.setAlgoritmo("SHA-512");
        completo.setRol("ESTUDIANTE");
        completo.setActivo(true);
        assertEquals(9, completo.getId());
        assertEquals("ESTUDIANTE", completo.getRol());
        assertTrue(completo.isActivo());
        assertTrue(completo.toString().contains("nuevo"));
    }

    @Test
    @DisplayName("Estudiante debe sincronizar alias de ID y construir el nombre completo")
    public void testEstudiante() {
        Estudiante est = new Estudiante("Ana", "Gómez", "ana@uniajc.edu.co");
        assertEquals("Ana Gómez", est.getNombreCompleto());

        est.setIdEstudiante(15);
        assertEquals(15, est.getId());
        assertEquals(15, est.getIdEstudiante());

        Estudiante soloNombre = new Estudiante();
        soloNombre.setNombre("Carlos");
        assertEquals("Carlos", soloNombre.getNombreCompleto());

        Timestamp fecha = Timestamp.valueOf("2026-11-30 11:00:00");
        Estudiante completo = new Estudiante(2, "Luis", "Torres", "luis@uniajc.edu.co", fecha);
        assertEquals(2, completo.getId());
        assertEquals("Luis Torres", completo.getNombreCompleto());
        assertEquals(fecha, completo.getCreatedAt());
        assertTrue(completo.toString().contains("luis@uniajc.edu.co"));
    }

    @Test
    @DisplayName("Docente debe sincronizar alias de ID y conservar especialidad y correo")
    public void testDocente() {
        Timestamp fecha = Timestamp.valueOf("2026-11-30 12:00:00");
        Docente docente = new Docente(4, "Gabriel Pérez", "Ingeniería de Software", "gperez@uniajc.edu.co", fecha);
        assertEquals(4, docente.getId());
        assertEquals(4, docente.getIdDocente());
        assertEquals("Gabriel Pérez", docente.getNombre());
        assertEquals("Ingeniería de Software", docente.getEspecialidad());
        assertEquals("gperez@uniajc.edu.co", docente.getEmail());
        assertEquals(fecha, docente.getCreatedAt());

        docente.setIdDocente(8);
        assertEquals(8, docente.getId());
        assertTrue(docente.toString().contains("Ingeniería de Software"));
    }

    @Test
    @DisplayName("Materia debe sincronizar alias de ID y nombre")
    public void testMateria() {
        Materia materia = new Materia();
        materia.setIdMateria(3);
        materia.setNombreMateria("Bases de Datos II");
        materia.setCreditos(4);

        assertEquals(3, materia.getId());
        assertEquals(3, materia.getIdMateria());
        assertEquals("Bases de Datos II", materia.getNombre());
        assertEquals("Bases de Datos II", materia.getNombreMateria());
        assertEquals(4, materia.getCreditos());
        assertTrue(materia.toString().contains("Bases de Datos II"));
    }

    @Test
    @DisplayName("Grupo debe manejar alias en español/inglés y campos informativos de JOIN")
    public void testGrupo() {
        Grupo grupo = new Grupo(10, 20, "Aula 202", "Martes 10:00 - 12:00");
        grupo.setIdGrupo(7);
        grupo.setNombreMateria("Programación II");
        grupo.setNombreDocente("Gabriel Pérez");

        assertEquals(7, grupo.getId());
        assertEquals(7, grupo.getIdGrupo());
        assertEquals(10, grupo.getIdMateria());
        assertEquals(20, grupo.getIdDocente());
        assertEquals("Aula 202", grupo.getAula());
        assertEquals("Aula 202", grupo.getClassroom());
        assertEquals("Martes 10:00 - 12:00", grupo.getHorario());
        assertEquals("Martes 10:00 - 12:00", grupo.getSchedule());
        assertEquals("Programación II", grupo.getNombreMateria());
        assertEquals("Gabriel Pérez", grupo.getNombreDocente());

        grupo.setClassroom("Lab 101");
        grupo.setSchedule("Jueves 18:00 - 20:00");
        assertEquals("Lab 101", grupo.getAula());
        assertEquals("Jueves 18:00 - 20:00", grupo.getHorario());
        assertTrue(grupo.toString().contains("Lab 101"));
    }

    @Test
    @DisplayName("Inscripcion debe iniciar en estado ACTIVO y soportar nota nula o decimal")
    public void testInscripcion() {
        Inscripcion nueva = new Inscripcion(5, 12);
        assertEquals(5, nueva.getIdEstudiante());
        assertEquals(12, nueva.getIdGrupo());
        assertEquals("ACTIVO", nueva.getStatus());
        assertNull(nueva.getFinalGrade());

        Timestamp fecha = Timestamp.valueOf("2026-11-30 14:30:00");
        Inscripcion calificada = new Inscripcion(1, 5, 12, 4.5, "APROBADO", fecha);
        calificada.setNombreEstudiante("Ana Gómez");
        calificada.setDetalleGrupo("Programación II - Aula 202");

        assertEquals(1, calificada.getId());
        assertEquals(4.5, calificada.getFinalGrade());
        assertEquals("APROBADO", calificada.getStatus());
        assertEquals(fecha, calificada.getCreatedAt());
        assertEquals("Ana Gómez", calificada.getNombreEstudiante());
        assertEquals("Programación II - Aula 202", calificada.getDetalleGrupo());
        assertTrue(calificada.toString().contains("APROBADO"));
    }
}
