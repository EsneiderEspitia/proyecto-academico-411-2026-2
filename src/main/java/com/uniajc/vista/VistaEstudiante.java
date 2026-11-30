package com.uniajc.vista;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.modelo.Estudiante;

/**
 * Vista de consola basada en Scanner para la gestión de Estudiantes.
 */
public class VistaEstudiante {

    private final Scanner scanner;
    private final ControladorEstudiante controlador;

    public VistaEstudiante(Scanner scanner) {
        this(scanner, new ControladorEstudiante());
    }

    public VistaEstudiante(Scanner scanner, ControladorEstudiante controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE ESTUDIANTES (CONSOLA)");
            System.out.println("1. Listar estudiantes");
            System.out.println("2. Buscar estudiante por ID");
            System.out.println("3. Registrar estudiante");
            System.out.println("4. Actualizar estudiante");
            System.out.println("5. Eliminar estudiante");
            System.out.println("0. Volver al menú principal");
            opcion = VistaConsolaHelper.leerEntero(scanner, "Seleccione una opción: ");

            switch (opcion) {
                case 1 -> listar();
                case 2 -> buscarPorId();
                case 3 -> registrar();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("[!] Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void listar() {
        try {
            List<Estudiante> estudiantes = controlador.listarEstudiantes();
            if (estudiantes.isEmpty()) {
                System.out.println("No hay estudiantes registrados.");
                return;
            }
            System.out.println("\nID | Nombre Completo | Email");
            System.out.println("--------------------------------------------------");
            for (Estudiante e : estudiantes) {
                System.out.printf("%d | %s | %s%n", e.getId(), e.getNombreCompleto(), e.getEmail());
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void buscarPorId() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del estudiante: ");
        try {
            Optional<Estudiante> encontrado = controlador.buscarEstudiantePorId(id);
            encontrado.ifPresentOrElse(
                    e -> System.out.println("Encontrado: " + e),
                    () -> System.out.println("No se encontró estudiante con ID " + id + ".")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            String nombre = VistaConsolaHelper.leerTexto(scanner, "Nombre: ", true);
            String apellido = VistaConsolaHelper.leerTexto(scanner, "Apellido: ", true);
            String email = VistaConsolaHelper.leerTexto(scanner, "Email: ", true);

            Estudiante nuevo = new Estudiante(nombre, apellido, email);
            controlador.registrarEstudiante(nuevo);
            VistaConsolaHelper.imprimirExito("Estudiante registrado con ID " + nuevo.getId() + ".");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del estudiante a actualizar: ");
        try {
            Optional<Estudiante> existente = controlador.buscarEstudiantePorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe estudiante con ID " + id + ".");
                return;
            }
            Estudiante e = existente.get();
            e.setNombre(VistaConsolaHelper.leerTextoConDefecto(scanner, "Nombre", e.getNombre()));
            e.setApellido(VistaConsolaHelper.leerTextoConDefecto(scanner, "Apellido", e.getApellido()));
            e.setEmail(VistaConsolaHelper.leerTextoConDefecto(scanner, "Email", e.getEmail()));

            controlador.actualizarEstudiante(e);
            VistaConsolaHelper.imprimirExito("Estudiante actualizado correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del estudiante a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar al estudiante con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarEstudiante(id);
            VistaConsolaHelper.imprimirExito("Estudiante eliminado.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }
}
