package com.uniajc;

import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.vista.VistaLoginSwing;
import com.uniajc.vista.VistaPrincipalConsola;
import com.uniajc.vista.VistaPrincipalSwing;

/**
 * Punto de entrada principal para la aplicación del Sistema de Gestión Académica UNIAJC.
 * Inicia la interfaz gráfica Swing por defecto, o la interfaz de consola Scanner con --consola.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  SISTEMA DE GESTIÓN ACADÉMICA - UNIAJC (PA411)   ");
        System.out.println("  Arquitectura MVC + Base de Datos PostgreSQL    ");
        System.out.println("==================================================");

        System.out.println("Verificando conexión con PostgreSQL (Supabase)...");
        ConexionDatabase.getConnection();

        boolean modoConsola = Arrays.stream(args)
                .anyMatch(arg -> "--consola".equalsIgnoreCase(arg) || "--cli".equalsIgnoreCase(arg));

        if (modoConsola || GraphicsEnvironment.isHeadless()) {
            new VistaPrincipalConsola().iniciar();
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(ConexionDatabase::closeConnection));

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            VistaLoginSwing login = new VistaLoginSwing();
            login.setVisible(true);
            if (login.isAccesoPermitido()) {
                VistaPrincipalSwing ventana = new VistaPrincipalSwing(login.getUsuarioAutenticado());
                ventana.setVisible(true);
            } else {
                ConexionDatabase.closeConnection();
            }
        });
    }
}
