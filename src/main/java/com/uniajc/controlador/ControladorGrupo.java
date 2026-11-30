package com.uniajc.controlador;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Grupo;
import com.uniajc.servicios.GrupoService;

/**
 * Controlador MVC encargado de orquestar las operaciones de Grupos
 * entre las vistas (Swing / Consola) y GrupoService.
 */
public class ControladorGrupo {

    private final GrupoService grupoService;

    public ControladorGrupo() {
        this.grupoService = new GrupoService();
    }

    public ControladorGrupo(GrupoService grupoService) {
        if (grupoService == null) {
            throw new IllegalArgumentException("El servicio de grupos no puede ser nulo.");
        }
        this.grupoService = grupoService;
    }

    public void registrarGrupo(Grupo grupo) {
        grupoService.registrarGrupo(grupo);
    }

    public List<Grupo> listarGrupos() {
        return grupoService.obtenerTodosLosGrupos();
    }

    public List<Grupo> filtrarGrupos(String criterio) {
        List<Grupo> todos = listarGrupos();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String filtro = criterio.trim().toLowerCase();
        return todos.stream()
                .filter(g -> String.valueOf(g.getId()).contains(filtro)
                        || contiene(g.getNombreMateria(), filtro)
                        || contiene(g.getNombreDocente(), filtro)
                        || contiene(g.getAula(), filtro)
                        || contiene(g.getHorario(), filtro))
                .collect(Collectors.toList());
    }

    public Optional<Grupo> buscarGrupoPorId(int id) {
        return grupoService.buscarGrupoPorId(id);
    }

    public void actualizarGrupo(Grupo grupo) {
        grupoService.actualizarGrupo(grupo);
    }

    public void eliminarGrupo(int id) {
        grupoService.eliminarGrupo(id);
    }

    public List<Map<String, Object>> obtenerMateriasDisponibles() {
        return grupoService.obtenerMateriasDisponibles();
    }

    public List<Map<String, Object>> obtenerDocentesDisponibles() {
        return grupoService.obtenerDocentesDisponibles();
    }

    private static boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }
}
