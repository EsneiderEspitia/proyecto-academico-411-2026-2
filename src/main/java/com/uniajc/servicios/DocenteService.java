package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;

public class DocenteService {
    private final DocenteDao docenteDao;

    public DocenteService(DocenteDao docenteDao) {
        this.docenteDao = docenteDao;
    }

    public void registrar(Docente docente) {
        validar(docente);
        if (docenteDao.buscarPorEmail(docente.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un docente con ese correo electronico.");
        }
        docenteDao.guardar(docente);
    }

    public List<Docente> obtenerTodos() {
        return docenteDao.obtenerTodos();
    }

    public Optional<Docente> buscarPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
        return docenteDao.buscarPorId(id);
    }

    public void actualizar(Docente docente) {
        if (docente == null || docente.getId() <= 0) {
            throw new IllegalArgumentException("Docente invalido.");
        }
        if (docenteDao.buscarPorId(docente.getId()).isEmpty()) {
            throw new IllegalArgumentException("No existe un docente con ese ID.");
        }
        validar(docente);
        docenteDao.actualizar(docente);
    }

    public void eliminar(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
        if (docenteDao.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("No existe un docente con ese ID.");
        }
        docenteDao.eliminar(id);
    }

    private void validar(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("El docente es obligatorio.");
        }
        if (docente.getNombre() == null || docente.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (docente.getEspecialidad() == null || docente.getEspecialidad().trim().isEmpty()) {
            throw new IllegalArgumentException("La especialidad es obligatoria.");
        }
        if (docente.getEmail() == null || !docente.getEmail().trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new IllegalArgumentException("Ingrese un correo electronico valido.");
        }
    }
}
