package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.servicios.InscripcionService;
import com.uniajc.vista.EstiloUniajc.ComboItem;

/**
 * Vista interactiva Swing para la gestión académica de Inscripciones y Calificaciones.
 * Sigue la guía de diseño institucional de la UNIAJC y delega en ControladorInscripcion.
 */
public class VistaInscripcionSwing extends JPanel implements ActionListener {

    private static final String[] COLUMNAS = {
            "ID", "ID Estudiante", "Estudiante", "ID Grupo", "Grupo / Materia", "Nota Final", "Estado"
    };

    private final ControladorInscripcion controlador;

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;
    private JButton botonRegistrar;
    private JButton botonEditar;
    private JButton botonCalificarSp;
    private JButton botonEliminar;

    private JDialog dialogoFormulario;
    private JComboBox<ComboItem> comboEstudiantes;
    private JComboBox<ComboItem> comboGrupos;
    private JTextField campoNotaFinal;
    private JComboBox<String> comboEstado;
    private boolean modoEdicion;
    private boolean soloLectura;
    private Inscripcion inscripcionSeleccionada;

    public VistaInscripcionSwing() {
        this(new ControladorInscripcion());
    }

    public VistaInscripcionSwing(InscripcionService inscripcionService) {
        this(new ControladorInscripcion(inscripcionService));
    }

    public VistaInscripcionSwing(ControladorInscripcion controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda(
                "Gestión de Inscripciones y Calificaciones", textoBusqueda, this::buscarInscripciones),
                BorderLayout.NORTH);

        modeloTabla = EstiloUniajc.crearModeloSoloLectura(COLUMNAS);
        tabla = EstiloUniajc.crearTablaEstilizada(modeloTabla);
        EstiloUniajc.aplicarBadgeEstado(tabla, 6);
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

