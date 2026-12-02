package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

/**
 * Vista Swing para administración de Usuarios y verificación de contraseñas con hash SHA-512 / MD5.
 */
public class VistaUsuarioSwing extends JPanel {

    private static final String[] COLUMNAS = {
            "ID", "Usuario", "Nombre Completo", "Email", "Algoritmo", "Hash", "Rol", "Activo"
    };

    private final ControladorUsuario controlador;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField textoBusqueda;

    private JDialog dialogoFormulario;
    private JTextField campoUsername;
    private JTextField campoNombre;
    private JTextField campoEmail;
    private JPasswordField campoPassword;
    private JComboBox<String> comboAlgoritmo;
    private JComboBox<String> comboRol;
    private JCheckBox checkActivo;
    private boolean modoEdicion;
    private Usuario usuarioSeleccionado;

    public VistaUsuarioSwing() {
        this(new ControladorUsuario());
    }

    public VistaUsuarioSwing(ControladorUsuario controlador) {
        this.controlador = controlador;
        initComponents();
        cargarInicialSilencioso();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        textoBusqueda = new JTextField(22);
        add(EstiloUniajc.crearPanelBusqueda("Usuarios y Seguridad (SHA-512 / MD5)", textoBusqueda, this::buscarUsuarios),
                BorderLayout.NORTH);

        modeloTabla = EstiloUniajc.crearModeloSoloLectura(COLUMNAS);
        tabla = EstiloUniajc.crearTablaEstilizada(modeloTabla);
        EstiloUniajc.habilitarDobleClic(tabla, () -> mostrarDialogoRegistro(true));
        add(EstiloUniajc.crearContenedorTabla(tabla), BorderLayout.CENTER);
        add(crearPanelBotones(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        panel.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        JButton btnRegistrar = EstiloUniajc.crearBoton("Nuevo Usuario", EstiloUniajc.COLOR_EXITO, 135);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistro(false));

        JButton btnEditar = EstiloUniajc.crearBoton("Editar", EstiloUniajc.COLOR_PRIMARIO_CLARO, 100);
        btnEditar.addActionListener(e -> {
            if (tabla.getSelectedRow() >= 0) {
                mostrarDialogoRegistro(true);
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Seleccione un usuario de la tabla.");
            }
        });

        JButton btnVerificar = EstiloUniajc.crearBoton("Probar Login", EstiloUniajc.COLOR_ADVERTENCIA, 125);
        btnVerificar.addActionListener(e -> mostrarDialogoVerificarLogin());

        JButton btnEliminar = EstiloUniajc.crearBoton("Eliminar", EstiloUniajc.COLOR_ACENTO, 105);
        btnEliminar.addActionListener(e -> eliminarUsuario());

        JButton btnExportar = EstiloUniajc.crearBoton("Exportar CSV", new Color(13, 148, 136), 120);
        btnExportar.addActionListener(e -> EstiloUniajc.exportarTablaCsv(this, tabla, "usuarios_uniajc"));

        JButton btnRefrescar = EstiloUniajc.crearBoton("Actualizar", EstiloUniajc.COLOR_NEUTRO, 110);
        btnRefrescar.addActionListener(e -> cargarUsuarios());

        panel.add(btnRegistrar);
        panel.add(btnEditar);
        panel.add(btnVerificar);
        panel.add(btnEliminar);
        panel.add(btnExportar);
        panel.add(btnRefrescar);
        return panel;
    }

    private void cargarInicialSilencioso() {
        if (EstiloUniajc.hayConexionDisponible()) {
            try {
                poblarTabla(controlador.listarUsuarios());
            } catch (Exception ignored) {
                modeloTabla.setRowCount(0);
            }
        }
    }

    public void cargarUsuarios() {
        try {
            poblarTabla(controlador.filtrarUsuarios(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al cargar usuarios: " + ex.getMessage());
        }
    }

    private void buscarUsuarios() {
        try {
            poblarTabla(controlador.filtrarUsuarios(textoBusqueda.getText()));
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this, "Error al buscar usuarios: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Usuario> usuarios) {
        modeloTabla.setRowCount(0);
        for (Usuario u : usuarios) {
            modeloTabla.addRow(new Object[]{
                    u.getId(),
                    u.getUsername(),
                    u.getNombreCompleto(),
                    u.getEmail(),
                    u.getAlgoritmo(),
                    resumirHash(u.getPasswordHash()),
                    u.getRol(),
                    u.isActivo() ? "Sí" : "No"
            });
        }
    }

    private String resumirHash(String hash) {
        if (hash == null || hash.length() <= 16) {
            return hash;
        }
        return hash.substring(0, 12) + "..." + hash.substring(hash.length() - 6);
    }

    private void mostrarDialogoRegistro(boolean esEdicion) {
        modoEdicion = esEdicion;
        if (esEdicion && tabla.getSelectedRow() >= 0) {
            int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
            try {
                usuarioSeleccionado = controlador.buscarUsuarioPorId(id).orElse(null);
                if (usuarioSeleccionado == null) {
                    EstiloUniajc.mostrarError(this, "No se encontró el usuario seleccionado.");
                    return;
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al cargar usuario: " + ex.getMessage());
                return;
            }
        } else {
            usuarioSeleccionado = new Usuario();
        }

        dialogoFormulario = EstiloUniajc.crearDialogoModal(this,
                esEdicion ? "✏ Editar Usuario" : "➕ Registrar Usuario", 520, 440);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        gbc.gridwidth = 2;
        JLabel labelTitulo = new JLabel(esEdicion ? "✏ Actualizar Usuario y Seguridad" : "➕ Nuevo Usuario con Hash");
        labelTitulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        labelTitulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panelFormulario.add(labelTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        campoUsername = new JTextField(20);
        campoNombre = new JTextField(20);
        campoEmail = new JTextField(20);
        campoPassword = new JPasswordField(20);
        comboAlgoritmo = new JComboBox<>(new String[]{SeguridadHash.ALGORITMO_SHA512, SeguridadHash.ALGORITMO_MD5});
        comboRol = new JComboBox<>(new String[]{"ADMIN", "DOCENTE", "ESTUDIANTE"});
        checkActivo = new JCheckBox("Usuario activo", true);
        checkActivo.setBackground(Color.WHITE);

        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Usuario:", campoUsername);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Nombre Completo:", campoNombre);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Email:", campoEmail);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc,
                esEdicion ? "Nueva Contraseña (opcional):" : "Contraseña (mín. 6):", campoPassword);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Algoritmo Hash:", comboAlgoritmo);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Rol:", comboRol);
        EstiloUniajc.agregarFilaFormulario(panelFormulario, gbc, "Estado:", checkActivo);

        if (esEdicion && usuarioSeleccionado != null) {
            campoUsername.setText(usuarioSeleccionado.getUsername());
            campoNombre.setText(usuarioSeleccionado.getNombreCompleto());
            campoEmail.setText(usuarioSeleccionado.getEmail());
            comboAlgoritmo.setSelectedItem(usuarioSeleccionado.getAlgoritmo());
            comboRol.setSelectedItem(usuarioSeleccionado.getRol());
            checkActivo.setSelected(usuarioSeleccionado.isActivo());
        }

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(Color.WHITE);

        JButton btnGuardar = EstiloUniajc.crearBoton("Guardar", EstiloUniajc.COLOR_EXITO, 120);
        btnGuardar.addActionListener(e -> guardarUsuario());

        JButton btnCancelar = EstiloUniajc.crearBoton("Cancelar", EstiloUniajc.COLOR_NEUTRO, 120);
        btnCancelar.addActionListener(e -> dialogoFormulario.dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        panelFormulario.add(panelBotones, gbc);

        dialogoFormulario.add(panelFormulario);
        dialogoFormulario.setVisible(true);
    }

    private void guardarUsuario() {
        try {
            usuarioSeleccionado.setUsername(campoUsername.getText().trim());
            usuarioSeleccionado.setNombreCompleto(campoNombre.getText().trim());
            usuarioSeleccionado.setEmail(campoEmail.getText().trim());
            usuarioSeleccionado.setAlgoritmo((String) comboAlgoritmo.getSelectedItem());
            usuarioSeleccionado.setRol((String) comboRol.getSelectedItem());
            usuarioSeleccionado.setActivo(checkActivo.isSelected());

            String passwordPlano = new String(campoPassword.getPassword());

            if (modoEdicion) {
                controlador.actualizarUsuario(usuarioSeleccionado, passwordPlano);
                EstiloUniajc.mostrarExito(dialogoFormulario, "Usuario actualizado exitosamente.");
            } else {
                controlador.registrarUsuario(usuarioSeleccionado, passwordPlano);
                EstiloUniajc.mostrarExito(dialogoFormulario,
                        "Usuario registrado con hash " + usuarioSeleccionado.getAlgoritmo() + ".");
            }

            dialogoFormulario.dispose();
            cargarUsuarios();
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(dialogoFormulario, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(dialogoFormulario, "Error al guardar: " + ex.getMessage());
        }
    }

    private void mostrarDialogoVerificarLogin() {
        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        if (tabla.getSelectedRow() >= 0) {
            txtUser.setText(String.valueOf(modeloTabla.getValueAt(tabla.getSelectedRow(), 1)));
        }

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Usuario:", txtUser);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Contraseña:", txtPass);

        int res = JOptionPane.showConfirmDialog(this, panel,
                "Verificar Autenticación (fn_autenticar_usuario)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Optional<Usuario> auth = controlador.autenticar(txtUser.getText(), new String(txtPass.getPassword()));
                if (auth.isPresent()) {
                    Usuario u = auth.get();
                    EstiloUniajc.mostrarExito(this,
                            "Acceso válido para " + u.getNombreCompleto() + " (Rol: " + u.getRol()
                                    + ", Hash: " + u.getAlgoritmo() + ").");
                } else {
                    EstiloUniajc.mostrarAdvertencia(this, "Credenciales incorrectas o usuario inactivo.");
                }
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al autenticar: " + ex.getMessage());
            }
        }
    }

    private void eliminarUsuario() {
        if (tabla.getSelectedRow() < 0) {
            EstiloUniajc.mostrarAdvertencia(this, "Seleccione un usuario para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el usuario seleccionado?", "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                int id = (int) modeloTabla.getValueAt(tabla.getSelectedRow(), 0);
                controlador.eliminarUsuario(id);
                EstiloUniajc.mostrarExito(this, "Usuario eliminado correctamente.");
                cargarUsuarios();
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(this, "Error al eliminar: " + ex.getMessage());
            }
        }
    }
}
