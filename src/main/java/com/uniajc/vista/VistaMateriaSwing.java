package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.MateriaController;
import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;

public class VistaMateriaSwing extends JPanel {
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(220, 38, 38);
    private static final Color VERDE = new Color(22, 163, 74);
    private static final Color FONDO = new Color(248, 250, 252);

    private final MateriaController controller =
            new MateriaController(new MateriaService(new MateriaDao()));

    private final DefaultTableModel modelo =
            new DefaultTableModel(new Object[]{"ID", "Nombre", "Creditos"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private JTable tabla;
    private JTextField busqueda;
    private JDialog dialogo;
    private JTextField nombre;
    private JSpinner creditos;
    private boolean modoEdicion;
    private Materia seleccionada;

    public VistaMateriaSwing() {
        setLayout(new BorderLayout(12, 12));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(crearBusqueda(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearAcciones(), BorderLayout.SOUTH);
        cargar();
    }

    private JPanel crearBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panel.setBackground(FONDO);
        panel.add(new JLabel("Buscar materia:"));
        busqueda = new JTextField(28);
        busqueda.setPreferredSize(new Dimension(280, 34));
        busqueda.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        busqueda.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(148, 163, 184)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(busqueda);
        JButton buscar = boton("Buscar", AZUL);
        buscar.addActionListener(event -> cargar());
        panel.add(buscar);
        return panel;
    }

    private JScrollPane crearTabla() {
        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setOpaque(true);
        tabla.setFillsViewportHeight(true);
        tabla.setGridColor(new Color(226, 232, 240));
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabla.getTableHeader().setOpaque(true);
        tabla.getTableHeader().setBackground(new Color(226, 232, 240));
        return new JScrollPane(tabla);
    }

    private JPanel crearAcciones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        panel.setBackground(FONDO);
        JButton nuevo = boton("Nuevo", VERDE);
        JButton editar = boton("Editar", AZUL);
        JButton eliminar = boton("Eliminar", ROJO);
        JButton actualizar = boton("Actualizar", new Color(71, 85, 105));
        nuevo.addActionListener(event -> abrirNuevo());
        editar.addActionListener(event -> abrirEdicion());
        eliminar.addActionListener(event -> eliminarSeleccionada());
        actualizar.addActionListener(event -> cargar());
        panel.add(nuevo);
        panel.add(editar);
        panel.add(eliminar);
        panel.add(actualizar);
        return panel;
    }

    private JButton boton(String texto, Color color) {
        JButton boton = new JButton(texto);
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker()),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setFocusPainted(false);
        boton.setPreferredSize(new Dimension(110, 34));
        return boton;
    }

    private void cargar() {
        try {
            modelo.setRowCount(0);
            String filtro = busqueda.getText().trim().toLowerCase();
            for (Materia materia : controller.obtenerTodas()) {
                if (filtro.isEmpty() || materia.getNombre().toLowerCase().contains(filtro)) {
                    modelo.addRow(new Object[]{
                            materia.getId(), materia.getNombre(), materia.getCreditos()
                    });
                }
            }
        } catch (RuntimeException error) {
            mostrarError(error);
        }
    }

    private void abrirNuevo() {
        seleccionada = null;
        modoEdicion = false;
        crearDialogo("Registrar materia");
        nombre.setText("");
        creditos.setValue(1);
        dialogo.setVisible(true);
    }

    private void abrirEdicion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una materia.", "Aviso",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(fila, 0);
        seleccionada = controller.buscarPorId(id).orElse(null);
        if (seleccionada == null) {
            mostrarError(new IllegalArgumentException("La materia seleccionada ya no existe."));
            cargar();
            return;
        }
        modoEdicion = true;
        crearDialogo("Editar materia");
        nombre.setText(seleccionada.getNombre());
        creditos.setValue(seleccionada.getCreditos());
        dialogo.setVisible(true);
    }

    private void crearDialogo(String titulo) {
        dialogo = new JDialog((java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                titulo, true);
        dialogo.setSize(420, 240);
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        nombre = new JTextField(24);
        creditos = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));

        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Nombre:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(nombre, c);
        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        panel.add(new JLabel("Creditos:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {{
            add(creditos);
        }}, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton guardar = boton("Guardar", VERDE);
        JButton cancelar = boton("Cancelar", new Color(100, 116, 139));
        guardar.addActionListener(event -> guardar());
        cancelar.addActionListener(event -> dialogo.dispose());
        botones.add(cancelar);
        botones.add(guardar);

        dialogo.setLayout(new BorderLayout());
        dialogo.add(panel, BorderLayout.CENTER);
        dialogo.add(botones, BorderLayout.SOUTH);
    }

    private void guardar() {
        try {
            int cantidad = (Integer) creditos.getValue();
            if (modoEdicion) {
                seleccionada.setNombre(nombre.getText());
                seleccionada.setCreditos(cantidad);
                controller.actualizar(seleccionada);
            } else {
                controller.registrar(new Materia(0, nombre.getText(), cantidad));
            }
            dialogo.dispose();
            cargar();
            JOptionPane.showMessageDialog(this, "Operacion realizada correctamente.",
                    "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException error) {
            mostrarError(error);
        }
    }

    private void eliminarSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una materia.", "Aviso",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(fila, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Desea eliminar la materia seleccionada?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                controller.eliminar(id);
                cargar();
            } catch (RuntimeException error) {
                mostrarError(error);
            }
        }
    }

    private void mostrarError(RuntimeException error) {
        JOptionPane.showMessageDialog(this, error.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
