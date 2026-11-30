package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.GrupoDao;
import com.uniajc.modelo.Grupo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para GrupoService.
 */
public class GrupoServiceTest {

    private FakeGrupoDao fakeDao;
    private GrupoService servicio;

    @BeforeEach
    public void setUp() {
        fakeDao = new FakeGrupoDao();
        servicio = new GrupoService(fakeDao);
    }

    @Test
    @DisplayName("Debe validar materia, docente, aula y horario del grupo")
    public void testValidacionesGrupo() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(new Grupo(0, 1, "B201", "Lun 6-8pm")));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(new Grupo(1, 0, "B201", "Lun 6-8pm")));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(new Grupo(1, 1, "", "Lun 6-8pm")));
        assertThrows(IllegalArgumentException.class, () -> servicio.registrarGrupo(new Grupo(1, 1, "B201", "Lu")));
    }

    @Test
    @DisplayName("Debe validar existencia de materia y docente cuando la BD responde")
    public void testIntegridadReferenciasGrupo() {
        fakeDao.materiaExistente = false;
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarGrupo(new Grupo(99, 1, "B201", "Lun 6-8pm")));

        fakeDao.materiaExistente = true;
        fakeDao.docenteExistente = false;
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarGrupo(new Grupo(1, 99, "B201", "Lun 6-8pm")));
    }

    @Test
    @DisplayName("Debe ejecutar flujo CRUD completo para grupos")
    public void testCrudGrupo() {
        Grupo grupo = new Grupo(1, 1, "  Sistemas 301 ", " Mar-Jue 18:00-20:00 ");
        servicio.registrarGrupo(grupo);

        assertEquals(1, grupo.getId());
        assertEquals("Sistemas 301", grupo.getAula());
        assertEquals("Mar-Jue 18:00-20:00", grupo.getHorario());

        grupo.setAula("Lab 102");
        servicio.actualizarGrupo(grupo);
        assertEquals("Lab 102", servicio.buscarGrupoPorId(1).orElseThrow().getAula());

        servicio.eliminarGrupo(1);
        assertTrue(servicio.obtenerTodosLosGrupos().isEmpty());
    }

    private static class FakeGrupoDao extends GrupoDao {
        private final Map<Integer, Grupo> store = new LinkedHashMap<>();
        private int seq = 1;
        boolean materiaExistente = true;
        boolean docenteExistente = true;

        @Override
        public void guardar(Grupo grupo) {
            int id = seq++;
            grupo.setId(id);
            store.put(id, clonar(grupo));
        }

        @Override
        public List<Grupo> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Grupo> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public void actualizar(Grupo grupo) {
            store.put(grupo.getId(), clonar(grupo));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        @Override
        public boolean existeMateria(int idMateria) {
            return materiaExistente;
        }

        @Override
        public boolean existeDocente(int idDocente) {
            return docenteExistente;
        }

        private Grupo clonar(Grupo g) {
            return new Grupo(g.getId(), g.getIdMateria(), g.getIdDocente(), g.getAula(), g.getHorario(), g.getCreatedAt());
        }
    }
}
