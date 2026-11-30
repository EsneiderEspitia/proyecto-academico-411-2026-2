package com.uniajc.vista;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;

/**
 * Vista de consola basada en Scanner para la gestión de Materias.
 */
public class VistaMateria {

    private final Scanner scanner;
    private final ControladorMateria controlador;

    public VistaMateria(Scanner scanner) {
        this(scanner, new ControladorMateria());
    }

    public VistaMateria(Scanner scanner, ControladorMateria controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE MATERIAS (CONSOLA)");
            System.out.println("1. Listar materias");
            System.out.println("2. Buscar materia por ID");
            System.out.println("3. Registrar materia");
            System.out.println("4. Actualizar materia");
            System.out.println("5. Eliminar materia");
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
            List<Materia> materias = controlador.listarMaterias();
            if (materias.isEmpty()) {
                System.out.println("No hay materias registradas.");
                return;
            }
            System.out.println("\nID | Nombre | Créditos");
            System.out.println("----------------------------------------");
            for (Materia m : materias) {
                System.out.printf("%d | %s | %d%n", m.getId(), m.getNombre(), m.getCreditos());
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void buscarPorId() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la materia: ");
        try {
            Optional<Materia> encontrada = controlador.buscarMateriaPorId(id);
            encontrada.ifPresentOrElse(
                    m -> System.out.println("Encontrada: " + m),
                    () -> System.out.println("No se encontró materia con ID " + id + ".")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            String nombre = VistaConsolaHelper.leerTexto(scanner, "Nombre de la materia: ", true);
            int creditos = VistaConsolaHelper.leerEntero(scanner, "Créditos (1 - 10): ");

            Materia nueva = new Materia(nombre, creditos);
            controlador.registrarMateria(nueva);
            VistaConsolaHelper.imprimirExito("Materia registrada con ID " + nueva.getId() + ".");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la materia a actualizar: ");
        try {
            Optional<Materia> existente = controlador.buscarMateriaPorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe materia con ID " + id + ".");
                return;
            }
            Materia m = existente.get();
            m.setNombre(VistaConsolaHelper.leerTextoConDefecto(scanner, "Nombre", m.getNombre()));
            m.setCreditos(VistaConsolaHelper.leerEnteroOpcional(scanner, "Créditos (1 - 10)", m.getCreditos()));

            controlador.actualizarMateria(m);
            VistaConsolaHelper.imprimirExito("Materia actualizada correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la materia a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar la materia con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarMateria(id);
            VistaConsolaHelper.imprimirExito("Materia eliminada.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }
}
