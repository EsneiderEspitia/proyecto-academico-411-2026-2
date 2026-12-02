package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

import com.uniajc.db.ConexionDatabase;

/**
 * Sistema visual y utilidades reutilizables para las vistas Swing UNIAJC.
 */
public final class EstiloUniajc {

    public static final Color COLOR_PRIMARIO = new Color(30, 64, 175);
    public static final Color COLOR_PRIMARIO_CLARO = new Color(37, 99, 235);
    public static final Color COLOR_SECUNDARIO = new Color(248, 250, 252);
    public static final Color COLOR_SUPERFICIE = Color.WHITE;
    public static final Color COLOR_BORDE = new Color(226, 232, 240);
    public static final Color COLOR_ACENTO = new Color(220, 38, 38);
    public static final Color COLOR_EXITO = new Color(22, 163, 74);
    public static final Color COLOR_ADVERTENCIA = new Color(217, 119, 6);
    public static final Color COLOR_TEXTO = new Color(30, 41, 59);
    public static final Color COLOR_TEXTO_SUAVE = new Color(100, 116, 139);
    public static final Color COLOR_NEUTRO = new Color(71, 85, 105);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FUENTE_ETIQUETA = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FUENTE_CAMPO = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_BOTON = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FUENTE_TABLA = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_HEADER_TABLA = new Font("Segoe UI", Font.BOLD, 13);

    private EstiloUniajc() {
    }

    public static JButton crearBoton(String texto, Color color, int ancho) {
        JButton boton = new JButton(texto);
        boton.setUI(new BasicButtonUI());
        boton.setFont(FUENTE_BOTON);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(ancho, 36));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(color.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (boton.isEnabled()) {
                    boton.setBackground(color);
                }
            }
        });
        return boton;
    }

    public static JPanel crearPanelBusqueda(String tituloModulo, JTextField campoBusqueda, Runnable accionBuscar) {
        JPanel contenedor = new JPanel(new BorderLayout(12, 8));
        contenedor.setBackground(COLOR_SUPERFICIE);
        contenedor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        JLabel labelTitulo = new JLabel(tituloModulo);
        labelTitulo.setFont(FUENTE_TITULO);
        labelTitulo.setForeground(COLOR_PRIMARIO);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setBackground(COLOR_SUPERFICIE);

        JLabel labelBusqueda = new JLabel("Filtrar:");
        labelBusqueda.setFont(FUENTE_ETIQUETA);
        labelBusqueda.setForeground(COLOR_TEXTO_SUAVE);

        campoBusqueda.setFont(FUENTE_CAMPO);
        campoBusqueda.setPreferredSize(new Dimension(240, 34));
        campoBusqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        campoBusqueda.addActionListener(e -> accionBuscar.run());
        campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accionBuscar.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accionBuscar.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accionBuscar.run();
            }
        });

        JButton botonBuscar = crearBoton("Buscar", COLOR_PRIMARIO_CLARO, 95);
        botonBuscar.addActionListener(e -> accionBuscar.run());

        derecha.add(labelBusqueda);
        derecha.add(campoBusqueda);
        derecha.add(botonBuscar);

        contenedor.add(labelTitulo, BorderLayout.WEST);
        contenedor.add(derecha, BorderLayout.EAST);
        return contenedor;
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
        tabla.setRowHeight(30);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setSelectionForeground(COLOR_TEXTO);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_HEADER_TABLA);
        header.setBackground(new Color(226, 232, 240));
        header.setForeground(Color.BLACK);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setFont(FUENTE_HEADER_TABLA);
                label.setBackground(new Color(226, 232, 240));
                label.setForeground(Color.BLACK);
                label.setOpaque(true);
                label.setHorizontalAlignment(SwingConstants.LEFT);
                label.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, new Color(203, 213, 225)),
                        BorderFactory.createEmptyBorder(0, 8, 0, 8)));
                return label;
            }
        });

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!isSelected) {
                    comp.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    comp.setForeground(COLOR_TEXTO);
                }
                return comp;
            }
        });
        return tabla;
    }

    public static void aplicarBadgeEstado(JTable tabla, int columnaEstado) {
        tabla.getColumnModel().getColumn(columnaEstado).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String estado = value != null ? value.toString().trim().toUpperCase() : "";
                if (!isSelected) {
                    switch (estado) {
                        case "APROBADO" -> {
                            label.setBackground(new Color(220, 252, 231));
                            label.setForeground(new Color(21, 128, 61));
                        }
                        case "REPROBADO" -> {
                            label.setBackground(new Color(254, 226, 226));
                            label.setForeground(new Color(185, 28, 28));
                        }
                        case "ACTIVO" -> {
                            label.setBackground(new Color(219, 234, 254));
                            label.setForeground(new Color(29, 78, 216));
                        }
                        case "CANCELADO" -> {
                            label.setBackground(new Color(241, 245, 249));
                            label.setForeground(new Color(71, 85, 105));
                        }
                        default -> {
                            label.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                            label.setForeground(COLOR_TEXTO);
                        }
                    }
                }
                return label;
            }
        });
    }

    public static void habilitarDobleClic(JTable tabla, Runnable accion) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    accion.run();
                }
            }
        });
    }

    public static JPanel crearContenedorTabla(JTable tabla) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(COLOR_SECUNDARIO);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));
        scrollPane.setPreferredSize(new Dimension(800, 380));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    public static JPanel crearTarjetaKpi(String titulo, JLabel valorLabel, String subtitulo, Color acento) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 6));
        tarjeta.setBackground(COLOR_SUPERFICIE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_BORDE),
                        BorderFactory.createMatteBorder(3, 0, 0, 0, acento)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitulo.setForeground(COLOR_TEXTO_SUAVE);

        valorLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valorLabel.setForeground(COLOR_TEXTO);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(COLOR_TEXTO_SUAVE);

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(COLOR_SUPERFICIE);
        cuerpo.add(lblTitulo);
        cuerpo.add(Box.createVerticalStrut(4));
        cuerpo.add(valorLabel);
        cuerpo.add(Box.createVerticalStrut(2));
        cuerpo.add(lblSub);

        tarjeta.add(cuerpo, BorderLayout.CENTER);
        return tarjeta;
    }

    public static void exportarTablaCsv(Component parent, JTable tabla, String nombreSugerido) {
        TableModel model = tabla.getModel();
        if (model.getRowCount() == 0) {
            mostrarAdvertencia(parent, "No hay registros visibles para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(nombreSugerido + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Archivo CSV (*.csv)", "csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = chooser.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".csv")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".csv");
        }
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            writer.write('\uFEFF');
            for (int c = 0; c < model.getColumnCount(); c++) {
                if (c > 0) {
                    writer.write(',');
                }
                writer.write(escaparCsv(model.getColumnName(c)));
            }
            writer.newLine();
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < model.getColumnCount(); c++) {
                    if (c > 0) {
                        writer.write(',');
                    }
                    Object val = model.getValueAt(r, c);
                    writer.write(escaparCsv(val != null ? val.toString() : ""));
                }
                writer.newLine();
            }
            mostrarExito(parent, "Reporte exportado en:\n" + destino.getAbsolutePath());
        } catch (IOException ex) {
            mostrarError(parent, "No se pudo exportar el archivo CSV: " + ex.getMessage());
        }
    }

    private static String escaparCsv(String texto) {
        String limpio = texto.replace("\"", "\"\"");
        if (limpio.contains(",") || limpio.contains("\"") || limpio.contains("\n")) {
            return "\"" + limpio + "\"";
        }
        return limpio;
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
