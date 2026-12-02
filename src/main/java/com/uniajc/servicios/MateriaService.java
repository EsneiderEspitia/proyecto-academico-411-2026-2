package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;

/**
 * Servicio con la lógica de negocio y validaciones para Materias.
 * Mantiene compatibilidad tanto con ControladorMateria como con MateriaController.
 */
public class MateriaService {

    public static final int CREDITOS_MINIMOS = 1;
    public static final int CREDITOS_MAXIMOS = 10;

    private final MateriaDao materiaDao;

    public MateriaService() {
        this(new MateriaDao());
    }

    public MateriaService(MateriaDao materiaDao) {
        this.materiaDao = materiaDao;
    }

    public void registrar(Materia materia) {
        validarMateria(materia, false);
        if (materiaDao != null) {
            materiaDao.guardar(materia);
        }
    }

    public List<Materia> obtenerTodas() {
        if (materiaDao == null) {
            return List.of();
        }
        return materiaDao.obtenerTodos();
    }

    public Optional<Materia> buscarPorId(int id) {
        ValidacionHelper.validarIdPositivo(id, "materia");
        if (materiaDao == null) {
            return Optional.empty();
        }
        return materiaDao.buscarPorId(id);
    }

    public void actualizar(Materia materia) {
        if (materia == null || materia.getId() <= 0) {
            throw new IllegalArgumentException("Materia inválida para actualización.");
        }
        if (materiaDao != null && materiaDao.buscarPorId(materia.getId()).isEmpty()) {
            throw new IllegalArgumentException("La materia con ID " + materia.getId() + " no existe.");
        }
        validarMateria(materia, true);
        if (materiaDao != null) {
            materiaDao.actualizar(materia);
        }
    }

    public void eliminar(int id) {
        ValidacionHelper.validarIdPositivo(id, "materia");
        if (materiaDao != null) {
            if (materiaDao.buscarPorId(id).isEmpty()) {
                throw new IllegalArgumentException("La materia con ID " + id + " no existe.");
            }
            materiaDao.eliminar(id);
        }
    }

    public void registrarMateria(Materia materia) {
        registrar(materia);
    }

    public List<Materia> obtenerTodasLasMaterias() {
        return obtenerTodas();
    }

    public Optional<Materia> buscarMateriaPorId(int id) {
        return buscarPorId(id);
    }

    public void actualizarMateria(Materia materia) {
        actualizar(materia);
    }

    public void eliminarMateria(int id) {
        eliminar(id);
    }

    public void validarMateria(Materia materia, boolean esEdicion) {
        if (materia == null) {
            throw new IllegalArgumentException("Los datos de la materia no pueden ser nulos.");
        }

        materia.setNombre(ValidacionHelper.validarTexto(materia.getNombre(), "nombre de materia", 2, 100));

        if (materia.getCreditos() < CREDITOS_MINIMOS || materia.getCreditos() > CREDITOS_MAXIMOS) {
            throw new IllegalArgumentException(
                    "Los créditos deben estar entre " + CREDITOS_MINIMOS + " y " + CREDITOS_MAXIMOS + ".");
        }

        if (materiaDao != null) {
            Optional<Materia> existente = ValidacionHelper.consultarSinFalloDeConexion(
                    () -> materiaDao.buscarPorNombre(materia.getNombre()));
            if (existente.isPresent() && (!esEdicion || existente.get().getId() != materia.getId())) {
                throw new IllegalArgumentException(
                        "Ya existe una materia registrada con el nombre '" + materia.getNombre() + "'.");
            }
        }
    }
}
