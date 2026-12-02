package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para DocenteService.
 */
public class DocenteServiceTest {

    private DocenteService servicio;

    @BeforeEach
    public void setUp() {
        servicio = new DocenteService(new FakeDocenteDao());
    }

    @Test
    @DisplayName("Debe validar campos obligatorios y formato de email del docente")
    public void testValidacionesDocente() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarDocente(null));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarDocente(new Docente("", "Ingeniería", "doc@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarDocente(new Docente("Gabriel", " ", "doc@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarDocente(new Docente("Gabriel", "Software", "mal_email")));
    }

    @Test
    @DisplayName("Debe rechazar docente con email duplicado")
    public void testEmailDuplicadoDocente() {
        servicio.registrarDocente(new Docente("Gabriel Pérez", "Ingeniería de Software", "gperez@uniajc.edu.co"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarDocente(new Docente("Otro", "Redes", "GPEREZ@uniajc.edu.co")));
    }

    @Test
    @DisplayName("Debe ejecutar flujo CRUD completo para docentes")
    public void testCrudDocente() {
        Docente docente = new Docente("Laura Gómez", "Bases de Datos", "laura@uniajc.edu.co");
        servicio.registrarDocente(docente);
        assertEquals(1, docente.getId());

        docente.setEspecialidad("Arquitectura de Datos");
        servicio.actualizarDocente(docente);
        assertEquals("Arquitectura de Datos", servicio.buscarDocentePorId(1).orElseThrow().getEspecialidad());
        assertTrue(servicio.buscarDocentePorEmail("laura@uniajc.edu.co").isPresent());

        servicio.eliminarDocente(1);
        assertTrue(servicio.obtenerTodosLosDocentes().isEmpty());

        Docente otro = new Docente("Carlos Ruiz", "Arquitectura", "cruiz@uniajc.edu.co");
        servicio.registrar(otro);
        assertEquals(1, servicio.obtenerTodos().size());
        assertTrue(servicio.buscarPorId(otro.getId()).isPresent());
        otro.setEspecialidad("Microservicios");
        servicio.actualizar(otro);
        assertEquals("Microservicios", servicio.buscarPorId(otro.getId()).orElseThrow().getEspecialidad());
        servicio.eliminar(otro.getId());
        assertTrue(servicio.obtenerTodos().isEmpty());
    }

    private static class FakeDocenteDao extends DocenteDao {
        private final Map<Integer, Docente> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void guardar(Docente docente) {
            int id = seq++;
            docente.setId(id);
            store.put(id, clonar(docente));
        }

        @Override
        public List<Docente> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Docente> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public Optional<Docente> buscarPorEmail(String email) {
            return store.values().stream()
                    .filter(d -> d.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public void actualizar(Docente docente) {
            store.put(docente.getId(), clonar(docente));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        private Docente clonar(Docente d) {
            return new Docente(d.getId(), d.getNombre(), d.getEspecialidad(), d.getEmail(), d.getCreatedAt());
        }
    }
}
