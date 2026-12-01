package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;

/**
 * Controlador MVC para el módulo Swing de Materias.
 */
public class MateriaController {

    private final MateriaService service;

    public MateriaController() {
        this(new MateriaService());
    }

    public MateriaController(MateriaService service) {
        if (service == null) {
            throw new IllegalArgumentException("El servicio de materias no puede ser nulo.");
        }
        this.service = service;
    }

    public void registrar(Materia materia) {
        service.registrar(materia);
    }

    public List<Materia> obtenerTodas() {
        return service.obtenerTodas();
    }

    public Optional<Materia> buscarPorId(int id) {
        return service.buscarPorId(id);
    }

    public void actualizar(Materia materia) {
        service.actualizar(materia);
    }

    public void eliminar(int id) {
        service.eliminar(id);
    }
}
