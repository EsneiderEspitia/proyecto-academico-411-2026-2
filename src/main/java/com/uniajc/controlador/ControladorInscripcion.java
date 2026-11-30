package com.uniajc.controlador;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Inscripcion;
import com.uniajc.servicios.InscripcionService;

/**
 * Controlador MVC encargado de orquestar las operaciones de Inscripciones y Calificaciones
 * entre las vistas (Swing / Consola) y InscripcionService.
 */
public class ControladorInscripcion {

    private final InscripcionService inscripcionService;

    public ControladorInscripcion() {
        this.inscripcionService = new InscripcionService();
    }

    public ControladorInscripcion(InscripcionService inscripcionService) {
        if (inscripcionService == null) {
            throw new IllegalArgumentException("El servicio de inscripciones no puede ser nulo.");
        }
        this.inscripcionService = inscripcionService;
    }

    public void registrarInscripcion(Inscripcion inscripcion) {
        inscripcionService.registrarInscripcion(inscripcion);
    }

    public List<Inscripcion> listarInscripciones() {
        return inscripcionService.obtenerTodasLasInscripciones();
    }

    public List<Inscripcion> filtrarInscripciones(String criterio) {
        List<Inscripcion> todas = listarInscripciones();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todas;
        }
        String filtro = criterio.trim().toLowerCase();
        return todas.stream()
                .filter(ins -> String.valueOf(ins.getId()).contains(filtro)
                        || contiene(ins.getNombreEstudiante(), filtro)
                        || contiene(ins.getDetalleGrupo(), filtro)
                        || contiene(ins.getStatus(), filtro))
                .collect(Collectors.toList());
    }

    public Optional<Inscripcion> buscarInscripcionPorId(int id) {
        return inscripcionService.buscarInscripcionPorId(id);
    }

    public void actualizarInscripcion(Inscripcion inscripcion) {
        inscripcionService.actualizarInscripcion(inscripcion);
    }

    public void eliminarInscripcion(int id) {
        inscripcionService.eliminarInscripcion(id);
    }

    public void calificarInscripcion(int idInscripcion, double notaFinal) {
        inscripcionService.calificarInscripcion(idInscripcion, notaFinal);
    }

    public List<Map<String, Object>> obtenerEstudiantesDisponibles() {
        return inscripcionService.obtenerEstudiantesDisponibles();
    }

    public List<Map<String, Object>> obtenerGruposDisponibles() {
        return inscripcionService.obtenerGruposDisponibles();
    }

    private static boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }
}
