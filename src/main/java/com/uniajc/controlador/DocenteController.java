package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Docente;
import com.uniajc.servicios.DocenteService;

/**
 * Controlador MVC para el módulo Swing de Docentes.
 */
public class DocenteController {

    private final DocenteService service;

    public DocenteController() {
        this(new DocenteService());
    }

    public DocenteController(DocenteService service) {
        if (service == null) {
            throw new IllegalArgumentException("El servicio de docentes no puede ser nulo.");
        }
        this.service = service;
    }

    public void registrar(Docente docente) {
        service.registrar(docente);
    }

    public List<Docente> obtenerTodos() {
        return service.obtenerTodos();
    }

    public Optional<Docente> buscarPorId(int id) {
        return service.buscarPorId(id);
    }

    public void actualizar(Docente docente) {
        service.actualizar(docente);
    }

    public void eliminar(int id) {
        service.eliminar(id);
    }
}
