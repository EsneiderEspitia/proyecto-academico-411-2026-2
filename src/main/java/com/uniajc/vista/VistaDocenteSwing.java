package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.DocenteController;
import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;
import com.uniajc.servicios.DocenteService;

public class VistaDocenteSwing extends JPanel {
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color ROJO = new Color(220, 38, 38);
    private static final Color VERDE = new Color(22, 163, 74);
    private static final Color FONDO = new Color(248, 250, 252);

    private final DocenteController controller =
            new DocenteController(new DocenteService(new DocenteDao()));

    private final DefaultTableModel modelo =
            new DefaultTableModel(new Object[]{"ID", "Nombre", "Especialidad", "Correo"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private JTable tabla;
    private JTextField busqueda;
    private JDialog dialogo;
    private JTextField nombre;
    private JTextField especialidad;
    private JTextField email;
    private boolean modoEdicion;
    private Docente seleccionado;

    public VistaDocenteSwing() {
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
        panel.add(new JLabel("Buscar docente:"));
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
        eliminar.addActionListener(event -> eliminarSeleccionado());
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
            for (Docente docente : controller.obtenerTodos()) {
                if (filtro.isEmpty()
                        || docente.getNombre().toLowerCase().contains(filtro)
                        || docente.getEspecialidad().toLowerCase().contains(filtro)
                        || docente.getEmail().toLowerCase().contains(filtro)) {
                    modelo.addRow(new Object[]{
                            docente.getId(), docente.getNombre(),
                            docente.getEspecialidad(), docente.getEmail()
                    });
                }
            }
        } catch (RuntimeException error) {
            mostrarError(error);
        }
    }

    private void abrirNuevo() {
        seleccionado = null;
        modoEdicion = false;
        crearDialogo("Registrar docente");
        nombre.setText("");
        especialidad.setText("");
        email.setText("");
        dialogo.setVisible(true);
    }

    private void abrirEdicion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un docente.", "Aviso",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(fila, 0);
        seleccionado = controller.buscarPorId(id).orElse(null);
        if (seleccionado == null) {
            mostrarError(new IllegalArgumentException("El docente seleccionado ya no existe."));
            cargar();
            return;
        }
        modoEdicion = true;
        crearDialogo("Editar docente");
        nombre.setText(seleccionado.getNombre());
        especialidad.setText(seleccionado.getEspecialidad());
        email.setText(seleccionado.getEmail());
        dialogo.setVisible(true);
    }

    private void crearDialogo(String titulo) {
        dialogo = new JDialog((java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                titulo, true);
        dialogo.setSize(460, 300);
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        nombre = new JTextField(24);
        especialidad = new JTextField(24);
        email = new JTextField(24);

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        panel.add(new JLabel("Nombre:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(nombre, c);
        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        panel.add(new JLabel("Especialidad:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(especialidad, c);
        c.gridx = 0; c.gridy = 2; c.weightx = 0;
        panel.add(new JLabel("Correo:"), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(email, c);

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
            if (modoEdicion) {
                seleccionado.setNombre(nombre.getText());
                seleccionado.setEspecialidad(especialidad.getText());
                seleccionado.setEmail(email.getText());
                controller.actualizar(seleccionado);
            } else {
                controller.registrar(new Docente(0, nombre.getText(),
                        especialidad.getText(), email.getText()));
            }
            dialogo.dispose();
            cargar();
            JOptionPane.showMessageDialog(this, "Operacion realizada correctamente.",
                    "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (RuntimeException error) {
            mostrarError(error);
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un docente.", "Aviso",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (Integer) modelo.getValueAt(fila, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "Desea eliminar el docente seleccionado?", "Confirmar",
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
