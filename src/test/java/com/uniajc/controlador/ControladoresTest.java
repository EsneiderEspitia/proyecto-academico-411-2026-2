package com.uniajc.controlador;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.modelo.Materia;
import com.uniajc.modelo.Usuario;
import com.uniajc.servicios.DocenteService;
import com.uniajc.servicios.EstudianteService;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionService;
import com.uniajc.servicios.MateriaService;
import com.uniajc.servicios.UsuarioService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pruebas unitarias para los controladores MVC y sus filtros de búsqueda.
 */
public class ControladoresTest {

    @Test
    @DisplayName("Todos los controladores deben rechazar servicios nulos")
    public void testRechazaServicioNulo() {
        assertThrows(IllegalArgumentException.class, () -> new ControladorEstudiante(null));
        assertThrows(IllegalArgumentException.class, () -> new ControladorDocente(null));
        assertThrows(IllegalArgumentException.class, () -> new ControladorMateria(null));
        assertThrows(IllegalArgumentException.class, () -> new DocenteController(null));
        assertThrows(IllegalArgumentException.class, () -> new MateriaController(null));
        assertThrows(IllegalArgumentException.class, () -> new ControladorGrupo(null));
        assertThrows(IllegalArgumentException.class, () -> new ControladorInscripcion(null));
        assertThrows(IllegalArgumentException.class, () -> new ControladorUsuario(null));
    }

    @Test
    @DisplayName("ControladorEstudiante filtra correctamente por nombre, apellido y email")
    public void testFiltrarEstudiantes() {
        EstudianteService service = new EstudianteService(null) {
            @Override
            public List<Estudiante> obtenerTodosLosEstudiantes() {
                return List.of(
                        new Estudiante(1, "Ana", "Gómez", "ana@uniajc.edu.co"),
                        new Estudiante(2, "Luis", "Torres", "luis@uniajc.edu.co")
                );
            }
        };
        ControladorEstudiante ctrl = new ControladorEstudiante(service);
        assertEquals(2, ctrl.filtrarEstudiantes("").size());
        assertEquals(1, ctrl.filtrarEstudiantes("gómez").size());
        assertEquals(1, ctrl.filtrarEstudiantes("luis@").size());
    }

    @Test
    @DisplayName("ControladorDocente filtra por nombre y especialidad")
    public void testFiltrarDocentes() {
        DocenteService service = new DocenteService(null) {
            @Override
            public List<Docente> obtenerTodosLosDocentes() {
                return List.of(
                        new Docente(1, "Gabriel Pérez", "Ingeniería de Software", "gp@uniajc.edu.co"),
                        new Docente(2, "Marta Ruiz", "Bases de Datos", "mr@uniajc.edu.co")
                );
            }
        };
        ControladorDocente ctrl = new ControladorDocente(service);
        assertEquals(1, ctrl.filtrarDocentes("bases").size());
        assertEquals(1, ctrl.filtrarDocentes("gabriel").size());
    }

    @Test
    @DisplayName("ControladorMateria filtra por nombre y créditos")
    public void testFiltrarMaterias() {
        MateriaService service = new MateriaService(null) {
            @Override
            public List<Materia> obtenerTodasLasMaterias() {
                return List.of(
                        new Materia(1, "Programación II", 4),
                        new Materia(2, "Cálculo Integral", 3)
                );
            }
        };
        ControladorMateria ctrl = new ControladorMateria(service);
        assertEquals(1, ctrl.filtrarMaterias("programación").size());
        assertEquals(1, ctrl.filtrarMaterias("3").size());
    }

    @Test
    @DisplayName("ControladorGrupo filtra por materia, docente, aula y horario")
    public void testFiltrarGrupos() {
        Grupo g1 = new Grupo(1, 1, 1, "B204", "Lun-Mie 18:00");
        g1.setNombreMateria("Programación II");
        g1.setNombreDocente("Gabriel Pérez");

        Grupo g2 = new Grupo(2, 2, 2, "Lab 101", "Sab 08:00");
        g2.setNombreMateria("Bases de Datos II");
        g2.setNombreDocente("Marta Ruiz");

        GrupoService service = new GrupoService(null) {
            @Override
            public List<Grupo> obtenerTodosLosGrupos() {
                return List.of(g1, g2);
            }
        };
        ControladorGrupo ctrl = new ControladorGrupo(service);
        assertEquals(1, ctrl.filtrarGrupos("b204").size());
        assertEquals(1, ctrl.filtrarGrupos("marta").size());
    }

    @Test
    @DisplayName("ControladorInscripcion filtra por estudiante, grupo y estado")
    public void testFiltrarInscripciones() {
        Inscripcion i1 = new Inscripcion(1, 1, 1, 4.2, "APROBADO");
        i1.setNombreEstudiante("Ana Gómez");
        i1.setDetalleGrupo("Programación II - B204");

        Inscripcion i2 = new Inscripcion(2, 2, 1, 2.0, "REPROBADO");
        i2.setNombreEstudiante("Luis Torres");
        i2.setDetalleGrupo("Programación II - B204");

        InscripcionService service = new InscripcionService(null) {
            @Override
            public List<Inscripcion> obtenerTodasLasInscripciones() {
                return List.of(i1, i2);
            }
        };
        ControladorInscripcion ctrl = new ControladorInscripcion(service);
        assertEquals(1, ctrl.filtrarInscripciones("aprobado").size());
        assertEquals(1, ctrl.filtrarInscripciones("luis").size());
    }

    @Test
    @DisplayName("ControladorUsuario filtra por username, rol y algoritmo")
    public void testFiltrarUsuarios() {
        Usuario u1 = new Usuario("admin", "Admin UNIAJC", "admin@uniajc.edu.co", "hash1", "SHA-512", "ADMIN");
        Usuario u2 = new Usuario("doc1", "Docente Prueba", "doc1@uniajc.edu.co", "hash2", "MD5", "DOCENTE");

        UsuarioService service = new UsuarioService(null) {
            @Override
            public List<Usuario> obtenerTodosLosUsuarios() {
                return List.of(u1, u2);
            }
        };
        ControladorUsuario ctrl = new ControladorUsuario(service);
        assertEquals(1, ctrl.filtrarUsuarios("sha-512").size());
        assertEquals(1, ctrl.filtrarUsuarios("docente").size());
    }

    @Test
    @DisplayName("DocenteController y MateriaController delegan operaciones correctamente")
    public void testDocenteYMateriaController() {
        DocenteService docenteService = new DocenteService(null) {
            @Override
            public List<Docente> obtenerTodos() {
                return List.of(new Docente(1, "Roberto Silva", "MVC", "rsilva@uniajc.edu.co"));
            }
        };
        MateriaService materiaService = new MateriaService(null) {
            @Override
            public List<Materia> obtenerTodas() {
                return List.of(new Materia(1, "Programación II", 4));
            }
        };

        DocenteController docenteController = new DocenteController(docenteService);
        MateriaController materiaController = new MateriaController(materiaService);

        assertEquals(1, docenteController.obtenerTodos().size());
        assertEquals(1, materiaController.obtenerTodas().size());
    }
}
