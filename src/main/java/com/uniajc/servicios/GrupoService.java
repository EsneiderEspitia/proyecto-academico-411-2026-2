package com.uniajc.servicios;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.uniajc.dao.GrupoDao;
import com.uniajc.modelo.Grupo;

/**
 * Servicio con la lógica de negocio y validaciones para Grupos académicos.
 */
public class GrupoService {

    private final GrupoDao grupoDao;

    public GrupoService() {
        this.grupoDao = new GrupoDao();
    }

    public GrupoService(GrupoDao grupoDao) {
        this.grupoDao = grupoDao;
    }

    public void registrarGrupo(Grupo grupo) {
        validarGrupo(grupo);
        if (grupoDao != null) {
            validarReferenciasExistentes(grupo);
            grupoDao.guardar(grupo);
        }
    }

    public List<Grupo> obtenerTodosLosGrupos() {
        if (grupoDao == null) {
            return List.of();
        }
        return grupoDao.obtenerTodos();
    }

    public Optional<Grupo> buscarGrupoPorId(int id) {
        ValidacionHelper.validarIdPositivo(id, "grupo");
        if (grupoDao == null) {
            return Optional.empty();
        }
        return grupoDao.buscarPorId(id);
    }

    public void actualizarGrupo(Grupo grupo) {
        if (grupo == null || grupo.getId() <= 0) {
            throw new IllegalArgumentException("Grupo inválido para actualización.");
        }
        if (grupoDao != null && grupoDao.buscarPorId(grupo.getId()).isEmpty()) {
            throw new IllegalArgumentException("El grupo con ID " + grupo.getId() + " no existe.");
        }
        validarGrupo(grupo);
        if (grupoDao != null) {
            validarReferenciasExistentes(grupo);
            grupoDao.actualizar(grupo);
        }
    }

    public void eliminarGrupo(int id) {
        ValidacionHelper.validarIdPositivo(id, "grupo");
        if (grupoDao != null) {
            if (grupoDao.buscarPorId(id).isEmpty()) {
                throw new IllegalArgumentException("El grupo con ID " + id + " no existe.");
            }
            grupoDao.eliminar(id);
        }
    }

    public List<Map<String, Object>> obtenerMateriasDisponibles() {
        if (grupoDao == null) {
            return List.of();
        }
        return grupoDao.obtenerMateriasOpciones();
    }

    public List<Map<String, Object>> obtenerDocentesDisponibles() {
        if (grupoDao == null) {
            return List.of();
        }
        return grupoDao.obtenerDocentesOpciones();
    }

    public void validarGrupo(Grupo grupo) {
        if (grupo == null) {
            throw new IllegalArgumentException("Los datos del grupo no pueden ser nulos.");
        }
        if (grupo.getIdMateria() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar una materia válida.");
        }
        if (grupo.getIdDocente() <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un docente válido.");
        }
        grupo.setAula(ValidacionHelper.validarTexto(grupo.getAula(), "aula", 1, 50));
        grupo.setHorario(ValidacionHelper.validarTexto(grupo.getHorario(), "horario", 3, 100));
    }

    private void validarReferenciasExistentes(Grupo grupo) {
        boolean materiaExiste;
        boolean docenteExiste;
        try {
            materiaExiste = grupoDao.existeMateria(grupo.getIdMateria());
            docenteExiste = grupoDao.existeDocente(grupo.getIdDocente());
        } catch (RuntimeException ignored) {
            return;
        }
        if (!materiaExiste) {
            throw new IllegalArgumentException("La materia con ID " + grupo.getIdMateria() + " no existe.");
        }
        if (!docenteExiste) {
            throw new IllegalArgumentException("El docente con ID " + grupo.getIdDocente() + " no existe.");
        }
    }
}
