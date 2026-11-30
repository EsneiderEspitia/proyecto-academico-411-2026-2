package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.uniajc.modelo.Usuario;
import com.uniajc.servicios.UsuarioService;

/**
 * Controlador MVC para la gestión de Usuarios y autenticación segura (SHA-512 / MD5).
 */
public class ControladorUsuario {

    private final UsuarioService usuarioService;

    public ControladorUsuario() {
        this.usuarioService = new UsuarioService();
    }

    public ControladorUsuario(UsuarioService usuarioService) {
        if (usuarioService == null) {
            throw new IllegalArgumentException("El servicio de usuarios no puede ser nulo.");
        }
        this.usuarioService = usuarioService;
    }

    public void registrarUsuario(Usuario usuario, String passwordPlano) {
        usuarioService.registrarUsuario(usuario, passwordPlano);
    }

    public Optional<Usuario> autenticar(String username, String passwordPlano) {
        return usuarioService.autenticar(username, passwordPlano);
    }

    public List<Usuario> listarUsuarios() {
        return usuarioService.obtenerTodosLosUsuarios();
    }

    public List<Usuario> filtrarUsuarios(String criterio) {
        List<Usuario> todos = listarUsuarios();
        if (criterio == null || criterio.trim().isEmpty()) {
            return todos;
        }
        String filtro = criterio.trim().toLowerCase();
        return todos.stream()
                .filter(u -> String.valueOf(u.getId()).contains(filtro)
                        || contiene(u.getUsername(), filtro)
                        || contiene(u.getNombreCompleto(), filtro)
                        || contiene(u.getEmail(), filtro)
                        || contiene(u.getRol(), filtro)
                        || contiene(u.getAlgoritmo(), filtro))
                .collect(Collectors.toList());
    }

    public Optional<Usuario> buscarUsuarioPorId(int id) {
        return usuarioService.buscarUsuarioPorId(id);
    }

    public void actualizarUsuario(Usuario usuario, String nuevaPasswordPlanoOpcional) {
        usuarioService.actualizarUsuario(usuario, nuevaPasswordPlanoOpcional);
    }

    public void eliminarUsuario(int id) {
        usuarioService.eliminarUsuario(id);
    }

    private static boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }
}
