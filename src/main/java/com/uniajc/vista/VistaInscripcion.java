package com.uniajc.vista;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.modelo.Inscripcion;

/**
 * Vista de consola basada en Scanner para la gestión de Inscripciones y Calificaciones.
 */
public class VistaInscripcion {

    private final Scanner scanner;
    private final ControladorInscripcion controlador;

    public VistaInscripcion(Scanner scanner) {
        this(scanner, new ControladorInscripcion());
    }

    public VistaInscripcion(Scanner scanner, ControladorInscripcion controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE INSCRIPCIONES (CONSOLA)");
            System.out.println("1. Listar inscripciones");
            System.out.println("2. Buscar inscripción por ID");
            System.out.println("3. Matricular estudiante en grupo");
            System.out.println("4. Calificar / actualizar inscripción");
            System.out.println("5. Calificar rápido (Procedimiento almacenado)");
            System.out.println("6. Eliminar inscripción");
            System.out.println("0. Volver al menú principal");
            opcion = VistaConsolaHelper.leerEntero(scanner, "Seleccione una opción: ");

            switch (opcion) {
                case 1 -> listar();
                case 2 -> buscarPorId();
                case 3 -> registrar();
                case 4 -> actualizar();
                case 5 -> calificarConProcedimiento();
                case 6 -> eliminar();
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("[!] Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void listar() {
        try {
            List<Inscripcion> lista = controlador.listarInscripciones();
            if (lista.isEmpty()) {
                System.out.println("No hay inscripciones registradas.");
                return;
            }
            System.out.println("\nID | Estudiante | Grupo | Nota | Estado");
            System.out.println("--------------------------------------------------------------------------");
            for (Inscripcion i : lista) {
                String est = i.getNombreEstudiante() != null ? i.getNombreEstudiante() : "ID " + i.getIdEstudiante();
                String grp = i.getDetalleGrupo() != null ? i.getDetalleGrupo() : "ID " + i.getIdGrupo();
                String nota = i.getFinalGrade() != null ? String.format("%.2f", i.getFinalGrade()) : "Sin Calificar";
                System.out.printf("%d | %s | %s | %s | %s%n", i.getId(), est, grp, nota, i.getStatus());
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void buscarPorId() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la inscripción: ");
        try {
            Optional<Inscripcion> encontrada = controlador.buscarInscripcionPorId(id);
            encontrada.ifPresentOrElse(
                    i -> System.out.println("Encontrada: " + i),
                    () -> System.out.println("No se encontró inscripción con ID " + id + ".")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            mostrarOpciones("Estudiantes disponibles", controlador.obtenerEstudiantesDisponibles(), "nombre");
            int idEstudiante = VistaConsolaHelper.leerEntero(scanner, "ID de Estudiante: ");

            mostrarOpciones("Grupos disponibles", controlador.obtenerGruposDisponibles(), "descripcion");
            int idGrupo = VistaConsolaHelper.leerEntero(scanner, "ID de Grupo: ");

            Double nota = VistaConsolaHelper.leerDoubleOpcional(scanner, "Nota Final (0.0 - 5.0, Enter para omitir): ");

            Inscripcion nueva = new Inscripcion(idEstudiante, idGrupo);
            nueva.setFinalGrade(nota);
            controlador.registrarInscripcion(nueva);
            VistaConsolaHelper.imprimirExito("Inscripción registrada con ID " + nueva.getId() + ".");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la inscripción a actualizar: ");
        try {
            Optional<Inscripcion> existente = controlador.buscarInscripcionPorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe inscripción con ID " + id + ".");
                return;
            }
            Inscripcion ins = existente.get();
            ins.setIdEstudiante(VistaConsolaHelper.leerEnteroOpcional(scanner, "ID Estudiante", ins.getIdEstudiante()));
            ins.setIdGrupo(VistaConsolaHelper.leerEnteroOpcional(scanner, "ID Grupo", ins.getIdGrupo()));
            Double nuevaNota = VistaConsolaHelper.leerDoubleOpcional(
                    scanner, "Nueva Nota (0.0 - 5.0, Enter para dejar sin calificación): ");
            ins.setFinalGrade(nuevaNota);
            ins.setStatus(VistaConsolaHelper.leerTextoConDefecto(
                    scanner, "Estado (ACTIVO/APROBADO/REPROBADO/CANCELADO)", ins.getStatus()));

            controlador.actualizarInscripcion(ins);
            VistaConsolaHelper.imprimirExito("Inscripción actualizada correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void calificarConProcedimiento() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la inscripción a calificar: ");
        Double nota = VistaConsolaHelper.leerDoubleOpcional(scanner, "Nota Final (0.0 - 5.0): ");
        if (nota == null) {
            System.out.println("[!] Debe ingresar una calificación válida.");
            return;
        }
        try {
            controlador.calificarInscripcion(id, nota);
            VistaConsolaHelper.imprimirExito("Calificación actualizada mediante procedimiento almacenado.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID de la inscripción a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar la inscripción con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarInscripcion(id);
            VistaConsolaHelper.imprimirExito("Inscripción eliminada.");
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
