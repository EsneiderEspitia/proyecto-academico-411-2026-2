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
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;

/**
 * Vista interactiva Swing para la gestión de Materias académicas.
 */
public class VistaMateriaSwing extends JPanel {

    private static final String[] COLUMNAS = {"ID", "Nombre de Materia", "Créditos"};

    private final ControladorMateria controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;

    private JButton btnRegistrar;
    private JButton btnEditar;
    private JButton btnEliminar;

    private JDialog dialogoFormulario;
    private JTextField campoNombre;
    private JSpinner spinnerCreditos;
    private boolean modoEdicion;
    private boolean soloLectura;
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
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("Gestión de Materias", textoBusqueda, this::buscarMaterias),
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

        btnRegistrar = EstiloUniajc.crearBoton("Nueva Materia", EstiloUniajc.COLOR_EXITO, 140);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        btnEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 110);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione una materia de la tabla.");
            }
        });

        btnEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 110);
        btnEliminar.addActionListener(e -> eliminarMateria());

        JButton btnExportar = EstiloUniajc.crearBoton("Exportar CSV", EstiloUniajc.COLOR_ADVERTENCIA, 125);
        btnExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "materias_uniajc"));

        JButton btnRefrescar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnRefrescar.addActionListener(e -> cargarMaterias());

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
                poblarTabla(controlador.listarMaterias());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarMaterias() {
        try {
            poblarTabla(controlador.filtrarMaterias(textoBusqueda.getText()));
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
                esEdicion ? "Editar Materia" : "Registrar Materia", 450, 280);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "Actualizar Materia" : "Nueva Materia Académica");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        campoNombre = new JTextField(20);
        spinnerCreditos = new JSpinner(new SpinnerNumberModel(
                3, MateriaService.CREDITOS_MINIMOS, MateriaService.CREDITOS_MAXIMOS, 1));

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nombre:", campoNombre);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Créditos (1 - 10):", spinnerCreditos);

        if (esEdicion && materiaSeleccionada != null) {
            campoNombre.setText(materiaSeleccionada.getNombre());
            int creditos = Math.max(MateriaService.CREDITOS_MINIMOS,
                    Math.min(MateriaService.CREDITOS_MAXIMOS, materiaSeleccionada.getCreditos()));
            spinnerCreditos.setValue(creditos);
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBotones.setBackground(Color.WHITE);

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarMateria());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void guardarMateria() {
        try {
            materiaSeleccionada.setNombre(campoNombre.getText().trim());
            materiaSeleccionada.setCreditos((Integer) spinnerCreditos.getValue());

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
