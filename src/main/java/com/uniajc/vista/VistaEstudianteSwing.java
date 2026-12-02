package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.modelo.Estudiante;

/**
 * Vista interactiva Swing para la gestión de Estudiantes.
 */
public class VistaEstudianteSwing extends JPanel {

    private static final String[] COLUMNAS = {"ID", "Nombre", "Apellido", "Email"};

    private final ControladorEstudiante controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;
    private JButton btnRegistrar;
    private JButton btnEditar;
    private JButton btnEliminar;

    private JDialog dialogoFormulario;
    private JTextField campoNombre;
    private JTextField campoApellido;
    private JTextField campoEmail;
    private boolean modoEdicion;
    private boolean soloLectura;
    private Estudiante estudianteSeleccionado;

    public VistaEstudianteSwing() {
        this(new ControladorEstudiante());
    }

    public VistaEstudianteSwing(ControladorEstudiante controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("Gestión de Estudiantes", textoBusqueda, this::buscarEstudiantes),
                BorderLayout.NORTH);

        modeloTabla = EstiloUniajc.crearModeloSoloLectura(COLUMNAS);
        tabla = EstiloUniajc.crearTablaEstilizada(modeloTabla);
        EstiloUniajc.habilitarDobleClic(tabla, () -> {
            if (!soloLectura) {
                mostrarDialogoRegistro(true);
            }
        });
        add(EstiloUniajc.crearContenedorTabla(tabla), BorderLayout.CENTER);
        add(crearPanelBotones(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        panel.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        btnRegistrar = EstiloUniajc.crearBoton("Nuevo Estudiante", EstiloUniajc.COLOR_EXITO, 150);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        btnEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 110);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione un estudiante de la tabla.");
            }
        });

        btnEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 110);
        btnEliminar.addActionListener(e -> eliminarEstudiante());

        JButton btnExportar = EstiloUniajc.crearBoton("Exportar CSV", EstiloUniajc.COLOR_ADVERTENCIA, 125);
        btnExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "estudiantes_uniajc"));

        JButton btnRefrescar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnRefrescar.addActionListener(e -> cargarEstudiantes());

        panel.add(btnRegistrar);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnExportar);
        panel.add(btnRefrescar);
        return panel;
    }

    public void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
        btnRegistrar.setVisible(!soloLectura);
        btnEditar.setVisible(!soloLectura);
        btnEliminar.setVisible(!soloLectura);
    }

    private void cargarInicialSilencioso() {
        if (EstiloUniajc.hayConexionDisponible()) {
            try {
                poblarTabla(controlador.listarEstudiantes());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarEstudiantes() {
        try {
            poblarTabla(controlador.filtrarEstudiantes(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar estudiantes: " + ex.getMessage());
        }
    }

    private void buscarEstudiantes() {
        try {
            poblarTabla(controlador.filtrarEstudiantes(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al buscar estudiantes: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Estudiante> estudiantes) {
        modeloTabla.setRowCount(0);
        for (Estudiante e : estudiantes) {
            modeloTabla.addRow(new Object[]{e.getId(), e.getNombre(), e.getApellido(), e.getEmail()});
        }
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;
        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                estudianteSeleccionado = controlador.buscarEstudiantePorId(id).orElse(null);
                if (estudianteSeleccionado == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró el estudiante seleccionado.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al cargar estudiante: " + ex.getMessage());
                return;
            }
        } else {
            estudianteSeleccionado = new Estudiante();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "✏ Editar Estudiante" : "➕ Registrar Estudiante", 450, 310);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "✏ Actualizar Datos del Estudiante" : "➕ Nuevo Estudiante");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        campoNombre = new JTextField(20);
        campoApellido = new JTextField(20);
        campoEmail = new JTextField(20);

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nombre:", campoNombre);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Apellido:", campoApellido);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Email:", campoEmail);

        if (esEdicion && estudianteSeleccionado != null) {
            campoNombre.setText(estudianteSeleccionado.getNombre());
            campoApellido.setText(estudianteSeleccionado.getApellido());
            campoEmail.setText(estudianteSeleccionado.getEmail());
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(Color.WHITE);

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarEstudiante());

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 120);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void guardarEstudiante() {
        try {
            estudianteSeleccionado.setNombre(campoNombre.getText().trim());
            estudianteSeleccionado.setApellido(campoApellido.getText().trim());
            estudianteSeleccionado.setEmail(campoEmail.getText().trim());

            if (modoEdicion) {
                controlador.actualizarEstudiante(estudianteSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Estudiante actualizado exitosamente.");
            } else {
                controlador.registrarEstudiante(estudianteSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Estudiante registrado exitosamente.");
            }

            dialogoFormulario.dispose();
            cargarEstudiantes();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void eliminarEstudiante() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione un estudiante para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el estudiante seleccionado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarEstudiante(id);
                EstiloUniajc.mostrarExito(this, "Estudiante eliminado correctamente.");
                cargarEstudiantes();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }
}
