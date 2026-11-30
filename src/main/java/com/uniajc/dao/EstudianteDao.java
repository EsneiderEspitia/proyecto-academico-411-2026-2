package com.uniajc.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Estudiante;

/**
 * Data Access Object para la entidad Estudiante.
 * Opera sobre la tabla "practica-mvc".estudiantes usando JDBC.
 */
public class EstudianteDao {

    private static final String TABLA = "\"practica-mvc\".estudiantes";
    private static final String COLUMNAS = "id, name, lastname, email, created_at";

    public void guardar(Estudiante estudiante) {
        String sql = "INSERT INTO " + TABLA + " (name, lastname, email) VALUES (?, ?, ?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, estudiante.getNombre().trim());
            statement.setString(2, estudiante.getApellido().trim());
            statement.setString(3, estudiante.getEmail().trim());
            statement.executeUpdate();
            JdbcHelper.asignarIdGenerado(statement, estudiante::setId);
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo guardar el estudiante", e);
        }
    }

    public List<Estudiante> obtenerTodos() {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " ORDER BY id ASC";
        List<Estudiante> estudiantes = new ArrayList<>();
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                estudiantes.add(mapear(resultSet));
            }
            return estudiantes;
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudieron consultar los estudiantes", e);
        }
    }

    public Optional<Estudiante> buscarPorId(int id) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el estudiante", e);
        }
    }

    public Optional<Estudiante> buscarPorEmail(String email) {
        String sql = "SELECT " + COLUMNAS + " FROM " + TABLA + " WHERE LOWER(email) = LOWER(?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, email.trim());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el estudiante por email", e);
        }
    }

    public void actualizar(Estudiante estudiante) {
        String sql = "UPDATE " + TABLA + " SET name = ?, lastname = ?, email = ? WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setString(1, estudiante.getNombre().trim());
            statement.setString(2, estudiante.getApellido().trim());
            statement.setString(3, estudiante.getEmail().trim());
            statement.setInt(4, estudiante.getId());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un estudiante con ID " + estudiante.getId() + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo actualizar el estudiante", e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un estudiante con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo eliminar el estudiante", e);
        }
    }

    private Estudiante mapear(ResultSet resultSet) throws SQLException {
        return new Estudiante(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("lastname"),
                resultSet.getString("email"),
                resultSet.getTimestamp("created_at")
        );
    }
}
