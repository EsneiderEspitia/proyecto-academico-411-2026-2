package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.modelo.Usuario;
import com.uniajc.seguridad.SeguridadHash;

/**
 * Diálogo modal de inicio de sesión respaldado por ControladorUsuario y hash SHA-512 / MD5.
 */
public class VistaLoginSwing extends JDialog {

    private final ControladorUsuario controlador;
    private JTextField campoUsername;
    private JPasswordField campoPassword;
    private Usuario usuarioAutenticado;
    private boolean accesoPermitido;

    public VistaLoginSwing() {
        this(new ControladorUsuario());
    }

    public VistaLoginSwing(ControladorUsuario controlador) {
        super((JDialog) null, "Inicio de Sesión - UNIAJC (PA411)", true);
        this.controlador = controlador;
        initComponents();
    }

    private void initComponents() {
        setSize(450, 310);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(EstiloUniajc.COLOR_PRIMARIO);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel lblTitulo = new JLabel("🔐 Sistema Académico UNIAJC", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Autenticación segura con SHA-512 / MD5", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(EstiloUniajc.COLOR_SECUNDARIO);

        header.add(lblTitulo, BorderLayout.NORTH);
        header.add(lblSub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBackground(Color.WHITE);
        formulario.setBorder(BorderFactory.createEmptyBorder(18, 28, 12, 28));

        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();
        campoUsername = new JTextField(18);
        campoPassword = new JPasswordField(18);

        EstiloUniajc.agregarFilaFormulario(formulario, gbc, "Usuario:", campoUsername);
        EstiloUniajc.agregarFilaFormulario(formulario, gbc, "Contraseña:", campoPassword);

        campoPassword.addActionListener(e -> intentarIngresar());
        add(formulario, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        panelBotones.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        JButton btnIngresar = EstiloUniajc.crearBoton("Ingresar", EstiloUniajc.COLOR_EXITO, 115);
        btnIngresar.addActionListener(e -> intentarIngresar());

        JButton btnRegistrar = EstiloUniajc.crearBoton("Registrar", EstiloUniajc.COLOR_PRIMARIO, 115);
        btnRegistrar.addActionListener(e -> mostrarDialogoRegistroRapido());

        JButton btnOffline = EstiloUniajc.crearBoton("Modo Offline", EstiloUniajc.COLOR_NEUTRO, 125);
        btnOffline.addActionListener(e -> {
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
            String user = campoUsername.getText().trim();
            String pass = new String(campoPassword.getPassword());
            Optional<Usuario> auth = controlador.autenticar(user, pass);
            if (auth.isPresent()) {
                usuarioAutenticado = auth.get();
                accesoPermitido = true;
                dispose();
            } else {
                EstiloUniajc.mostrarAdvertencia(this, "Usuario o contraseña inválidos.");
            }
        } catch (IllegalArgumentException ex) {
            EstiloUniajc.mostrarAdvertencia(this, ex.getMessage());
        } catch (Exception ex) {
            EstiloUniajc.mostrarError(this,
                    "No se pudo conectar para autenticar: " + ex.getMessage() + "\nPuede usar 'Modo Offline'.");
        }
    }

    private void mostrarDialogoRegistroRapido() {
        JDialog dialogo = new JDialog(this, "Registrar Nuevo Usuario", true);
        dialogo.setSize(450, 340);
        dialogo.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        GridBagConstraints gbc = EstiloUniajc.crearGbcFormulario();

        JTextField txtUser = new JTextField(18);
        JTextField txtNombre = new JTextField(18);
        JTextField txtEmail = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JComboBox<String> cmbAlg = new JComboBox<>(new String[]{SeguridadHash.ALGORITMO_SHA512, SeguridadHash.ALGORITMO_MD5});

        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Usuario:", txtUser);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Nombre Completo:", txtNombre);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Email:", txtEmail);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Contraseña (mín. 6):", txtPass);
        EstiloUniajc.agregarFilaFormulario(panel, gbc, "Algoritmo Hash:", cmbAlg);

        JButton btnGuardar = EstiloUniajc.crearBoton("Crear Cuenta", EstiloUniajc.COLOR_EXITO, 140);
        btnGuardar.addActionListener(e -> {
            try {
                Usuario nuevo = new Usuario(
                        txtUser.getText().trim(),
                        txtNombre.getText().trim(),
                        txtEmail.getText().trim(),
                        null,
                        (String) cmbAlg.getSelectedItem(),
                        "ADMIN"
                );
                controlador.registrarUsuario(nuevo, new String(txtPass.getPassword()));
                EstiloUniajc.mostrarExito(dialogo, "Usuario creado. Ahora puede iniciar sesión.");
                campoUsername.setText(nuevo.getUsername());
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

    public Usuario getUsuarioAutenticado() {
        return usuarioAutenticado;
    }
}
