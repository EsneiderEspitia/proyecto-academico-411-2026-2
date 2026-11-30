package com.uniajc.seguridad;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias para la utilidad criptográfica SeguridadHash (SHA-512 y MD5).
 */
public class SeguridadHashTest {

    @Test
    @DisplayName("SHA-512 debe producir hash hexadecimal de 128 caracteres y verificarse correctamente")
    public void testSha512() {
        String hash = SeguridadHash.hashSha512("admin123");
        assertEquals(128, hash.length());
        assertNotEquals("admin123", hash);
        assertTrue(SeguridadHash.verificar("admin123", hash, "SHA-512"));
        assertFalse(SeguridadHash.verificar("incorrecta", hash, "SHA-512"));
    }

    @Test
    @DisplayName("MD5 debe producir hash hexadecimal de 32 caracteres y verificarse correctamente")
    public void testMd5() {
        String hash = SeguridadHash.hashMd5("claveSegura");
        assertEquals(32, hash.length());
        assertTrue(SeguridadHash.verificar("claveSegura", hash, "MD5"));
        assertFalse(SeguridadHash.verificar("otraClave", hash, "MD5"));
    }

    @Test
    @DisplayName("Debe rechazar contraseñas vacías o algoritmos no soportados")
    public void testEntradasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> SeguridadHash.hashSha512(""));
        assertThrows(IllegalArgumentException.class, () -> SeguridadHash.hashMd5(null));
        assertThrows(IllegalArgumentException.class, () -> SeguridadHash.generarHash("abc123", "AES"));
    }
}
