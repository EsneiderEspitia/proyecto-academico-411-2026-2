package com.uniajc;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.uniajc.vista.VistaPrincipalSwing;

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