package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.uniajc.db.ConexionDatabase;

/**
 * Constantes visuales y fábricas de componentes reutilizables para las vistas Swing UNIAJC.
 */
public final class EstiloUniajc {

    public static final Color COLOR_PRIMARIO = new Color(41, 128, 185);
    public static final Color COLOR_SECUNDARIO = new Color(236, 240, 241);
    public static final Color COLOR_ACENTO = new Color(231, 76, 60);
    public static final Color COLOR_EXITO = new Color(39, 174, 96);
    public static final Color COLOR_ADVERTENCIA = new Color(243, 156, 18);
    public static final Color COLOR_TEXTO = new Color(44, 62, 80);
    public static final Color COLOR_NEUTRO = new Color(149, 165, 166);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FUENTE_CAMPO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FUENTE_TABLA = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_HEADER_TABLA = new Font("Segoe UI", Font.BOLD, 13);

    private EstiloUniajc() {
    }

    public static JButton crearBoton(String texto, Color color, int ancho) {
        JButton boton = new JButton(texto);
        boton.setFont(FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setOpaque(true);
        boton.setPreferredSize(new Dimension(ancho, 35));
        return boton;
    }

    public static JPanel crearPanelBusqueda(String tituloModulo, JTextField campoBusqueda, Runnable accionBuscar) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panel.setBackground(COLOR_SECUNDARIO);

        JLabel labelTitulo = new JLabel(tituloModulo);
        labelTitulo.setFont(FUENTE_TITULO);
        labelTitulo.setForeground(COLOR_PRIMARIO);

        JLabel labelBusqueda = new JLabel("Filtrar:");
        labelBusqueda.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelBusqueda.setForeground(COLOR_TEXTO);

        campoBusqueda.setFont(FUENTE_CAMPO);
        campoBusqueda.setPreferredSize(new Dimension(210, 32));
        campoBusqueda.addActionListener(e -> accionBuscar.run());

        JButton botonBuscar = crearBoton("Buscar", COLOR_PRIMARIO, 110);
        botonBuscar.addActionListener(e -> accionBuscar.run());

        panel.add(labelTitulo);
        panel.add(new JLabel("   |   "));
        panel.add(labelBusqueda);
        panel.add(campoBusqueda);
        panel.add(botonBuscar);

        return panel;
    }

    public static DefaultTableModel crearModeloSoloLectura(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable crearTablaEstilizada(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setFont(FUENTE_TABLA);
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(new Color(189, 195, 199));
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(174, 214, 241));
        tabla.setSelectionForeground(COLOR_TEXTO);

        tabla.getTableHeader().setFont(FUENTE_HEADER_TABLA);
        tabla.getTableHeader().setBackground(COLOR_PRIMARIO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        return tabla;
    }

    public static JPanel crearContenedorTabla(JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_SECUNDARIO);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARIO, 2));
        scrollPane.setPreferredSize(new Dimension(800, 380));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    public static JDialog crearDialogoModal(Component owner, String titulo, int ancho, int alto) {
        Window parentWindow = SwingUtilities.getWindowAncestor(owner);
        JDialog dialogo = new JDialog(parentWindow instanceof JFrame ? (JFrame) parentWindow : null, titulo, true);
        dialogo.setSize(ancho, alto);
        dialogo.setLocationRelativeTo(owner);
        return dialogo;
    }

    public static void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, String etiqueta, JComponent campo) {
        JLabel label = new JLabel(etiqueta);
        label.setFont(FUENTE_ETIQUETA);
        label.setForeground(COLOR_TEXTO);
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(label, gbc);

        campo.setFont(FUENTE_CAMPO);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(campo, gbc);

        gbc.gridy++;
    }

    public static GridBagConstraints crearGbcFormulario() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        return gbc;
    }

    public static boolean hayConexionDisponible() {
        return ConexionDatabase.estaConectado();
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarAdvertencia(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    public static void mostrarExito(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void seleccionarEnCombo(JComboBox<ComboItem> combo, int idBuscado) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == idBuscado) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    /**
     * Elemento auxiliar para poblar selectores JComboBox con par (ID, Texto).
     */
    public static class ComboItem {
        private final int id;
        private final String texto;

        public ComboItem(int id, String texto) {
            this.id = id;
            this.texto = texto;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return texto;
        }
    }
}
