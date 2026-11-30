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

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;

/**
 * Vista interactiva Swing para la gestión de Materias.
 */
public class VistaMateriaSwing extends JPanel {

    private static final String[] COLUMNAS = {"ID", "Nombre de Materia", "Créditos"};

    private final ControladorMateria controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;

    private JDialog dialogoFormulario;
    private JTextField campoNombre;
    private JTextField campoCreditos;
    private boolean modoEdicion;
    private Materia materiaSeleccionada;

    public VistaMateriaSwing() {
        this(new ControladorMateria());
    }

    public VistaMateriaSwing(ControladorMateria controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("📚 Gestión de Materias", textoBusqueda, this::buscarMaterias),
                BorderLayout.NORTH);

        modeloTabla = EstiloUniajc.crearModeloSoloLectura(COLUMNAS);
        tabla = EstiloUniajc.crearTablaEstilizada(modeloTabla);
        add(EstiloUniajc.crearContenedorTabla(tabla), BorderLayout.CENTER);
        add(crearPanelBotones(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        JButton btnRegistrar = EstiloUniajc.crearBoton("➕ Registrar", EstiloUniajc.COLOR_EXITO, 145);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        JButton btnEditar = EstiloUniajc.crearBoton("✏ Editar", EstiloUniajc.COLOR_PRIMARIO, 130);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione una materia de la tabla.");
            }
        });

        JButton btnEliminar = EstiloUniajc.crearBoton("🗑 Eliminar", EstiloUniajc.COLOR_ACENTO, 130);
        btnEliminar.addActionListener(e -> eliminarMateria());

        JButton btnRefrescar = EstiloUniajc.crearBoton("🔄 Refrescar", EstiloUniajc.COLOR_NEUTRO, 130);
        btnRefrescar.addActionListener(e -> cargarMaterias());

        panel.add(btnRegistrar);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnRefrescar);
        return panel;
    }

    private void cargarInicialSilencioso() {
        if (EstiloUniajc.hayConexionDisponible()) {
            try {
                poblarTabla(controlador.listarMaterias());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarMaterias() {
        try {
            poblarTabla(controlador.listarMaterias());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar materias: " + ex.getMessage());
        }
    }

    private void buscarMaterias() {
        try {
            poblarTabla(controlador.filtrarMaterias(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al buscar materias: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Materia> materias) {
        modeloTabla.setRowCount(0);
        for (Materia m : materias) {
            modeloTabla.addRow(new Object[]{m.getId(), m.getNombre(), m.getCreditos()});
        }
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;
        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                materiaSeleccionada = controlador.buscarMateriaPorId(id).orElse(null);
                if (materiaSeleccionada == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró la materia seleccionada.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al cargar materia: " + ex.getMessage());
                return;
            }
        } else {
            materiaSeleccionada = new Materia();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "✏ Editar Materia" : "➕ Registrar Materia", 440, 270);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "✏ Actualizar Materia" : "➕ Nueva Materia");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        campoNombre = new JTextField(20);
        campoCreditos = new JTextField(10);

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nombre:", campoNombre);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Créditos (1 - 10):", campoCreditos);

        if (esEdicion && materiaSeleccionada != null) {
            campoNombre.setText(materiaSeleccionada.getNombre());
            campoCreditos.setText(String.valueOf(materiaSeleccionada.getCreditos()));
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(Color.WHITE);

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarMateria());

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 120);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void guardarMateria() {
        try {
            materiaSeleccionada.setNombre(campoNombre.getText().trim());
            String creditosTexto = campoCreditos.getText().trim();
            if (creditosTexto.isEmpty()) {
                EstiloUniajc.mostrarAdvertencia(dialogoFormulario, "Debe ingresar la cantidad de créditos.");
                return;
            }
            int creditos;
            try {
                creditos = Integer.parseInt(creditosTexto);
            } catch (NumberFormatException ex) {
                EstiloUniajc.mostrarAdvertencia(dialogoFormulario, "Los créditos deben ser un número entero entre 1 y 10.");
                return;
            }
            materiaSeleccionada.setCreditos(creditos);

            if (modoEdicion) {
                controlador.actualizarMateria(materiaSeleccionada);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Materia actualizada exitosamente.");
            } else {
                controlador.registrarMateria(materiaSeleccionada);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Materia registrada exitosamente.");
            }

            dialogoFormulario.dispose();
            cargarMaterias();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void eliminarMateria() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione una materia para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la materia seleccionada?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarMateria(id);
                EstiloUniajc.mostrarExito(this, "Materia eliminada correctamente.");
                cargarMaterias();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }
}
