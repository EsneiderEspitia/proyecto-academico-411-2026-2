package com.uniajc.servicios;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.dao.UsuarioDao;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para UsuarioService (hashing SHA-512/MD5, autenticación y CRUD).
 */
public class UsuarioServiceTest {

    private UsuarioService servicio;

    @BeforeEach
    public void setUp() {
        servicio = new UsuarioService(new FakeUsuarioDao());
    }

    @Test
    @DisplayName("Debe registrar usuario almacenando contraseña hasheada con SHA-512 y nunca texto plano")
    public void testRegistroSha512YLogin() {
        Usuario u = new Usuario("espitia", "Esneider Espitia", "espitia@uniajc.edu.co", null, "SHA-512", "ADMIN");
        servicio.registrarUsuario(u, "Clave#2026");

        assertEquals(1, u.getId());
        assertNotEquals("Clave#2026", u.getPasswordHash());
        assertEquals(128, u.getPasswordHash().length());
        assertEquals(SeguridadHash.hashSha512("Clave#2026"), u.getPasswordHash());

        assertTrue(servicio.autenticar("espitia", "Clave#2026").isPresent());
        assertTrue(servicio.autenticar("espitia", "otraClave").isEmpty());
    }

    @Test
    @DisplayName("Debe soportar registro y autenticación con algoritmo MD5")
    public void testRegistroMd5YLogin() {
        Usuario u = new Usuario("docente1", "Gabriel Pérez", "gperez@uniajc.edu.co", null, "MD5", "DOCENTE");
        servicio.registrarUsuario(u, "docente123");

        assertEquals(32, u.getPasswordHash().length());
        assertEquals(SeguridadHash.hashMd5("docente123"), u.getPasswordHash());
        assertTrue(servicio.autenticar("docente1", "docente123").isPresent());
    }

    @Test
    @DisplayName("Debe validar contraseña mínima, usuario único y correo único")
    public void testValidacionesYDuplicados() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarUsuario(new Usuario("ana", "Ana", "ana@uniajc.edu.co", null, "SHA-512", "ESTUDIANTE"), "123"));

        servicio.registrarUsuario(new Usuario("carlos", "Carlos Ruiz", "carlos@uniajc.edu.co", null, "SHA-512", "ADMIN"), "segura123");

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarUsuario(new Usuario("CARLOS", "Otro", "otro@uniajc.edu.co", null, "SHA-512", "ADMIN"), "segura123"));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarUsuario(new Usuario("otro", "Otro", "carlos@uniajc.edu.co", null, "SHA-512", "ADMIN"), "segura123"));
    }

    @Test
    @DisplayName("Debe actualizar contraseña conservando hash o regenerando al cambiarla y bloquear usuario inactivo")
    public void testActualizarYEstadoInactivo() {
        Usuario u = new Usuario("user1", "Usuario Uno", "u1@uniajc.edu.co", null, "SHA-512", "ESTUDIANTE");
        servicio.registrarUsuario(u, "passInicial");

        String hashInicial = u.getPasswordHash();
        u.setNombreCompleto("Usuario Actualizado");
        servicio.actualizarUsuario(u, "");
        assertEquals(hashInicial, servicio.buscarUsuarioPorId(1).orElseThrow().getPasswordHash());

        u.setAlgoritmo("MD5");
        assertThrows(IllegalArgumentException.class, () -> servicio.actualizarUsuario(u, ""));

        servicio.actualizarUsuario(u, "nuevaPass99");
        assertTrue(servicio.autenticar("user1", "nuevaPass99").isPresent());

        u.setActivo(false);
        servicio.actualizarUsuario(u, "");
        assertTrue(servicio.autenticar("user1", "nuevaPass99").isEmpty());

        servicio.eliminarUsuario(1);
        assertTrue(servicio.obtenerTodosLosUsuarios().isEmpty());
    }

    private static class FakeUsuarioDao extends UsuarioDao {
        private final Map<Integer, Usuario> store = new LinkedHashMap<>();
        private int seq = 1;

        @Override
        public void guardar(Usuario usuario) {
            int id = seq++;
            usuario.setId(id);
            store.put(id, clonar(usuario));
        }

        @Override
        public List<Usuario> obtenerTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Optional<Usuario> buscarPorId(int id) {
            return Optional.ofNullable(store.get(id)).map(this::clonar);
        }

        @Override
        public Optional<Usuario> buscarPorUsername(String username) {
            return store.values().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username))
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public Optional<Usuario> buscarPorEmail(String email) {
            return store.values().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public Optional<Usuario> autenticarPorFuncion(String username, String passwordHash) {
            return store.values().stream()
                    .filter(u -> u.getUsername().equalsIgnoreCase(username)
                            && u.getPasswordHash().equals(passwordHash)
                            && u.isActivo())
                    .findFirst()
                    .map(this::clonar);
        }

        @Override
        public void actualizar(Usuario usuario) {
            store.put(usuario.getId(), clonar(usuario));
        }

        @Override
        public void eliminar(int id) {
            store.remove(id);
        }

        private Usuario clonar(Usuario u) {
            return new Usuario(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getEmail(),
                    u.getPasswordHash(), u.getAlgoritmo(), u.getRol(), u.isActivo(), u.getCreatedAt());
        }
    }
}
