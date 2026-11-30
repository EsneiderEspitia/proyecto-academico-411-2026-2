package com.uniajc.servicios;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import com.uniajc.dao.UsuarioDao;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

/**
 * Servicio con la lógica de negocio, validaciones y hashing SHA-512 / MD5 para Usuarios.
 */
public class UsuarioService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._-]{3,50}$");
    private static final List<String> ROLES_PERMITIDOS = Arrays.asList("ADMIN", "DOCENTE", "ESTUDIANTE");

    private final UsuarioDao usuarioDao;

    public UsuarioService() {
        this.usuarioDao = new UsuarioDao();
    }

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public void registrarUsuario(Usuario usuario, String passwordPlano) {
        if (usuario == null) {
            throw new IllegalArgumentException("Los datos del usuario no pueden ser nulos.");
        }
        validarPasswordPlano(passwordPlano);
        String algoritmo = SeguridadHash.normalizarAlgoritmo(usuario.getAlgoritmo());
        usuario.setAlgoritmo(algoritmo);
        usuario.setPasswordHash(SeguridadHash.generarHash(passwordPlano, algoritmo));

        validarUsuario(usuario, false);
        if (usuarioDao != null) {
            usuarioDao.guardar(usuario);
        }
    }

    public Optional<Usuario> autenticar(String username, String passwordPlano) {
        if (username == null || username.isBlank() || passwordPlano == null || passwordPlano.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar usuario y contraseña.");
        }
        if (usuarioDao == null) {
            return Optional.empty();
        }
        Optional<Usuario> encontrado = usuarioDao.buscarPorUsername(username.trim());
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        Usuario usuario = encontrado.get();
        if (!usuario.isActivo()) {
            return Optional.empty();
        }
        String hashIngresado = SeguridadHash.generarHash(passwordPlano, usuario.getAlgoritmo());
        try {
            return usuarioDao.autenticarPorFuncion(usuario.getUsername(), hashIngresado);
        } catch (RuntimeException ex) {
            // Respaldo si el DAO simulado en pruebas solo implementa buscarPorUsername
            if (SeguridadHash.verificar(passwordPlano, usuario.getPasswordHash(), usuario.getAlgoritmo())) {
                return Optional.of(usuario);
            }
            return Optional.empty();
        }
    }

    public List<Usuario> obtenerTodosLosUsuarios() {
        if (usuarioDao == null) {
            return List.of();
        }
        return usuarioDao.obtenerTodos();
    }

    public Optional<Usuario> buscarUsuarioPorId(int id) {
        ValidacionHelper.validarIdPositivo(id, "usuario");
        if (usuarioDao == null) {
            return Optional.empty();
        }
        return usuarioDao.buscarPorId(id);
    }

    public void actualizarUsuario(Usuario usuario, String nuevaPasswordPlanoOpcional) {
        if (usuario == null || usuario.getId() <= 0) {
            throw new IllegalArgumentException("Usuario inválido para actualización.");
        }

        Usuario existente = null;
        if (usuarioDao != null) {
            existente = usuarioDao.buscarPorId(usuario.getId())
                    .orElseThrow(() -> new IllegalArgumentException("El usuario con ID " + usuario.getId() + " no existe."));
        }

        String algoritmo = SeguridadHash.normalizarAlgoritmo(usuario.getAlgoritmo());
        usuario.setAlgoritmo(algoritmo);

        if (nuevaPasswordPlanoOpcional != null && !nuevaPasswordPlanoOpcional.isEmpty()) {
            validarPasswordPlano(nuevaPasswordPlanoOpcional);
            usuario.setPasswordHash(SeguridadHash.generarHash(nuevaPasswordPlanoOpcional, algoritmo));
        } else if (existente != null) {
            // Si cambia de algoritmo sin nueva contraseña, exige contraseña plana; si conserva algoritmo, preserva hash.
            if (!algoritmo.equalsIgnoreCase(existente.getAlgoritmo())) {
                throw new IllegalArgumentException(
                        "Para cambiar el algoritmo de hash (" + algoritmo + ") debe ingresar la nueva contraseña.");
            }
            usuario.setPasswordHash(existente.getPasswordHash());
        }

        validarUsuario(usuario, true);
        if (usuarioDao != null) {
            usuarioDao.actualizar(usuario);
        }
    }

    public void eliminarUsuario(int id) {
        ValidacionHelper.validarIdPositivo(id, "usuario");
        if (usuarioDao != null) {
            if (usuarioDao.buscarPorId(id).isEmpty()) {
                throw new IllegalArgumentException("El usuario con ID " + id + " no existe.");
            }
            usuarioDao.eliminar(id);
        }
    }

    public void validarUsuario(Usuario usuario, boolean esEdicion) {
        if (usuario == null) {
            throw new IllegalArgumentException("Los datos del usuario no pueden ser nulos.");
        }

        String username = ValidacionHelper.validarTexto(usuario.getUsername(), "usuario", 3, 50);
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("El nombre de usuario solo permite letras, números, puntos, guiones y guion bajo.");
        }
        usuario.setUsername(username);
        usuario.setNombreCompleto(ValidacionHelper.validarTexto(usuario.getNombreCompleto(), "nombre completo", 3, 120));
        usuario.setEmail(ValidacionHelper.validarEmail(usuario.getEmail()));

        String algoritmo = SeguridadHash.normalizarAlgoritmo(usuario.getAlgoritmo());
        usuario.setAlgoritmo(algoritmo);

        if (usuario.getPasswordHash() == null || usuario.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException("El hash de la contraseña es obligatorio.");
        }

        String rol = usuario.getRol() != null ? usuario.getRol().trim().toUpperCase() : "ADMIN";
        if (!ROLES_PERMITIDOS.contains(rol)) {
            throw new IllegalArgumentException("Rol inválido. Debe ser ADMIN, DOCENTE o ESTUDIANTE.");
        }
        usuario.setRol(rol);

        if (usuarioDao != null) {
            Optional<Usuario> porUsername = ValidacionHelper.consultarSinFalloDeConexion(
                    () -> usuarioDao.buscarPorUsername(usuario.getUsername()));
            if (porUsername.isPresent() && (!esEdicion || porUsername.get().getId() != usuario.getId())) {
                throw new IllegalArgumentException("El usuario '" + usuario.getUsername() + "' ya está registrado.");
            }

            Optional<Usuario> porEmail = ValidacionHelper.consultarSinFalloDeConexion(
                    () -> usuarioDao.buscarPorEmail(usuario.getEmail()));
            if (porEmail.isPresent() && (!esEdicion || porEmail.get().getId() != usuario.getId())) {
                throw new IllegalArgumentException("Ya existe un usuario con el email " + usuario.getEmail() + ".");
            }
        }
    }

    private void validarPasswordPlano(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (passwordPlano.length() > 100) {
            throw new IllegalArgumentException("La contraseña no puede superar 100 caracteres.");
        }
    }
}
