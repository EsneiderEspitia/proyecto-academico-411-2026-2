package com.uniajc.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.security.CodeSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Gestor de conexión JDBC con patrón Singleton hacia la base de datos PostgreSQL (Supabase).
 */
public class ConexionDatabase {

    private static final int LOGIN_TIMEOUT_SEGUNDOS = 8;
    private static Connection connection = null;
    private static String ultimoError = null;

    /**
     * Obtiene la conexión a la base de datos. Si no existe, está cerrada o expiró,
     * la crea cargando los parámetros desde config.properties o variables de entorno.
     *
     * @return Objeto Connection listo para usar, o null si falla.
     */
    public static synchronized Connection getConnection() {
        try {
            if (connection != null && !connection.isClosed() && connection.isValid(2)) {
                return connection;
            }
            cerrarSilenciosamente(connection);
            connection = null;

            Properties properties = cargarConfiguracion();
            if (properties == null) {
                ultimoError = "Archivo config.properties no encontrado y variables de entorno DB_* no definidas.";
                System.err.println("Aviso JDBC: " + ultimoError);
                return null;
            }

            String url = obtenerValor(properties, "URL", "DB_URL");
            String user = obtenerValor(properties, "USERNAME", "DB_USERNAME");
            String password = obtenerValor(properties, "PASSWORD", "DB_PASSWORD");

            if (url == null || user == null) {
                ultimoError = "Faltan las propiedades URL o USERNAME en config.properties.";
                System.err.println("Aviso JDBC: " + ultimoError);
                return null;
            }

            if (esPasswordPlaceholder(password)) {
                ultimoError = "Configure la contraseña real en PASSWORD dentro de config.properties.";
                System.err.println("Aviso JDBC: " + ultimoError);
                return null;
            }

            Class.forName("org.postgresql.Driver");
            DriverManager.setLoginTimeout(LOGIN_TIMEOUT_SEGUNDOS);

            Properties jdbcProps = new Properties();
            jdbcProps.setProperty("user", user);
            jdbcProps.setProperty("password", password);
            jdbcProps.setProperty("connectTimeout", String.valueOf(LOGIN_TIMEOUT_SEGUNDOS));
            jdbcProps.setProperty("socketTimeout", "20");
            jdbcProps.setProperty("ApplicationName", "UNIAJC-PA411");

            connection = DriverManager.getConnection(url, jdbcProps);
            ultimoError = null;
            System.out.println("Conexión exitosa a PostgreSQL.");

        } catch (SQLException error) {
            ultimoError = error.getMessage();
            System.err.println("Aviso JDBC: " + ultimoError);
            connection = null;
        } catch (ClassNotFoundException e) {
            ultimoError = "Driver PostgreSQL no encontrado: " + e.getMessage();
            System.err.println(ultimoError);
        } catch (IOException e) {
            ultimoError = "Error al leer config.properties: " + e.getMessage();
            System.err.println(ultimoError);
        }

        return connection;
    }

    /**
     * Indica si existe una conexión activa actualmente sin intentar reconectar.
     *
     * @return true si hay una conexión abierta; false en caso contrario.
     */
    public static synchronized boolean estaConectado() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Devuelve el último error registrado al intentar abrir la conexión JDBC.
     *
     * @return Mensaje de error o null si la última conexión fue exitosa.
     */
    public static synchronized String getUltimoError() {
        return ultimoError;
    }

    /**
     * Cierra la conexión a la base de datos si está abierta.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Conexión cerrada exitosamente.");
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar conexión: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    private static Properties cargarConfiguracion() throws IOException {
        Properties properties = new Properties();
        File configFile = localizarArchivoConfig();
        if (configFile != null) {
            try (InputStream input = new FileInputStream(configFile)) {
                properties.load(input);
                return properties;
            }
        }
        try (InputStream resource = ConexionDatabase.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (resource != null) {
                properties.load(resource);
                return properties;
            }
        }
        if (System.getenv("DB_URL") != null && System.getenv("DB_USERNAME") != null) {
            return properties;
        }
        return null;
    }

    private static File localizarArchivoConfig() {
        File directo = new File("config.properties");
        if (directo.isFile()) {
            return directo;
        }
        File enSubproyecto = new File("proyecto-academico-411-2026-2", "config.properties");
        if (enSubproyecto.isFile()) {
            return enSubproyecto;
        }
        try {
            CodeSource source = ConexionDatabase.class.getProtectionDomain().getCodeSource();
            if (source != null && source.getLocation() != null) {
                File ubicacion = new File(source.getLocation().toURI());
                File actual = ubicacion.isFile() ? ubicacion.getParentFile() : ubicacion;
                for (int i = 0; i < 5 && actual != null; i++) {
                    File candidato = new File(actual, "config.properties");
                    if (candidato.isFile()) {
                        return candidato;
                    }
                    actual = actual.getParentFile();
                }
            }
        } catch (URISyntaxException | SecurityException ignored) {
        }
        return null;
    }

    private static String obtenerValor(Properties properties, String claveProp, String claveEnv) {
        String valor = properties.getProperty(claveProp);
        if (valor == null || valor.trim().isEmpty()) {
            valor = System.getenv(claveEnv);
        }
        return valor != null && !valor.trim().isEmpty() ? valor.trim() : null;
    }

    private static boolean esPasswordPlaceholder(String password) {
        if (password == null || password.isEmpty()) {
            return true;
        }
        String lower = password.toLowerCase();
        return lower.equals("tu_password_aqui") || lower.equals("tu_contraseña_aqui");
    }

    private static void cerrarSilenciosamente(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }
}
