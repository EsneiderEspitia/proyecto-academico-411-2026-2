package com.uniajc.vista;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.modelo.Grupo;

/**
 * Vista de consola basada en Scanner para la gestión de Grupos académicos.
 */
public class VistaGrupo {

    private final Scanner scanner;
    private final ControladorGrupo controlador;

    public VistaGrupo(Scanner scanner) {
        this(scanner, new ControladorGrupo());
    }

    public VistaGrupo(Scanner scanner, ControladorGrupo controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE GRUPOS (CONSOLA)");
            System.out.println("1. Listar grupos");
            System.out.println("2. Buscar grupo por ID");
            System.out.println("3. Registrar grupo");
            System.out.println("4. Actualizar grupo");
            System.out.println("5. Eliminar grupo");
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
            List<Grupo> grupos = controlador.listarGrupos();
            if (grupos.isEmpty()) {
                System.out.println("No hay grupos registrados.");
                return;
            }
            System.out.println("\nID | Materia | Docente | Aula | Horario");
            System.out.println("----------------------------------------------------------------------");
            for (Grupo g : grupos) {
                String materia = g.getNombreMateria() != null ? g.getNombreMateria() : "ID " + g.getIdMateria();
                String docente = g.getNombreDocente() != null ? g.getNombreDocente() : "ID " + g.getIdDocente();
                System.out.printf("%d | %s | %s | %s | %s%n", g.getId(), materia, docente, g.getAula(), g.getHorario());
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void buscarPorId() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del grupo: ");
        try {
            Optional<Grupo> encontrado = controlador.buscarGrupoPorId(id);
            encontrado.ifPresentOrElse(
                    g -> System.out.println("Encontrado: " + g),
                    () -> System.out.println("No se encontró grupo con ID " + id + ".")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            mostrarOpciones("Materias disponibles", controlador.obtenerMateriasDisponibles(), "nombre");
            int idMateria = VistaConsolaHelper.leerEntero(scanner, "ID de Materia: ");

            mostrarOpciones("Docentes disponibles", controlador.obtenerDocentesDisponibles(), "nombre");
            int idDocente = VistaConsolaHelper.leerEntero(scanner, "ID de Docente: ");

            String aula = VistaConsolaHelper.leerTexto(scanner, "Aula: ", true);
            String horario = VistaConsolaHelper.leerTexto(scanner, "Horario: ", true);

            Grupo nuevo = new Grupo(idMateria, idDocente, aula, horario);
            controlador.registrarGrupo(nuevo);
            VistaConsolaHelper.imprimirExito("Grupo registrado con ID " + nuevo.getId() + ".");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del grupo a actualizar: ");
        try {
            Optional<Grupo> existente = controlador.buscarGrupoPorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe grupo con ID " + id + ".");
                return;
            }
            Grupo g = existente.get();
            mostrarOpciones("Materias disponibles", controlador.obtenerMateriasDisponibles(), "nombre");
            g.setIdMateria(VistaConsolaHelper.leerEnteroOpcional(scanner, "ID Materia", g.getIdMateria()));

            mostrarOpciones("Docentes disponibles", controlador.obtenerDocentesDisponibles(), "nombre");
            g.setIdDocente(VistaConsolaHelper.leerEnteroOpcional(scanner, "ID Docente", g.getIdDocente()));

            g.setAula(VistaConsolaHelper.leerTextoConDefecto(scanner, "Aula", g.getAula()));
            g.setHorario(VistaConsolaHelper.leerTextoConDefecto(scanner, "Horario", g.getHorario()));

            controlador.actualizarGrupo(g);
            VistaConsolaHelper.imprimirExito("Grupo actualizado correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del grupo a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar el grupo con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarGrupo(id);
            VistaConsolaHelper.imprimirExito("Grupo eliminado.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void mostrarOpciones(String titulo, List<Map<String, Object>> items, String claveTexto) {
        if (items.isEmpty()) {
            return;
        }
        System.out.println("\n--- " + titulo + " ---");
        for (Map<String, Object> item : items) {
            System.out.println("  [" + item.get("id") + "] " + item.get(claveTexto));
        }
    }
}
