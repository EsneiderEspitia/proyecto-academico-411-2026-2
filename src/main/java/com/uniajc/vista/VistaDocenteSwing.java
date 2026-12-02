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

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.modelo.Docente;

/**
 * Vista interactiva Swing para la gestión de Docentes.
 */
public class VistaDocenteSwing extends JPanel {

    private static final String[] COLUMNAS = {"ID", "Nombre", "Especialidad", "Correo"};

    private final ControladorDocente controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;

    private JButton btnRegistrar;
    private JButton btnEditar;
    private JButton btnEliminar;

    private JDialog dialogoFormulario;
    private JTextField campoNombre;
    private JTextField campoEspecialidad;
    private JTextField campoEmail;
    private boolean modoEdicion;
    private boolean soloLectura;
    private Docente docenteSeleccionado;

    public VistaDocenteSwing() {
        this(new ControladorDocente());
    }

    public VistaDocenteSwing(ControladorDocente controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("Gestión de Docentes", textoBusqueda, this::buscarDocentes),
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

        btnRegistrar = EstiloUniajc.crearBoton("Nuevo Docente", EstiloUniajc.COLOR_EXITO, 140);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        btnEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 110);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione un docente de la tabla.");
            }
        });

        btnEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 110);
        btnEliminar.addActionListener(e -> eliminarDocente());

        JButton btnExportar = EstiloUniajc.crearBoton("Exportar CSV", EstiloUniajc.COLOR_ADVERTENCIA, 125);
        btnExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "docentes_uniajc"));

        JButton btnRefrescar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnRefrescar.addActionListener(e -> cargarDocentes());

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
                poblarTabla(controlador.listarDocentes());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarDocentes() {
        try {
            poblarTabla(controlador.filtrarDocentes(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar docentes: " + ex.getMessage());
        }
    }

    private void buscarDocentes() {
        try {
            poblarTabla(controlador.filtrarDocentes(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al buscar docentes: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Docente> docentes) {
        modeloTabla.setRowCount(0);
        for (Docente d : docentes) {
            modeloTabla.addRow(new Object[]{d.getId(), d.getNombre(), d.getEspecialidad(), d.getEmail()});
        }
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;
        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                docenteSeleccionado = controlador.buscarDocentePorId(id).orElse(null);
                if (docenteSeleccionado == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró el docente seleccionado.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al cargar docente: " + ex.getMessage());
                return;
            }
        } else {
            docenteSeleccionado = new Docente();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "Editar Docente" : "Registrar Docente", 460, 320);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "Actualizar Datos del Docente" : "Nuevo Docente");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        campoNombre = new JTextField(20);
        campoEspecialidad = new JTextField(20);
        campoEmail = new JTextField(20);

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nombre:", campoNombre);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Especialidad:", campoEspecialidad);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Correo:", campoEmail);

        if (esEdicion && docenteSeleccionado != null) {
            campoNombre.setText(docenteSeleccionado.getNombre());
            campoEspecialidad.setText(docenteSeleccionado.getEspecialidad());
            campoEmail.setText(docenteSeleccionado.getEmail());
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        panelBotones.setBackground(Color.WHITE);

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarDocente());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void guardarDocente() {
        try {
            docenteSeleccionado.setNombre(campoNombre.getText().trim());
            docenteSeleccionado.setEspecialidad(campoEspecialidad.getText().trim());
            docenteSeleccionado.setEmail(campoEmail.getText().trim());

            if (modoEdicion) {
                controlador.actualizarDocente(docenteSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Docente actualizado exitosamente.");
            } else {
                controlador.registrarDocente(docenteSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Docente registrado exitosamente.");
            }

            dialogoFormulario.dispose();
            cargarDocentes();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void eliminarDocente() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione un docente para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el docente seleccionado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarDocente(id);
                EstiloUniajc.mostrarExito(this, "Docente eliminado correctamente.");
                cargarDocentes();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }
}
