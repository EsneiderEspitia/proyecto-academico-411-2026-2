package com.uniajc.vista;

import java.util.Scanner;

/**
 * Utilidades compartidas para lectura segura y formato en las vistas de consola (Scanner).
 */
public final class VistaConsolaHelper {

    private VistaConsolaHelper() {
    }

    public static void imprimirTitulo(String titulo) {
        System.out.println("\n==================================================");
        System.out.println("  " + titulo);
        System.out.println("==================================================");
    }

    public static int leerEntero(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String linea = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("[!] Ingrese un número entero válido.");
            }
        }
    }

    public static Integer leerEnteroOpcional(Scanner scanner, String prompt, int valorActual) {
        while (true) {
            System.out.print(prompt + " [" + valorActual + "]: ");
            String linea = scanner.nextLine().trim();
            if (linea.isEmpty()) {
                return valorActual;
            }
            try {
                return Integer.parseInt(linea);
            } catch (NumberFormatException e) {
                System.out.println("[!] Ingrese un número entero válido o presione Enter para conservar el actual.");
            }
        }
    }

    public static Double leerDoubleOpcional(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String linea = scanner.nextLine().trim();
            if (linea.isEmpty()) {
                return null;
            }
            try {
                return Double.parseDouble(linea.replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("[!] Ingrese un número decimal válido (ej: 4.5) o deje vacío.");
            }
        }
    }

    public static String leerTexto(Scanner scanner, String prompt, boolean obligatorio) {
        while (true) {
            System.out.print(prompt);
            String valor = scanner.nextLine().trim();
            if (!obligatorio || !valor.isEmpty()) {
                return valor;
            }
            System.out.println("[!] Este campo no puede estar vacío.");
        }
    }

    public static String leerTextoConDefecto(Scanner scanner, String prompt, String actual) {
        System.out.print(prompt + " [" + (actual != null ? actual : "") + "]: ");
        String valor = scanner.nextLine().trim();
        return valor.isEmpty() ? actual : valor;
    }

    public static boolean confirmar(Scanner scanner, String prompt) {
        System.out.print(prompt + " (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();
        return respuesta.equals("s") || respuesta.equals("si") || respuesta.equals("sí");
    }

    public static void imprimirExito(String mensaje) {
        System.out.println("[OK] " + mensaje);
    }

    public static void imprimirError(String mensaje) {
        System.out.println("[ERROR] " + mensaje);
    }
}
