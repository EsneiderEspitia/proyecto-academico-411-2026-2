package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;

/**
 * Controlador MVC encargado de orquestar las operaciones de Materias
 * entre las vistas (Swing / Consola) y MateriaService.
 */
public class ControladorMateria {

    private final MateriaService materiaService;

    public ControladorMateria() {
        this.materiaService = new MateriaService();
    }

    public ControladorMateria(MateriaService materiaService) {
        if (materiaService == null) {
            throw new IllegalArgumentException("El servicio de materias no puede ser nulo.");
        }
        this.materiaService = materiaService;
    }

    public void registrarMateria(Materia materia) {
        materiaService.registrarMateria(materia);
    }

    public List<Materia> listarMaterias() {
        return materiaService.obtenerTodasLasMaterias();
    }

    public List<Materia> filtrarMaterias(String criterio) {
        List<Materia> todas = listarMaterias();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todas;
        }
        String filtro = criterio.trim().toLowerCase();
        return todas.stream()
                .filter(m -> String.valueOf(m.getId()).contains(filtro)
                        || (m.getNombre() != null && m.getNombre().toLowerCase().contains(filtro))
                        || String.valueOf(m.getCreditos()).contains(filtro))
                .collect(Collectors.toList());
    }

    public Optional<Materia> buscarMateriaPorId(int id) {
        return materiaService.buscarMateriaPorId(id);
    }

    public void actualizarMateria(Materia materia) {
        materiaService.actualizarMateria(materia);
    }

    public void eliminarMateria(int id) {
        materiaService.eliminarMateria(id);
    }
}
