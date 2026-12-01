package com.uniajc.vista;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

/**
 * Vista de consola basada en Scanner para gestión de Usuarios y autenticación (SHA-512 / MD5).
 */
public class VistaUsuario {

    private final Scanner scanner;
    private final ControladorUsuario controlador;

    public VistaUsuario(Scanner scanner) {
        this(scanner, new ControladorUsuario());
    }

    public VistaUsuario(Scanner scanner, ControladorUsuario controlador) {
        this.scanner = scanner;
        this.controlador = controlador;
    }

    public void mostrarMenu() {
        int opcion;
        do {
            VistaConsolaHelper.imprimirTitulo("MÓDULO DE USUARIOS Y SEGURIDAD (SHA-512 / MD5)");
            System.out.println("1. Listar usuarios");
            System.out.println("2. Registrar usuario con contraseña hasheada");
            System.out.println("3. Verificar autenticación (Login)");
            System.out.println("4. Actualizar usuario / contraseña");
            System.out.println("5. Eliminar usuario");
            System.out.println("0. Volver al menú principal");
            opcion = VistaConsolaHelper.leerEntero(scanner, "Seleccione una opción: ");

            switch (opcion) {
                case 1 -> listar();
                case 2 -> registrar();
                case 3 -> autenticar();
                case 4 -> actualizar();
                case 5 -> eliminar();
                case 0 -> System.out.println("Volviendo al menú principal...");
                default -> System.out.println("[!] Opción inválida.");
            }
        } while (opcion != 0);
    }

    private void listar() {
        try {
            List<Usuario> usuarios = controlador.listarUsuarios();
            if (usuarios.isEmpty()) {
                System.out.println("No hay usuarios registrados.");
                return;
            }
            System.out.println("\nID | Usuario | Nombre | Rol | Algoritmo | Activo");
            System.out.println("------------------------------------------------------------------");
            for (Usuario u : usuarios) {
                System.out.printf("%d | %s | %s | %s | %s | %s%n",
                        u.getId(), u.getUsername(), u.getNombreCompleto(), u.getRol(), u.getAlgoritmo(),
                        u.isActivo() ? "Sí" : "No");
            }
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void registrar() {
        try {
            String username = VistaConsolaHelper.leerTexto(scanner, "Usuario: ", true);
            String nombre = VistaConsolaHelper.leerTexto(scanner, "Nombre completo: ", true);
            String email = VistaConsolaHelper.leerTexto(scanner, "Email: ", true);
            String password = VistaConsolaHelper.leerTexto(scanner, "Contraseña (mín. 6 caracteres): ", true);
            String algoritmo = VistaConsolaHelper.leerTextoConDefecto(scanner, "Algoritmo (SHA-512 / MD5)",
                    SeguridadHash.ALGORITMO_SHA512);
            String rol = VistaConsolaHelper.leerTextoConDefecto(scanner, "Rol (ADMIN/DOCENTE/ESTUDIANTE)", "ADMIN");

            Usuario nuevo = new Usuario(username, nombre, email, null, algoritmo, rol);
            controlador.registrarUsuario(nuevo, password);
            VistaConsolaHelper.imprimirExito("Usuario registrado con ID " + nuevo.getId()
                    + " (hash " + nuevo.getAlgoritmo() + ").");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void autenticar() {
        try {
            String username = VistaConsolaHelper.leerTexto(scanner, "Usuario: ", true);
            String password = VistaConsolaHelper.leerTexto(scanner, "Contraseña: ", true);
            Optional<Usuario> auth = controlador.autenticar(username, password);
            auth.ifPresentOrElse(
                    u -> VistaConsolaHelper.imprimirExito("Autenticación exitosa: " + u.getNombreCompleto()
                            + " [" + u.getRol() + ", " + u.getAlgoritmo() + "]"),
                    () -> System.out.println("[!] Credenciales incorrectas o usuario inactivo.")
            );
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void actualizar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del usuario a actualizar: ");
        try {
            Optional<Usuario> existente = controlador.buscarUsuarioPorId(id);
            if (existente.isEmpty()) {
                System.out.println("No existe usuario con ID " + id + ".");
                return;
            }
            Usuario u = existente.get();
            u.setUsername(VistaConsolaHelper.leerTextoConDefecto(scanner, "Usuario", u.getUsername()));
            u.setNombreCompleto(VistaConsolaHelper.leerTextoConDefecto(scanner, "Nombre completo", u.getNombreCompleto()));
            u.setEmail(VistaConsolaHelper.leerTextoConDefecto(scanner, "Email", u.getEmail()));
            u.setRol(VistaConsolaHelper.leerTextoConDefecto(scanner, "Rol", u.getRol()));
            u.setAlgoritmo(VistaConsolaHelper.leerTextoConDefecto(scanner, "Algoritmo (SHA-512 / MD5)", u.getAlgoritmo()));
            String nuevaPass = VistaConsolaHelper.leerTexto(scanner, "Nueva contraseña (Enter para mantener actual): ", false);

            controlador.actualizarUsuario(u, nuevaPass);
            VistaConsolaHelper.imprimirExito("Usuario actualizado correctamente.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }

    private void eliminar() {
        int id = VistaConsolaHelper.leerEntero(scanner, "ID del usuario a eliminar: ");
        if (!VistaConsolaHelper.confirmar(scanner, "¿Confirma eliminar al usuario con ID " + id + "?")) {
            return;
        }
        try {
            controlador.eliminarUsuario(id);
            VistaConsolaHelper.imprimirExito("Usuario eliminado.");
        } catch (Exception e) {
            VistaConsolaHelper.imprimirError(e.getMessage());
        }
    }
}
