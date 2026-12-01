package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Docente;
import com.uniajc.servicios.DocenteService;

/**
 * Controlador MVC encargado de orquestar las operaciones de Docentes
 * entre las vistas (Swing / Consola) y DocenteService.
 */
public class ControladorDocente {

    private final DocenteService docenteService;

    public ControladorDocente() {
        this.docenteService = new DocenteService();
    }

    public ControladorDocente(DocenteService docenteService) {
        if (docenteService == null) {
            throw new IllegalArgumentException("El servicio de docentes no puede ser nulo.");
        }
        this.docenteService = docenteService;
    }

    public void registrarDocente(Docente docente) {
        docenteService.registrarDocente(docente);
    }

    public List<Docente> listarDocentes() {
        return docenteService.obtenerTodosLosDocentes();
    }

    public List<Docente> filtrarDocentes(String criterio) {
        List<Docente> todos = listarDocentes();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String filtro = criterio.trim().toLowerCase();
        return todos.stream()
                .filter(d -> String.valueOf(d.getId()).contains(filtro)
                        || contiene(d.getNombre(), filtro)
                        || contiene(d.getEspecialidad(), filtro)
                        || contiene(d.getEmail(), filtro))
                .collect(Collectors.toList());
    }

    public Optional<Docente> buscarDocentePorId(int id) {
        return docenteService.buscarDocentePorId(id);
    }

    public Optional<Docente> buscarDocentePorEmail(String email) {
        return docenteService.buscarDocentePorEmail(email);
    }

    public void actualizarDocente(Docente docente) {
        docenteService.actualizarDocente(docente);
    }

    public void eliminarDocente(int id) {
        docenteService.eliminarDocente(id);
    }

    private static boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }
}
