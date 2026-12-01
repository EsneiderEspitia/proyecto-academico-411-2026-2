package com.uniajc.vista;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.modelo.Docente;

/**
 * Vista de consola basada en Scanner para la gestión de Docentes.
 */
public class VistaDocente {

    private final Scanner scanner;
    private final ControladorDocente controlador;

    public VistaDocente(Scanner scanner) {
        this(scanner, new ControladorDocente());
    }

    public VistaDocente(Scanner scanner, ControladorDocente controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE DOCENTES (CONSOLA)");
            System.out.println("1. Listar docentes");
            System.out.println("2. Buscar docente por ID");
            System.out.println("3. Registrar docente");
            System.out.println("4. Actualizar docente");
            System.out.println("5. Eliminar docente");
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
            List<Docente> docentes = controlador.listarDocentes();
            if (docentes.isEmpty()) {
                System.out.println("No hay docentes registrados.");
                return;
            }
            System.out.println("\nID | Nombre | Especialidad | Email");
            System.out.println("----------------------------------------------------------");
            for (Docente d : docentes) {
                System.out.printf("%d | %s | %s | %s%n", d.getId(), d.getNombre(), d.getEspecialidad(), d.getEmail());
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void buscarPorId() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del docente: ");
        try {
            Optional<Docente> encontrado = controlador.buscarDocentePorId(id);
            encontrado.ifPresentOrElse(
                    d -> System.out.println("Encontrado: " + d),
                    () -> System.out.println("No se encontró docente con ID " + id + ".")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            String nombre = VistaConsolaHelper.leerTexto(scanner, "Nombre: ", true);
            String especialidad = VistaConsolaHelper.leerTexto(scanner, "Especialidad: ", true);
            String email = VistaConsolaHelper.leerTexto(scanner, "Email: ", true);

            Docente nuevo = new Docente(nombre, especialidad, email);
            controlador.registrarDocente(nuevo);
            VistaConsolaHelper.imprimirExito("Docente registrado con ID " + nuevo.getId() + ".");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del docente a actualizar: ");
        try {
            Optional<Docente> existente = controlador.buscarDocentePorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe docente con ID " + id + ".");
                return;
            }
            Docente d = existente.get();
            d.setNombre(VistaConsolaHelper.leerTextoConDefecto(scanner, "Nombre", d.getNombre()));
            d.setEspecialidad(VistaConsolaHelper.leerTextoConDefecto(scanner, "Especialidad", d.getEspecialidad()));
            d.setEmail(VistaConsolaHelper.leerTextoConDefecto(scanner, "Email", d.getEmail()));

            controlador.actualizarDocente(d);
            VistaConsolaHelper.imprimirExito("Docente actualizado correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del docente a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar al docente con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarDocente(id);
            VistaConsolaHelper.imprimirExito("Docente eliminado.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }
}
