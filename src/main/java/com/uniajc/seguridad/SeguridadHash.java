package com.uniajc.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/**
 * Utilidad criptográfica para generar y verificar hashes de contraseñas
 * utilizando los algoritmos SHA-512 (por defecto) o MD5.
 */
public final class SeguridadHash {

    public static final String ALGORITMO_SHA512 = "SHA-512";
    public static final String ALGORITMO_MD5 = "MD5";

    private SeguridadHash() {
    }

    public static String hashSha512(String textoPlano) {
        return generarHash(textoPlano, ALGORITMO_SHA512);
    }

    public static String hashMd5(String textoPlano) {
        return generarHash(textoPlano, ALGORITMO_MD5);
    }

    public static String generarHash(String textoPlano, String algoritmo) {
        if (textoPlano == null || textoPlano.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede ser nula ni vacía.");
        }
        String alg = normalizarAlgoritmo(algoritmo);
        try {
            MessageDigest md = MessageDigest.getInstance(alg);
            byte[] digest = md.digest(textoPlano.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo de hash no soportado: " + alg, e);
        }
    }

    public static boolean verificar(String textoPlano, String hashAlmacenado, String algoritmo) {
        if (textoPlano == null || textoPlano.isEmpty() || hashAlmacenado == null || hashAlmacenado.isBlank()) {
            return false;
        }
        String calculado = generarHash(textoPlano, algoritmo);
        byte[] a = calculado.getBytes(StandardCharsets.UTF_8);
        byte[] b = hashAlmacenado.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }

    public static String normalizarAlgoritmo(String algoritmo) {
        if (algoritmo == null || algoritmo.isBlank()) {
            return ALGORITMO_SHA512;
        }
        String limpio = algoritmo.trim().toUpperCase(Locale.ROOT);
        if (ALGORITMO_SHA512.equals(limpio) || "SHA512".equals(limpio)) {
            return ALGORITMO_SHA512;
        }
        if (ALGORITMO_MD5.equals(limpio)) {
            return ALGORITMO_MD5;
        }
        throw new IllegalArgumentException("Algoritmo no permitido. Use SHA-512 o MD5.");
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
