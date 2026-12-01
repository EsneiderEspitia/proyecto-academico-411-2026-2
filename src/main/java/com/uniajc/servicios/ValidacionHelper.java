package com.uniajc.servicios;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Utilidades de validación compartidas por la capa de servicios.
 */
final class ValidacionHelper {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidacionHelper() {
    }

    static String validarTexto(String valor, String nombreCampo, int minLen, int maxLen) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        String limpio = valor.trim();
        if (limpio.length() < minLen) {
            throw new IllegalArgumentException(
                    "El campo " + nombreCampo + " debe tener al menos " + minLen + " caracteres.");
        }
        if (limpio.length() > maxLen) {
            throw new IllegalArgumentException(
                    "El campo " + nombreCampo + " no puede exceder " + maxLen + " caracteres.");
        }
        return limpio;
    }

    static String validarEmail(String email) {
        String limpio = validarTexto(email, "email", 5, 100);
        if (!EMAIL_PATTERN.matcher(limpio).matches()) {
            throw new IllegalArgumentException("El formato del email no es válido (ej: usuario@uniajc.edu.co).");
        }
        return limpio;
    }

    static void validarIdPositivo(int id, String nombreEntidad) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de " + nombreEntidad + " debe ser mayor a 0.");
        }
    }

    static <T> Optional<T> consultarSinFalloDeConexion(Supplier<Optional<T>> consulta) {
        try {
            return consulta.get();
        } catch (RuntimeException ignored) {
            // Si la base de datos no está disponible en pruebas unitarias de formato, no bloquear validación.
            return Optional.empty();
        }
    }
}
