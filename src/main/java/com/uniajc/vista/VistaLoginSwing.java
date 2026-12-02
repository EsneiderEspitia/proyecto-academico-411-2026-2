package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

/**
 * Diálogo modal de inicio de sesión respaldado por ControladorUsuario y hash SHA-512 / MD5.
 */
public class VistaLoginSwing extends JDialog {

    private final ControladorUsuario controlador;
    private JTextField campoUsername;
    private JPasswordField campoPassword;
    private JLabel labelEstadoConexion;
    private Usuario usuarioAutenticado;
    private boolean accesoPermitido;
    private boolean modoOffline;

    public VistaLoginSwing() {
        this(new ControladorUsuario());
    }

    public VistaLoginSwing(ControladorUsuario controlador) {
        super((JDialog) null, "Inicio de Sesión - Sistema Académico UNIAJC", true);
        this.controlador = controlador;
        initComponents();
    }

    private void initComponents() {
        setSize(490, 390);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(EstiloUniajc.COLOR_PRIMARIO);
        header.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel lblTitulo = new JLabel("SISTEMA ACADÉMICO UNIAJC");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setAlignmentX(CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Control de acceso con hashing SHA-512 / MD5");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(219, 234, 254));
        lblSub.setAlignmentX(CENTER_ALIGNMENT);

        header.add(lblTitulo);
        header.add(Box.createVerticalStrut(4));
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createEmptyBorder(18, 28, 12, 28));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();

        campoUsername = new JTextField(18);
        campoPassword = new JPasswordField(18);
        char ecoPorDefecto = campoPassword.getEchoChar();

        EstiloUniajc.agregarFilaFormulario(formulario, gbc, "Usuario:", campoUsername);
        EstiloUniajc.agregarFilaFormulario(formulario, gbc, "Contraseña:", campoPassword);

        JCheckBox checkMostrar = new JCheckBox("Mostrar contraseña");
        checkMostrar.setBackground(Color.WHITE);
        checkMostrar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        checkMostrar.setForeground(EstiloUniajc.COLOR_TEXTO_SUAVE);
        checkMostrar.addActionListener(e -> campoPassword.setEchoChar(checkMostrar.isSelected() ? (char) 0 : ecoPorDefecto));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        formulario.add(checkMostrar, gbc);

        campoPassword.addActionListener(e -> intentarIngresar());

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(248, 250, 252));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstiloUniajc.COLOR_BORDE),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));

        boolean conectado = EstiloUniajc.hayConexionDisponible();
        labelEstadoConexion = new JLabel(conectado
                ? "● Supabase PostgreSQL conectado (esquema practica-mvc)"
                : "○ Sin conexión activa a Supabase (se reintentará al ingresar)");
        labelEstadoConexion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        labelEstadoConexion.setForeground(conectado ? EstiloUniajc.COLOR_EXITO : EstiloUniajc.COLOR_ADVERTENCIA);
        labelEstadoConexion.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblHint = new JLabel("Usuario por defecto: admin / admin123");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(EstiloUniajc.COLOR_TEXTO_SUAVE);
        lblHint.setAlignmentX(LEFT_ALIGNMENT);

        infoPanel.add(labelEstadoConexion);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(lblHint);

        centro.add(formulario, BorderLayout.CENTER);
        centro.add(infoPanel, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 14));
        panelBotones.setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, EstiloUniajc.COLOR_BORDE));

        JButton btnIngresar = EstiloUniajc.crearBoton("Ingresar", EstiloUniajc.COLOR_EXITO, 125);
        btnIngresar.addActionListener(e -> intentarIngresar());

        JButton btnRegistrar = EstiloUniajc.crearBoton("Crear Cuenta", EstiloUniajc.COLOR_PRIMARIO_CLARO, 130);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistroRapido());

        JButton btnOffline = EstiloUniajc.crearBoton("Modo Offline", EstiloUniajc.COLOR_NEUTRO, 125);
        btnOffline.addActionListener(e -> {
            modoOffline = true;
            accesoPermitido = true;
            dispose();
        });

        panelBotones.add(btnIngresar);
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnOffline);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void intentarIngresar() {
        try {
            if (!EstiloUniajc.hayConexionDisponible()) {
                ConexionDatabase.getConnection();
                actualizarIndicadorConexion();
            }
            String user = campoUsername.getText().trim();
            String pass = new String(campoPassword.getPassword());
            Optional<Usuario> auth = controlador.autenticar(user, pass);
            if (auth.isPresent()) {
                usuarioAutenticado = auth.get();
                modoOffline = false;
                accesoPermitido = true;
                dispose();
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Usuario o contraseña inválidos, o cuenta inactiva.");
            }
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(this, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this,
                    "No se pudo conectar para autenticar: " + ex.getMessage() + "\nPuede usar 'Modo Offline'.");
        }
    }

    private void actualizarIndicadorConexion() {
        boolean conectado = EstiloUniajc.hayConexionDisponible();
        labelEstadoConexion.setText(conectado
                ? "● Supabase PostgreSQL conectado (esquema practica-mvc)"
                : "○ Sin conexión activa a Supabase");
        labelEstadoConexion.setForeground(conectado ? EstiloUniajc.COLOR_EXITO : EstiloUniajc.COLOR_ADVERTENCIA);
    }

    private void mostrarDialogoRegistroRapido() {
        JDialog dialogo = new JDialog(this, "Registrar Nuevo Usuario", true);
        dialogo.setSize(470, 390);
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));
        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();

        gbc.gridwidth = 2;
        JLabel titulo = new JLabel("Crear nueva cuenta de acceso", SwingConstants.LEFT);
        titulo.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        titulo.setForeground(EstiloUniajc.COLOR_PRIMARIO);
        panel.add(titulo, gbc);
        gbc.gridwidth = 1;
        gbc.gridy++;

        JTextField txtUser = new JTextField(18);
        JTextField txtNombre = new JTextField(18);
        JTextField txtEmail = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JComboBox<String> cmbRol = new JComboBox<>(new String[]{"ESTUDIANTE", "DOCENTE", "ADMIN"});
        JComboBox<String> cmbAlg = new JComboBox<>(new String[]{SeguridadHash.ALGORITMO_SHA512, SeguridadHash.ALGORITMO_MD5});

        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Usuario:", txtUser);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Nombre Completo:", txtNombre);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Email:", txtEmail);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Contraseña (mín. 6):", txtPass);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Rol:", cmbRol);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Algoritmo Hash:", cmbAlg);

        JButton btnGuardar = EstiloUniajc.crearBoton("Crear Cuenta", EstiloUniajc.COLOR_EXITO, 150);
        btnGuardar.addActionListener(e -> {
            try {
                Usuario nuevo = new Usuario(
                        txtUser.getText().trim(),
                        txtNombre.getText().trim(),
                        txtEmail.getText().trim(),
                        null,
                        (String) cmbAlg.getSelectedItem(),
                        (String) cmbRol.getSelectedItem()
                );
                controlador.registrarUsuario(nuevo, new String(txtPass.getPassword()));
                EstiloUniajc.mostrarExito(dialogo, "Usuario creado correctamente. Ya puede iniciar sesión.");
                campoUsername.setText(nuevo.getUsername());
                campoPassword.setText("");
                campoPassword.requestFocusInWindow();
                dialogo.dispose();
            } catch (IllegalArgumentException ex) {
                EstiloUniajc.mostrarAdvertencia(dialogo, ex.getMessage());
            } catch (Exception ex) {
                EstiloUniajc.mostrarError(dialogo, "Error al registrar: " + ex.getMessage());
            }
        });

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrap.setBackground(Color.WHITE);
        wrap.add(btnGuardar);
        panel.add(wrap, gbc);

        dialogo.add(panel);
        dialogo.setVisible(true);
    }

    public boolean isAccesoPermitido() {
        return accesoPermitido;
    }

    public boolean isModoOffline() {
        return modoOffline;
    }

    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }
}
