package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;

public class MateriaService {
    private final MateriaDao materiaDao;

    public MateriaService(MateriaDao materiaDao) {
        this.materiaDao = materiaDao;
    }

    public void registrar(Materia materia) {
        validar(materia);
        materiaDao.guardar(materia);
    }

    public List<Materia> obtenerTodas() {
        return materiaDao.obtenerTodos();
    }

    public Optional<Materia> buscarPorId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
        return materiaDao.buscarPorId(id);
    }

    public void actualizar(Materia materia) {
        if (materia == null || materia.getId() <= 0) {
            throw new IllegalArgumentException("Materia invalida.");
        }
        if (materiaDao.buscarPorId(materia.getId()).isEmpty()) {
            throw new IllegalArgumentException("No existe una materia con ese ID.");
        }
        validar(materia);
        materiaDao.actualizar(materia);
    }

    public void eliminar(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
        if (materiaDao.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("No existe una materia con ese ID.");
        }
        materiaDao.eliminar(id);
    }

    private void validar(Materia materia) {
        if (materia == null) {
            throw new IllegalArgumentException("La materia es obligatoria.");
        }
        if (materia.getNombre() == null || materia.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (materia.getCreditos() < 1 || materia.getCreditos() > 30) {
            throw new IllegalArgumentException("Los creditos deben estar entre 1 y 30.");
        }
    }
}
