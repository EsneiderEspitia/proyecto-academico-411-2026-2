package com.uniajc.vista;

import java.util.Scanner;

import com.uniajc.db.ConexionDatabase;

/**
 * Menú principal de consola (Scanner) para gestionar todas las entidades del sistema académico.
 */
public class VistaPrincipalConsola {

    private final Scanner scanner;
    private final VistaEstudiante vistaEstudiante;
    private final VistaDocente vistaDocente;
    private final VistaMateria vistaMateria;
    private final VistaGrupo vistaGrupo;
    private final VistaInscripcion vistaInscripcion;
    private final VistaUsuario vistaUsuario;

    public VistaPrincipalConsola() {
        this(new Scanner(System.in));
    }

    public VistaPrincipalConsola(Scanner scanner) {
        this.scanner = scanner;
        this.vistaEstudiante = new VistaEstudiante(scanner);
        this.vistaDocente = new VistaDocente(scanner);
        this.vistaMateria = new VistaMateria(scanner);
        this.vistaGrupo = new VistaGrupo(scanner);
        this.vistaInscripcion = new VistaInscripcion(scanner);
        this.vistaUsuario = new VistaUsuario(scanner);
    }

    public void iniciar() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("SISTEMA ACADÉMICO UNIAJC - MENÚ CONSOLA (SCANNER)");
            System.out.println("1. Gestión de Estudiantes");
            System.out.println("2. Gestión de Docentes");
            System.out.println("3. Gestión de Materias");
            System.out.println("4. Gestión de Grupos");
            System.out.println("5. Gestión de Inscripciones y Calificaciones");
            System.out.println("6. Gestión de Usuarios y Seguridad (SHA-512 / MD5)");
            System.out.println("0. Salir");
            opcion = VistaConsolaHelper.leerEntero(scanner, "Seleccione un módulo: ");

            switch (opcion) {
                case 1 -> vistaEstudiante.mostrarMenu();
                case 2 -> vistaDocente.mostrarMenu();
                case 3 -> vistaMateria.mostrarMenu();
                case 4 -> vistaGrupo.mostrarMenu();
                case 5 -> vistaInscripcion.mostrarMenu();
                case 6 -> vistaUsuario.mostrarMenu();
                case 0 -> {
                    ConexionDatabase.closeConnection();
                    System.out.println("Saliendo del Sistema de Gestión Académica UNIAJC.");
                }
                default -> System.out.println("[!] Opción inválida. Intente nuevamente.");
            }
        } while (opcion != 0);
    }

    public static void main(String[] args) {
        ConexionDatabase.getConnection();
        new VistaPrincipalConsola().iniciar();
    }
}
