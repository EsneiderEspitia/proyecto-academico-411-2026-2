package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para MateriaService.
 */
public class MateriaServiceTest {

    private MateriaService servicio;

    @BeforeEach
    public void setUp() {
        servicio = new MateriaService(new FakeMateriaDao());
    }

    @Test
    @DisplayName("Debe validar nombre y rango de créditos (1 a 10)")
    public void testValidacionesMateria() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(new Materia("", 3)));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(new Materia("Programación II", 0)));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarMateria(new Materia("Programación II", 11)));

        assertDoesNotThrow(() -> servicio.validarMateria(new Materia("Cálculo", 1), false));
        assertDoesNotThrow(() -> servicio.validarMateria(new Materia("Proyecto Integrador", 10), false));
    }

    @Test
    @DisplayName("Debe rechazar materia duplicada sin importar mayúsculas")
    public void testMateriaDuplicada() {
        servicio.registrarMateria(new Materia("Bases de Datos II", 4));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarMateria(new Materia("bases de datos ii", 3)));
    }

    @Test
    @DisplayName("Debe ejecutar flujo CRUD completo para materias")
    public void testCrudMateria() {
        Materia materia = new Materia("Programación II", 4);
        servicio.registrarMateria(materia);
        assertEquals(1, materia.getId());

        materia.setCreditos(5);
        servicio.actualizarMateria(materia);
        assertEquals(5, servicio.buscarMateriaPorId(1).orElseThrow().getCreditos());

        servicio.eliminarMateria(1);
        assertTrue(servicio.obtenerTodasLasMaterias().isEmpty());

        Materia otra = new Materia("Bases de Datos II", 3);
        servicio.registrar(otra);
        assertEquals(1, servicio.obtenerTodas().size());
        assertTrue(servicio.buscarPorId(otra.getId()).isPresent());
        otra.setCreditos(4);
        servicio.actualizar(otra);
        assertEquals(4, servicio.buscarPorId(otra.getId()).orElseThrow().getCreditos());
        servicio.eliminar(otra.getId());
        assertTrue(servicio.obtenerTodas().isEmpty());
    }

    private static class FakeMateriaDao extends MateriaDao {
        private final Map<Integer, Materia> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void guardar(Materia materia) {
            int id = seq++;
            materia.setId(id);
            store.put(id, clonar(materia));
        }

        @Override
        public List<Materia> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Materia> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public Optional<Materia> buscarPorNombre(String nombre) {
            return store.values().stream()
                    .filter(m -> m.getNombre().equalsIgnoreCase(nombre))
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public void actualizar(Materia materia) {
            store.put(materia.getId(), clonar(materia));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        private Materia clonar(Materia m) {
            return new Materia(m.getId(), m.getNombre(), m.getCreditos(), m.getCreatedAt());
        }
    }
}
