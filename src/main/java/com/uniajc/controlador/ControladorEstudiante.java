package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Estudiante;
import com.uniajc.servicios.EstudianteService;

/**
 * Controlador MVC encargado de orquestar las operaciones de Estudiantes
 * entre las vistas (Swing / Consola) y EstudianteService.
 */
public class ControladorEstudiante {

    private final EstudianteService estudianteService;

    public ControladorEstudiante() {
        this.estudianteService = new EstudianteService();
    }

    public ControladorEstudiante(EstudianteService estudianteService) {
        if (estudianteService == null) {
            throw new IllegalArgumentException("El servicio de estudiantes no puede ser nulo.");
        }
        this.estudianteService = estudianteService;
    }

    public void registrarEstudiante(Estudiante estudiante) {
        estudianteService.registrarEstudiante(estudiante);
    }

    public List<Estudiante> listarEstudiantes() {
        return estudianteService.obtenerTodosLosEstudiantes();
    }

    public List<Estudiante> filtrarEstudiantes(String criterio) {
        List<Estudiante> todos = listarEstudiantes();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String filtro = criterio.trim().toLowerCase();
        return todos.stream()
                .filter(e -> String.valueOf(e.getId()).contains(filtro)
                        || contiene(e.getNombre(), filtro)
                        || contiene(e.getApellido(), filtro)
                        || contiene(e.getEmail(), filtro))
                .collect(Collectors.toList());
    }

    public Optional<Estudiante> buscarEstudiantePorId(int id) {
        return estudianteService.buscarEstudiantePorId(id);
    }

    public Optional<Estudiante> buscarEstudiantePorEmail(String email) {
        return estudianteService.buscarEstudiantePorEmail(email);
    }

    public void actualizarEstudiante(Estudiante estudiante) {
        estudianteService.actualizarEstudiante(estudiante);
    }

    public void eliminarEstudiante(int id) {
        estudianteService.eliminarEstudiante(id);
    }

    private static boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }
}