        botonRegistrar = EstiloUniajc.crearBoton("Inscribir Alumno", EstiloUniajc.COLOR_EXITO, 145);
        botonRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        botonEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 100);
        botonEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione una inscripción de la tabla.");
            }
        });

        botonCalificarSp = EstiloUniajc.crearBoton("Calificar (SP)", EstiloUniajc.COLOR_ADVERTENCIA, 130);
        botonCalificarSp.addActionListener(e -> calificarRapidoConProcedimiento());

        botonEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 105);
        botonEliminar.addActionListener(e -> eliminarInscripcion());

        JButton botonExportar = EstiloUniajc.crearBoton("Exportar CSV", new Color(13, 148, 136), 120);
        botonExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "inscripciones_uniajc"));

        JButton botonActualizar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 110);
        botonActualizar.addActionListener(e -> cargarInscripciones());

        panel.add(botonRegistrar);
        panel.add(botonEditar);
        panel.add(botonCalificarSp);
        panel.add(botonEliminar);
        panel.add(botonExportar);
        panel.add(botonActualizar);

        return panel;
    }

    public void setSoloLectura(boolean soloLectura) {
        this.soloLectura = soloLectura;
        botonRegistrar.setVisible(!soloLectura);
        botonEditar.setVisible(!soloLectura);
        botonCalificarSp.setVisible(!soloLectura);
        botonEliminar.setVisible(!soloLectura);
    }

    private void cargarInicialSilencioso() {
        if (EstiloUniajc.hayConexionDisponible()) {
            try {
                poblarTabla(controlador.listarInscripciones());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarInscripciones() {
        try {
            poblarTabla(controlador.filtrarInscripciones(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar inscripciones: " + ex.getMessage());
        }
    }

    private void buscarInscripciones() {
        try {
            poblarTabla(controlador.filtrarInscripciones(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al filtrar: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Inscripcion> lista) {
        modeloTabla.setRowCount(0);
        for (Inscripcion ins : lista) {
            String notaStr = (ins.getFinalGrade() != null) ? String.format("%.2f", ins.getFinalGrade()) : "Sin Calificar";
            modeloTabla.addRow(new Object[]{
                    ins.getId(),
                    ins.getIdEstudiante(),
                    (ins.getNombreEstudiante() != null) ? ins.getNombreEstudiante() : "Estudiante #" + ins.getIdEstudiante(),
                    ins.getIdGrupo(),
                    (ins.getDetalleGrupo() != null) ? ins.getDetalleGrupo() : "Grupo #" + ins.getIdGrupo(),
                    notaStr,
                    ins.getStatus()
            });
        }
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;

        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                inscripcionSeleccionada = controlador.buscarInscripcionPorId(id).orElse(null);
                if (inscripcionSeleccionada == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró el registro seleccionado.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error: " + ex.getMessage());
                return;
            }
        } else {
            inscripcionSeleccionada = new Inscripcion();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "✏ Calificar / Editar Inscripción" : "➕ Matricular Estudiante en Grupo", 520, 360);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "✏ Actualizar Calificación / Inscripción" : "➕ Nueva Matrícula Académica");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        comboEstudiantes = new JComboBox<>();
        comboGrupos = new JComboBox<>();
        cargarComboEstudiantes();
        cargarComboGrupos();

        campoNotaFinal = new JTextField(10);
        comboEstado = new JComboBox<>(new String[]{"ACTIVO", "APROBADO", "REPROBADO", "CANCELADO"});

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Estudiante:", comboEstudiantes);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Grupo Ofertado:", comboGrupos);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nota Final (0.0 - 5.0):", campoNotaFinal);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Estado:", comboEstado);

        gbc.gridwidth = 2;
        gbc.gridx = 0;

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(Color.WHITE);

        JButton botonGuardar = EstiloUniajc.crearBoton("Guardar Matrícula", EstiloUniajc.COLOR_EXITO, 160);
        botonGuardar.addActionListener(e -> guardarInscripcion());

        JButton botonCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 130);
        botonCancelar.addActionListener(e -> dialogoFormulario.dispose());

        panelBotones.add(botonGuardar);
        panelBotones.add(botonCancelar);
        panelFormulario.add(panelBotones, gbc);

        if (esEdicion && inscripcionSeleccionada != null) {
            EstiloUniajc.seleccionarEnCombo(comboEstudiantes, inscripcionSeleccionada.getIdEstudiante());
            EstiloUniajc.seleccionarEnCombo(comboGrupos, inscripcionSeleccionada.getIdGrupo());
            if (inscripcionSeleccionada.getFinalGrade() != null) {
                campoNotaFinal.setText(String.valueOf(inscripcionSeleccionada.getFinalGrade()));
            }
            comboEstado.setSelectedItem(inscripcionSeleccionada.getStatus());
        }

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void cargarComboEstudiantes() {
        comboEstudiantes.removeAllItems();
        List<Map<String, Object>> estudiantes = controlador.obtenerEstudiantesDisponibles();
        for (Map<String, Object> map : estudiantes) {
            int id = (int) map.get("id");
            comboEstudiantes.addItem(new ComboItem(id, id + " - " + map.get("nombre")));
        }
    }

    private void cargarComboGrupos() {
        comboGrupos.removeAllItems();
        List<Map<String, Object>> grupos = controlador.obtenerGruposDisponibles();
        for (Map<String, Object> map : grupos) {
            int id = (int) map.get("id");
            comboGrupos.addItem(new ComboItem(id, id + " - " + map.get("descripcion")));
        }
    }

    private void guardarInscripcion() {
        try {
            ComboItem estudianteItem = (ComboItem) comboEstudiantes.getSelectedItem();
            ComboItem grupoItem = (ComboItem) comboGrupos.getSelectedItem();

            if (estudianteItem == null || grupoItem == null) {
                EstiloUniajc.mostrarAdvertencia(dialogoFormulario, "Debe seleccionar un estudiante y un grupo.");
                return;
            }

            inscripcionSeleccionada.setIdEstudiante(estudianteItem.getId());
            inscripcionSeleccionada.setIdGrupo(grupoItem.getId());

            String notaTexto = campoNotaFinal.getText().trim();
            if (!notaTexto.isEmpty()) {
                try {
                    double nota = Double.parseDouble(notaTexto.replace(",", "."));
                    inscripcionSeleccionada.setFinalGrade(nota);
                } catch (NumberFormatException e) {
                    EstiloUniajc.mostrarAdvertencia(dialogoFormulario, "La calificación debe ser un valor numérico (ej: 4.5).");
                    return;
                }
            } else {
                inscripcionSeleccionada.setFinalGrade(null);
            }

            inscripcionSeleccionada.setStatus((String) comboEstado.getSelectedItem());

            if (modoEdicion) {
                controlador.actualizarInscripcion(inscripcionSeleccionada);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Inscripción actualizada exitosamente.");
            } else {
                controlador.registrarInscripcion(inscripcionSeleccionada);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Estudiante matriculado exitosamente.");
            }

            dialogoFormulario.dispose();
            cargarInscripciones();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void calificarRapidoConProcedimiento() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione una inscripción para calificar.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
        String input = JOptionPane.showInputDialog(this,
                "Ingrese la nota final (0.0 - 5.0) para ejecutar sp_registrar_calificacion:",
                "Calificar Inscripción #" + id, JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        try {
            double nota = Double.parseDouble(input.trim().replace(",", "."));
            controlador.calificarInscripcion(id, nota);
            EstiloUniajc.mostrarExito(this, "Calificación registrada mediante procedimiento almacenado.");
            cargarInscripciones();
        } catch (NumberFormatException ex) {
            EstiloUniajc.mostrarAdvertencia(this, "La calificación debe ser un valor numérico (ej: 4.2).");
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(this, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al calificar: " + ex.getMessage());
        }
    }

    private void eliminarInscripcion() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione una fila para eliminar.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar la inscripción seleccionada?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarInscripcion(id);
                EstiloUniajc.mostrarExito(this, "Inscripción eliminada correctamente.");
                cargarInscripciones();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
    }
}
