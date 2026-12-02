package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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

import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.modelo.Grupo;
import com.uniajc.vista.EstiloUniajc.ComboItem;

/**
 * Vista interactiva Swing para la gestión de Grupos académicos.
 */
public class VistaGrupoSwing extends JPanel {

    private static final String[] COLUMNAS = {
            "ID", "ID Materia", "Materia", "ID Docente", "Docente", "Aula", "Horario"
    };

    private final ControladorGrupo controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;
    private JButton btnRegistrar;
    private JButton btnEditar;
    private JButton btnEliminar;

    private JDialog dialogoFormulario;
    private JComboBox<ComboItem> comboMaterias;
    private JComboBox<ComboItem> comboDocentes;
    private JTextField campoAula;
    private JTextField campoHorario;
    private boolean modoEdicion;
    private boolean soloLectura;
    private Grupo grupoSeleccionado;

    public VistaGrupoSwing() {
        this(new ControladorGrupo());
    }

    public VistaGrupoSwing(ControladorGrupo controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("Gestión de Grupos Académicos", textoBusqueda, this::buscarGrupos),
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

        btnRegistrar = EstiloUniajc.crearBoton("Nuevo Grupo", EstiloUniajc.COLOR_EXITO, 135);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        btnEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 110);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione un grupo de la tabla.");
            }
        });

        btnEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 110);
        btnEliminar.addActionListener(e -> eliminarGrupo());

        JButton btnExportar = EstiloUniajc.crearBoton("Exportar CSV", EstiloUniajc.COLOR_ADVERTENCIA, 125);
        btnExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "grupos_uniajc"));

        JButton btnRefrescar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 115);
        btnRefrescar.addActionListener(e -> cargarGrupos());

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
                poblarTabla(controlador.listarGrupos());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarGrupos() {
        try {
            poblarTabla(controlador.filtrarGrupos(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar grupos: " + ex.getMessage());
        }
    }

    private void buscarGrupos() {
        try {
            poblarTabla(controlador.filtrarGrupos(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al buscar grupos: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Grupo> grupos) {
        modeloTabla.setRowCount(0);
        for (Grupo g : grupos) {
            modeloTabla.addRow(new Object[]{
                    g.getId(),
                    g.getIdMateria(),
                    g.getNombreMateria() != null ? g.getNombreMateria() : "Materia #" + g.getIdMateria(),
                    g.getIdDocente(),
                    g.getNombreDocente() != null ? g.getNombreDocente() : "Docente #" + g.getIdDocente(),
                    g.getAula(),
                    g.getHorario()
            });
        }
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;
        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                grupoSeleccionado = controlador.buscarGrupoPorId(id).orElse(null);
                if (grupoSeleccionado == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró el grupo seleccionado.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al cargar grupo: " + ex.getMessage());
                return;
            }
        } else {
            grupoSeleccionado = new Grupo();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "✏ Editar Grupo" : "➕ Registrar Grupo", 510, 350);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "✏ Actualizar Oferta de Grupo" : "➕ Nuevo Grupo Académico");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        comboMaterias = new JComboBox<>();
        comboDocentes = new JComboBox<>();
        cargarComboMaterias();
        cargarComboDocentes();

        campoAula = new JTextField(20);
        campoHorario = new JTextField(20);

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Materia:", comboMaterias);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Docente:", comboDocentes);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Aula:", campoAula);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Horario:", campoHorario);

        if (esEdicion && grupoSeleccionado != null) {
            EstiloUniajc.seleccionarEnCombo(comboMaterias, grupoSeleccionado.getIdMateria());
            EstiloUniajc.seleccionarEnCombo(comboDocentes, grupoSeleccionado.getIdDocente());
            campoAula.setText(grupoSeleccionado.getAula());
            campoHorario.setText(grupoSeleccionado.getHorario());
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(Color.WHITE);

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarGrupo());

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 120);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void cargarComboMaterias() {
        comboMaterias.removeAllItems();
        try {
            List<Map<String, Object>> materias = controlador.obtenerMateriasDisponibles();
            for (Map<String, Object> map : materias) {
                int id = (int) map.get("id");
                comboMaterias.addItem(new ComboItem(id, id + " - " + map.get("nombre")));
            }
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar materias: " + ex.getMessage());
        }
    }

    private void cargarComboDocentes() {
        comboDocentes.removeAllItems();
        try {
            List<Map<String, Object>> docentes = controlador.obtenerDocentesDisponibles();
            for (Map<String, Object> map : docentes) {
                int id = (int) map.get("id");
                comboDocentes.addItem(new ComboItem(id, id + " - " + map.get("nombre")));
            }
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar docentes: " + ex.getMessage());
        }
    }

    private void guardarGrupo() {
        try {
            ComboItem materiaItem = (ComboItem) comboMaterias.getSelectedItem();
            ComboItem docenteItem = (ComboItem) comboDocentes.getSelectedItem();
            if (materiaItem == null || docenteItem == null) {
                EstiloUniajc.mostrarAdvertencia(dialogoFormulario, "Debe seleccionar una materia y un docente.");
                return;
            }

            grupoSeleccionado.setIdMateria(materiaItem.getId());
            grupoSeleccionado.setIdDocente(docenteItem.getId());
            grupoSeleccionado.setAula(campoAula.getText().trim());
            grupoSeleccionado.setHorario(campoHorario.getText().trim());

            if (modoEdicion) {
                controlador.actualizarGrupo(grupoSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Grupo actualizado exitosamente.");
            } else {
                controlador.registrarGrupo(grupoSeleccionado);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Grupo registrado exitosamente.");
            }

            dialogoFormulario.dispose();
            cargarGrupos();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void eliminarGrupo() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione un grupo para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el grupo seleccionado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarGrupo(id);
                EstiloUniajc.mostrarExito(this, "Grupo eliminado correctamente.");
                cargarGrupos();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }
}
