package com.uniajc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.uniajc.modelo.Grupo;

/**
 * Data Access Object para la entidad Grupo.
 * Opera sobre la tabla "practica-mvc".grupos usando JDBC.
 */
public class GrupoDao {

    private static final String TABLA = "\"practica-mvc\".grupos";
    private static final String SELECT_JOIN =
            "SELECT g.id, g.id_materia, g.id_docente, g.classroom, g.schedule, g.created_at, " +
            "       m.name AS nombre_materia, d.name AS nombre_docente " +
            "FROM " + TABLA + " g " +
            "LEFT JOIN \"practica-mvc\".materias m ON g.id_materia = m.id " +
            "LEFT JOIN \"practica-mvc\".docentes d ON g.id_docente = d.id ";

    public void guardar(Grupo grupo) {
        String sql = "INSERT INTO " + TABLA + " (id_materia, id_docente, classroom, schedule) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = JdbcHelper.requireConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, grupo.getIdMateria());
            statement.setInt(2, grupo.getIdDocente());
            statement.setString(3, grupo.getAula().trim());
            statement.setString(4, grupo.getHorario().trim());
            statement.executeUpdate();
            JdbcHelper.asignarIdGenerado(statement, grupo::setId);
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo guardar el grupo", e);
        }
    }

    public List<Grupo> obtenerTodos() {
        String sql = SELECT_JOIN + "ORDER BY g.id ASC";
        List<Grupo> grupos = new ArrayList<>();
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                grupos.add(mapear(resultSet));
            }
            return grupos;
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudieron consultar los grupos", e);
        }
    }

    public Optional<Grupo> buscarPorId(int id) {
        String sql = SELECT_JOIN + "WHERE g.id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapear(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo consultar el grupo", e);
        }
    }

    public void actualizar(Grupo grupo) {
        String sql = "UPDATE " + TABLA + " SET id_materia = ?, id_docente = ?, classroom = ?, schedule = ? WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, grupo.getIdMateria());
            statement.setInt(2, grupo.getIdDocente());
            statement.setString(3, grupo.getAula().trim());
            statement.setString(4, grupo.getHorario().trim());
            statement.setInt(5, grupo.getId());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un grupo con ID " + grupo.getId() + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo actualizar el grupo", e);
        }
    }

    public void eliminar(int id) {
        String sql = "DELETE FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement statement = JdbcHelper.requireConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un grupo con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("No se pudo eliminar el grupo", e);
        }
    }

    public boolean existeMateria(int idMateria) {
        return existeRegistro("SELECT 1 FROM \"practica-mvc\".materias WHERE id = ?", idMateria);
    }

    public boolean existeDocente(int idDocente) {
        return existeRegistro("SELECT 1 FROM \"practica-mvc\".docentes WHERE id = ?", idDocente);
    }

    public List<Map<String, Object>> obtenerMateriasOpciones() {
        List<Map<String, Object>> lista = new ArrayList<>();
        Connection conn = JdbcHelper.getConnectionOrNull();
        if (conn == null) {
            return lista;
        }
        String sql = "SELECT id, name, credits FROM \"practica-mvc\".materias ORDER BY name ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("nombre", rs.getString("name") + " (" + rs.getInt("credits") + " créditos)");
                lista.add(map);
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("Error al cargar materias", e);
        }
        return lista;
    }

    public List<Map<String, Object>> obtenerDocentesOpciones() {
        List<Map<String, Object>> lista = new ArrayList<>();
        Connection conn = JdbcHelper.getConnectionOrNull();
        if (conn == null) {
            return lista;
        }
        String sql = "SELECT id, name, specialty FROM \"practica-mvc\".docentes ORDER BY name ASC";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("nombre", rs.getString("name") + " - " + rs.getString("specialty"));
                lista.add(map);
            }
        } catch (SQLException e) {
            throw JdbcHelper.traducirErrorSql("Error al cargar docentes", e);
        }
        return lista;
    }

    private boolean existeRegistro(String sql, int id) {
        try (PreparedStatement pstmt = JdbcHelper.requireConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private Grupo mapear(ResultSet resultSet) throws SQLException {
        Grupo grupo = new Grupo(
                resultSet.getInt("id"),
                resultSet.getInt("id_materia"),
                resultSet.getInt("id_docente"),
                resultSet.getString("classroom"),
                resultSet.getString("schedule"),
                resultSet.getTimestamp("created_at")
        );
        try {
            grupo.setNombreMateria(resultSet.getString("nombre_materia"));
            grupo.setNombreDocente(resultSet.getString("nombre_docente"));
        } catch (SQLException ignored) {
            // Columnas opcionales de JOIN
        }
        return grupo;
    }
}
