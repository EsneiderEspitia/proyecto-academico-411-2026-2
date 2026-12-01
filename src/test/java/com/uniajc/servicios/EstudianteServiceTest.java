package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.EstudianteDao;
import com.uniajc.modelo.Estudiante;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para EstudianteService (validaciones y flujo CRUD desacoplado de BD).
 */
public class EstudianteServiceTest {

    private FakeEstudianteDao fakeDao;
    private EstudianteService servicio;

    @BeforeEach
    public void setUp() {
        fakeDao = new FakeEstudianteDao();
        servicio = new EstudianteService(fakeDao);
    }

    @Test
    @DisplayName("Debe rechazar estudiante nulo")
    public void testEstudianteNulo() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarEstudiante(null));
    }

    @Test
    @DisplayName("Debe rechazar nombre o apellido vacíos o muy cortos")
    public void testNombreApellidoInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(new Estudiante("", "Pérez", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(new Estudiante("A", "Pérez", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(new Estudiante("Ana", " ", "ana@uniajc.edu.co")));
    }

    @Test
    @DisplayName("Debe rechazar email con formato inválido")
    public void testEmailInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(new Estudiante("Ana", "Pérez", "correo-invalido")));
    }

    @Test
    @DisplayName("Debe rechazar registro con email duplicado")
    public void testEmailDuplicado() {
        servicio.registrarEstudiante(new Estudiante("Ana", "Pérez", "ana@uniajc.edu.co"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(new Estudiante("Anita", "Gómez", "ANA@uniajc.edu.co")));
    }

    @Test
    @DisplayName("Debe permitir registrar, buscar, actualizar y eliminar estudiante")
    public void testCrudCompleto() {
        Estudiante est = new Estudiante("  Carlos ", " Espitia ", "carlos@uniajc.edu.co");
        servicio.registrarEstudiante(est);

        assertEquals(1, est.getId());
        assertEquals("Carlos", est.getNombre());
        assertEquals("Espitia", est.getApellido());
        assertEquals(1, servicio.obtenerTodosLosEstudiantes().size());

        est.setApellido("Martínez");
        servicio.actualizarEstudiante(est);
        assertEquals("Martínez", servicio.buscarEstudiantePorId(1).orElseThrow().getApellido());

        assertTrue(servicio.buscarEstudiantePorEmail("carlos@uniajc.edu.co").isPresent());

        servicio.eliminarEstudiante(1);
        assertTrue(servicio.obtenerTodosLosEstudiantes().isEmpty());
    }

    @Test
    @DisplayName("Debe lanzar excepción al actualizar o eliminar ID inexistente")
    public void testIdInexistente() {
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarEstudiantePorId(0));
        assertThrows(IllegalArgumentException.class, () -> servicio.eliminarEstudiante(99));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.actualizarEstudiante(new Estudiante(99, "Ana", "Pérez", "ana@uniajc.edu.co")));
    }

    private static class FakeEstudianteDao extends EstudianteDao {
        private final Map<Integer, Estudiante> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void guardar(Estudiante estudiante) {
            int id = seq++;
            estudiante.setId(id);
            store.put(id, clonar(estudiante));
        }

        @Override
        public List<Estudiante> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Estudiante> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public Optional<Estudiante> buscarPorEmail(String email) {
            return store.values().stream()
                    .filter(e -> e.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public void actualizar(Estudiante estudiante) {
            store.put(estudiante.getId(), clonar(estudiante));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        private Estudiante clonar(Estudiante e) {
            return new Estudiante(e.getId(), e.getNombre(), e.getApellido(), e.getEmail(), e.getCreatedAt());
        }
    }
}
