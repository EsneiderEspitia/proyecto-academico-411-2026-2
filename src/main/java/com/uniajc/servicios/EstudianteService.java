package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.EstudianteDao;
import com.uniajc.modelo.Estudiante;

/**
 * Servicio con la lógica de negocio y validaciones para Estudiantes.
 */
public class EstudianteService {

    private final EstudianteDao estudianteDao;

    public EstudianteService() {
        this.estudianteDao = new EstudianteDao();
    }

    public EstudianteService(EstudianteDao estudianteDao) {
        this.estudianteDao = estudianteDao;
    }

    public void registrarEstudiante(Estudiante estudiante) {
        validarEstudiante(estudiante, false);
        if (estudianteDao != null) {
            estudianteDao.guardar(estudiante);
        }
    }

    public List<Estudiante> obtenerTodosLosEstudiantes() {
        if (estudianteDao == null) {
            return List.of();
        }
        return estudianteDao.obtenerTodos();
    }

    public Optional<Estudiante> buscarEstudiantePorId(int id) {
        ValidacionHelper.validarIdPositivo(id, "estudiante");
        if (estudianteDao == null) {
            return Optional.empty();
        }
        return estudianteDao.buscarPorId(id);
    }

    public Optional<Estudiante> buscarEstudiantePorEmail(String email) {
        String emailValido = ValidacionHelper.validarEmail(email);
        if (estudianteDao == null) {
            return Optional.empty();
        }
        return estudianteDao.buscarPorEmail(emailValido);
    }

    public void actualizarEstudiante(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() <= 0) {
            throw new IllegalArgumentException("Estudiante inválido para actualización.");
        }
        if (estudianteDao != null && estudianteDao.buscarPorId(estudiante.getId()).isEmpty()) {
            throw new IllegalArgumentException("El estudiante con ID " + estudiante.getId() + " no existe.");
        }
        validarEstudiante(estudiante, true);
        if (estudianteDao != null) {
            estudianteDao.actualizar(estudiante);
        }
    }

    public void eliminarEstudiante(int id) {
        ValidacionHelper.validarIdPositivo(id, "estudiante");
        if (estudianteDao != null) {
            if (estudianteDao.buscarPorId(id).isEmpty()) {
                throw new IllegalArgumentException("El estudiante con ID " + id + " no existe.");
            }
            estudianteDao.eliminar(id);
        }
    }

    public void validarEstudiante(Estudiante estudiante, boolean esEdicion) {
        if (estudiante == null) {
            throw new IllegalArgumentException("Los datos del estudiante no pueden ser nulos.");
        }

        estudiante.setNombre(ValidacionHelper.validarTexto(estudiante.getNombre(), "nombre", 2, 100));
        estudiante.setApellido(ValidacionHelper.validarTexto(estudiante.getApellido(), "apellido", 2, 100));
        estudiante.setEmail(ValidacionHelper.validarEmail(estudiante.getEmail()));

        if (estudianteDao != null) {
            Optional<Estudiante> existente = ValidacionHelper.consultarSinFalloDeConexion(
                    () -> estudianteDao.buscarPorEmail(estudiante.getEmail()));
            if (existente.isPresent() && (!esEdicion || existente.get().getId() != estudiante.getId())) {
                throw new IllegalArgumentException(
                        "Ya existe un estudiante registrado con el email " + estudiante.getEmail() + ".");
            }
        }
    }
}
