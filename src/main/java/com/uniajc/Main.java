package com.uniajc;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.uniajc.vista.VistaPrincipalSwing;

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
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se conserva el estilo Swing predeterminado.
            }
            new VistaPrincipalSwing().setVisible(true);
        });
    }
}
