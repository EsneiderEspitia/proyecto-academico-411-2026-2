package com.uniajc.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Usuario;

/**
 * Data Access Object para la entidad Usuario.
 * Opera sobre la tabla "practica-mvc".usuarios y la función almacenada fn_autenticar_usuario.
 */
public class UsuarioDao {

    private static final String TABLA = "\"practica-mvc\".usuarios";
    private static final String COLUMNAS = "id, username, nombre_completo, email, password_hash, algoritmo, rol, activo, created_at";

    public void guardar(Usuario usuario) {
        String sql = "INSERT INTO " + TABLA +
                " (username, nombre_completo, email, password_hash, algoritmo, rol, activo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, usuario.getUsername().trim());
            statement.setString(2, usuario.getNombreCompleto().trim());
            statement.setString(3, usuario.getEmail().trim());
            statement.setString(4, usuario.getPasswordHash());
            statement.setString(5, usuario.getAlgoritmo());
            statement.setString(6, usuario.getRol());
            statement.setBoolean(7, usuario.isActivo());
            statement.executeUpdate();
            JdbcHelper.asignarIdGenerado(statement, usuario::setId);
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo guardar el usuario", e);
        }
    }

    public List<Usuario> obtenerTodos() {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " ORDER BY id ASC";
        List<Usuario> usuarios = new ArrayList<>();
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                usuarios.add(mapear(resultSet));
            }
            return usuarios;
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudieron consultar los usuarios", e);
        }
    }

    public Optional<Usuario> buscarPorId(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el usuario", e);
        }
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " WHERE LOWER(username) = LOWER(?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, username.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el usuario por nombre de usuario", e);
        }
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el usuario por email", e);
        }
    }

    /**
     * Autentica contra la función almacenada PostgreSQL "practica-mvc".fn_autenticar_usuario.
     */
    public Optional<Usuario> autenticarPorFuncion(String username, String passwordHash) {
        String sql = "SELECT id, username, nombre_completo, email, algoritmo, rol, activo " +
                     "FROM \"practica-mvc\".fn_autenticar_usuario(?, ?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, passwordHash);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setEmail(rs.getString("email"));
                    u.setAlgoritmo(rs.getString("algoritmo"));
                    u.setRol(rs.getString("rol"));
                    u.setActivo(rs.getBoolean("activo"));
                    u.setPasswordHash(passwordHash);
                    return Optional.of(u);
                }
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo autenticar el usuario", e);
        }
        return Optional.empty();
    }

    public void actualizar(Usuario usuario) {
        String sql = "UPDATE " + TABLA +
                " SET username = ?, nombre_completo = ?, email = ?, password_hash = ?, algoritmo = ?, rol = ?, activo = ? " +
                "WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, usuario.getUsername().trim());
            statement.setString(2, usuario.getNombreCompleto().trim());
            statement.setString(3, usuario.getEmail().trim());
            statement.setString(4, usuario.getPasswordHash());
            statement.setString(5, usuario.getAlgoritmo());
            statement.setString(6, usuario.getRol());
            statement.setBoolean(7, usuario.isActivo());
            statement.setInt(8, usuario.getId());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un usuario con ID " + usuario.getId() + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo actualizar el usuario", e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un usuario con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo eliminar el usuario", e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("nombre_completo"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("algoritmo"),
                rs.getString("rol"),
                rs.getBoolean("activo"),
                rs.getTimestamp("created_at")
        );
    }
}
