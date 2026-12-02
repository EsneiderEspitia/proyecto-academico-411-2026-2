package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;

/**
 * Servicio con la lógica de negocio y validaciones para Docentes.
 * Mantiene compatibilidad tanto con ControladorDocente como con DocenteController.
 */
public class DocenteService {

    private final DocenteDao docenteDao;

    public DocenteService() {
        this(new DocenteDao());
    }

    public DocenteService(DocenteDao docenteDao) {
        this.docenteDao = docenteDao;
    }

    public void registrar(Docente docente) {
        validarDocente(docente, false);
        if (docenteDao != null) {
            docenteDao.guardar(docente);
        }
    }

    public List<Docente> obtenerTodos() {
        if (docenteDao == null) {
            return List.of();
        }
        return docenteDao.obtenerTodos();
    }

    public Optional<Docente> buscarPorId(int id) {
        ValidacionHelper.validarIdPositivo(id, "docente");
        if (docenteDao == null) {
            return Optional.empty();
        }
        return docenteDao.buscarPorId(id);
    }

    public Optional<Docente> buscarPorEmail(String email) {
        String emailValido = ValidacionHelper.validarEmail(email);
        if (docenteDao == null) {
            return Optional.empty();
        }
        return docenteDao.buscarPorEmail(emailValido);
    }

    public void actualizar(Docente docente) {
        if (docente == null || docente.getId() <= 0) {
            throw new IllegalArgumentException("Docente inválido para actualización.");
        }
        if (docenteDao != null && docenteDao.buscarPorId(docente.getId()).isEmpty()) {
            throw new IllegalArgumentException("El docente con ID " + docente.getId() + " no existe.");
        }
        validarDocente(docente, true);
        if (docenteDao != null) {
            docenteDao.actualizar(docente);
        }
    }

    public void eliminar(int id) {
        ValidacionHelper.validarIdPositivo(id, "docente");
        if (docenteDao != null) {
            if (docenteDao.buscarPorId(id).isEmpty()) {
                throw new IllegalArgumentException("El docente con ID " + id + " no existe.");
            }
            docenteDao.eliminar(id);
        }
    }

    public void registrarDocente(Docente docente) {
        registrar(docente);
    }

    public List<Docente> obtenerTodosLosDocentes() {
        return obtenerTodos();
    }

    public Optional<Docente> buscarDocentePorId(int id) {
        return buscarPorId(id);
    }

    public Optional<Docente> buscarDocentePorEmail(String email) {
        return buscarPorEmail(email);
    }

    public void actualizarDocente(Docente docente) {
        actualizar(docente);
    }

    public void eliminarDocente(int id) {
        eliminar(id);
    }

    public void validarDocente(Docente docente, boolean esEdicion) {
        if (docente == null) {
            throw new IllegalArgumentException("Los datos del docente no pueden ser nulos.");
        }

        docente.setNombre(ValidacionHelper.validarTexto(docente.getNombre(), "nombre", 2, 100));
        docente.setEspecialidad(ValidacionHelper.validarTexto(docente.getEspecialidad(), "especialidad", 2, 100));
        docente.setEmail(ValidacionHelper.validarEmail(docente.getEmail()));

        if (docenteDao != null) {
            Optional<Docente> existente = ValidacionHelper.consultarSinFalloDeConexion(
                    () -> docenteDao.buscarPorEmail(docente.getEmail()));
            if (existente.isPresent() && (!esEdicion || existente.get().getId() != docente.getId())) {
                throw new IllegalArgumentException(
                        "Ya existe un docente registrado con el email " + docente.getEmail() + ".");
            }
        }
    }
}
