package com.uniajc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.IntConsumer;

import com.uniajc.db.ConexionDatabase;

/**
 * Utilidad interna para compartir lógica JDBC común entre los DAOs
 * sin cerrar la conexión Singleton gestionada por ConexionDatabase.
 */
final class JdbcHelper {

    private JdbcHelper() {
    }

    static Connection requireConnection() {
        Connection conn = ConexionDatabase.getConnection();
        if (conn == null) {
            String detalle = ConexionDatabase.getUltimoError();
            String mensaje = (detalle != null && !detalle.isBlank())
                    ? "No hay conexión disponible con la base de datos: " + detalle
                    : "No hay conexión disponible con la base de datos.";
            throw new IllegalStateException(mensaje);
        }
        return conn;
    }

    static Connection getConnectionOrNull() {
        return ConexionDatabase.getConnection();
    }

    static void asignarIdGenerado(PreparedStatement stmt, IntConsumer idSetter) throws SQLException {
        try (ResultSet keys = stmt.getGeneratedKeys()) {
            if (keys.next()) {
                idSetter.accept(keys.getInt(1));
            }
        }
    }

    static RuntimeException traducirErrorSql(String mensajeBase, SQLException e) {
        String state = e.getSQLState();
        if ("23505".equals(state)) {
            return new IllegalArgumentException(
                    mensajeBase + ": ya existe un registro con ese dato único en la base de datos.", e);
        }
        if ("23503".equals(state)) {
            return new IllegalStateException(
                    mensajeBase + ": existen registros dependientes asociados en la base de datos.", e);
        }
        return new IllegalStateException(mensajeBase + ": " + e.getMessage(), e);
    }
}
