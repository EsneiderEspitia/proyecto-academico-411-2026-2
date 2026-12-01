package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.InscripcionDao;
import com.uniajc.modelo.Inscripcion;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para las reglas de negocio y validaciones de InscripcionService.
 * Se ejecutan de forma aislada sin requerir conexión a base de datos.
 */
public class InscripcionServiceTest {

    private InscripcionService servicio;

    @BeforeEach
    public void setUp() {
        servicio = new InscripcionService(null);
    }

    @Test
    @DisplayName("Debe lanzar excepción si la inscripción es nula")
    public void testInscripcionNula() {
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.validarInscripcion(null, false);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción si el ID del estudiante es menor o igual a 0")
    public void testEstudianteInvalido() {
        Inscripcion inscripcion = new Inscripcion(0, 1);
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.validarInscripcion(inscripcion, false);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción si el ID del grupo es menor o igual a 0")
    public void testGrupoInvalido() {
        Inscripcion inscripcion = new Inscripcion(1, 0);
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.validarInscripcion(inscripcion, false);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción si la nota es mayor a 5.0")
    public void testNotaSuperiorA5() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(5.1);
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.validarInscripcion(inscripcion, false);
        });
    }

    @Test
    @DisplayName("Debe lanzar excepción si la nota es menor a 0.0")
    public void testNotaMenorA0() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(-0.5);
        assertThrows(IllegalArgumentException.class, () -> {
            servicio.validarInscripcion(inscripcion, false);
        });
    }

    @Test
    @DisplayName("Debe calcular automáticamente estado APROBADO si nota >= 3.0")
    public void testCalculoAutomaticoAprobado() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(3.5);
        inscripcion.setStatus("ACTIVO");

        assertDoesNotThrow(() -> {
            servicio.validarInscripcion(inscripcion, true);
        });

        assertEquals("APROBADO", inscripcion.getStatus(), "La nota de 3.5 debe asignar automáticamente el estado APROBADO.");
    }

    @Test
    @DisplayName("Debe calcular automáticamente estado REPROBADO si nota < 3.0")
    public void testCalculoAutomaticoReprobado() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(2.8);
        inscripcion.setStatus("ACTIVO");

        assertDoesNotThrow(() -> {
            servicio.validarInscripcion(inscripcion, true);
        });

        assertEquals("REPROBADO", inscripcion.getStatus(), "La nota de 2.8 debe asignar automáticamente el estado REPROBADO.");
    }

    @Test
    @DisplayName("Debe asignar ACTIVO por defecto si no tiene calificación asignada")
    public void testEstadoPorDefectoSinNota() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(null);
        inscripcion.setStatus("");

        assertDoesNotThrow(() -> {
            servicio.validarInscripcion(inscripcion, true);
        });

        assertEquals("ACTIVO", inscripcion.getStatus());
    }

    @Test
    @DisplayName("Debe preservar estado CANCELADO incluso si tiene nota asignada")
    public void testPreservarEstadoCancelado() {
        Inscripcion inscripcion = new Inscripcion(1, 1);
        inscripcion.setFinalGrade(4.0);
        inscripcion.setStatus("CANCELADO");

        assertDoesNotThrow(() -> {
            servicio.validarInscripcion(inscripcion, true);
        });

        assertEquals("CANCELADO", inscripcion.getStatus());
    }

    @Test
    @DisplayName("Debe validar límites exactos de nota (0.0, 3.0 y 5.0) y rechazar estado no permitido")
    public void testLimitesNotaYEstado() {
        Inscripcion insBordeAprobado = new Inscripcion(1, 1);
        insBordeAprobado.setFinalGrade(3.0);
        servicio.validarInscripcion(insBordeAprobado, false);
        assertEquals("APROBADO", insBordeAprobado.getStatus());

        Inscripcion insBordeCero = new Inscripcion(1, 1);
        insBordeCero.setFinalGrade(0.0);
        servicio.validarInscripcion(insBordeCero, false);
        assertEquals("REPROBADO", insBordeCero.getStatus());

        Inscripcion insEstadoInvalido = new Inscripcion(1, 1);
        insEstadoInvalido.setStatus("SUSPENDIDO");
        assertThrows(IllegalArgumentException.class, () -> servicio.validarInscripcion(insEstadoInvalido, false));
    }

    @Test
    @DisplayName("Debe rechazar matrícula duplicada de mismo estudiante en mismo grupo")
    public void testDuplicidadInscripcion() {
        InscripcionService servicioConDao = new InscripcionService(new FakeInscripcionDao());
        servicioConDao.registrarInscripcion(new Inscripcion(10, 20));

        assertThrows(IllegalArgumentException.class,
                () -> servicioConDao.registrarInscripcion(new Inscripcion(10, 20)));
    }

    @Test
    @DisplayName("Debe permitir flujo CRUD completo con DAO simulado")
    public void testCrudInscripcion() {
        InscripcionService servicioConDao = new InscripcionService(new FakeInscripcionDao());
        Inscripcion ins = new Inscripcion(1, 2);
        servicioConDao.registrarInscripcion(ins);
        assertEquals(1, ins.getId());

        ins.setFinalGrade(4.5);
        servicioConDao.actualizarInscripcion(ins);
        assertEquals("APROBADO", servicioConDao.buscarInscripcionPorId(1).orElseThrow().getStatus());

        servicioConDao.eliminarInscripcion(1);
        assertTrue(servicioConDao.obtenerTodasLasInscripciones().isEmpty());
    }

    @Test
    @DisplayName("Debe validar y delegar calificación rápida mediante procedimiento almacenado")
    public void testCalificarConProcedimiento() {
        FakeInscripcionDao fakeDao = new FakeInscripcionDao();
        InscripcionService servicioConDao = new InscripcionService(fakeDao);
        Inscripcion ins = new Inscripcion(1, 2);
        servicioConDao.registrarInscripcion(ins);

        assertThrows(IllegalArgumentException.class, () -> servicioConDao.calificarInscripcion(0, 4.0));
        assertThrows(IllegalArgumentException.class, () -> servicioConDao.calificarInscripcion(1, 5.5));

        servicioConDao.calificarInscripcion(1, 4.3);
        Inscripcion actualizada = servicioConDao.buscarInscripcionPorId(1).orElseThrow();
        assertEquals(4.3, actualizada.getFinalGrade());
        assertEquals("APROBADO", actualizada.getStatus());
    }

    private static class FakeInscripcionDao extends InscripcionDao {
        private final Map<Integer, Inscripcion> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void guardar(Inscripcion inscripcion) {
            int id = seq++;
            inscripcion.setId(id);
            store.put(id, clonar(inscripcion));
        }

        @Override
        public List<Inscripcion> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Inscripcion> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public Optional<Inscripcion> buscarPorEstudianteYGrupo(int idEstudiante, int idGrupo) {
            return store.values().stream()
                    .filter(i -> i.getIdEstudiante() == idEstudiante && i.getIdGrupo() == idGrupo)
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public void actualizar(Inscripcion inscripcion) {
            store.put(inscripcion.getId(), clonar(inscripcion));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        @Override
        public void calificarConProcedimiento(int idInscripcion, double notaFinal) {
            Inscripcion ins = store.get(idInscripcion);
            if (ins != null) {
                ins.setFinalGrade(notaFinal);
                ins.setStatus(notaFinal >= 3.0 ? "APROBADO" : "REPROBADO");
            }
        }

        private Inscripcion clonar(Inscripcion i) {
            return new Inscripcion(i.getId(), i.getIdEstudiante(), i.getIdGrupo(),
                    i.getFinalGrade(), i.getStatus(), i.getCreatedAt());
        }
    }
}
