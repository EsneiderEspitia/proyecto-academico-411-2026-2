package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

import com.uniajc.db.ConexionDatabase;

/**
 * Ventana Principal / Dashboard del Sistema de Gestión Académica UNIAJC.
 * Integra la navegación modular de las 5 entidades mediante JTabbedPane.
 */
public class VistaPrincipalSwing extends JFrame {

    private static final Color COLOR_PRIMARIO = EstiloUniajc.COLOR_PRIMARIO;
    private static final Color COLOR_SECUNDARIO = EstiloUniajc.COLOR_SECUNDARIO;

    private JTabbedPane pestañasModulos;
    private VistaEstudianteSwing vistaEstudiante;
    private VistaDocenteSwing vistaDocente;
    private VistaMateriaSwing vistaMateria;
    private VistaGrupoSwing vistaGrupo;
    private VistaInscripcionSwing vistaInscripcion;

    public VistaPrincipalSwing() {
        if (!EstiloUniajc.hayConexionDisponible()) {
            ConexionDatabase.getConnection();
        }
        configurarLookAndFeel();
        initComponents();
    }

    private void configurarLookAndFeel() {
        try {
            UIManager.put("Label.font", new FontUIResource("Segoe UI", Font.PLAIN, 12));
            UIManager.put("Button.font", new FontUIResource("Segoe UI", Font.BOLD, 12));
            UIManager.put("Table.font", new FontUIResource("Segoe UI", Font.PLAIN, 12));
            UIManager.put("TabbedPane.font", new FontUIResource("Segoe UI", Font.BOLD, 13));
        } catch (Exception ignored) {
        }
    }

    private void initComponents() {
        setTitle("Sistema de Gestión Académica UNIAJC - Práctica 411");
        setSize(1020, 720);
        setMinimumSize(new Dimension(880, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panelContenedor = new JPanel(new BorderLayout());
        panelContenedor.setBackground(COLOR_SECUNDARIO);

        panelContenedor.add(crearEncabezado(), BorderLayout.NORTH);

        pestañasModulos = new JTabbedPane();
        pestañasModulos.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pestañasModulos.setBackground(Color.WHITE);
        pestañasModulos.setForeground(COLOR_PRIMARIO);

        vistaEstudiante = new VistaEstudianteSwing();
        vistaDocente = new VistaDocenteSwing();
        vistaMateria = new VistaMateriaSwing();
        vistaGrupo = new VistaGrupoSwing();
        vistaInscripcion = new VistaInscripcionSwing();

        pestañasModulos.addTab("👨‍🎓 Estudiantes", vistaEstudiante);
        pestañasModulos.addTab("👨‍🏫 Docentes", vistaDocente);
        pestañasModulos.addTab("📚 Materias", vistaMateria);
        pestañasModulos.addTab("👥 Grupos", vistaGrupo);
        pestañasModulos.addTab("📝 Inscripciones", vistaInscripcion);

        pestañasModulos.addChangeListener(e -> refrescarPestanaActiva());

        panelContenedor.add(pestañasModulos, BorderLayout.CENTER);
        panelContenedor.add(crearBarraEstado(), BorderLayout.SOUTH);

        setContentPane(panelContenedor);
    }

    private void refrescarPestanaActiva() {
        if (!EstiloUniajc.hayConexionDisponible()) {
            return;
        }
        Component seleccionada = pestañasModulos.getSelectedComponent();
        if (seleccionada == vistaEstudiante) {
            vistaEstudiante.cargarEstudiantes();
        } else if (seleccionada == vistaDocente) {
            vistaDocente.cargarDocentes();
        } else if (seleccionada == vistaMateria) {
            vistaMateria.cargarMaterias();
        } else if (seleccionada == vistaGrupo) {
            vistaGrupo.cargarGrupos();
        } else if (seleccionada == vistaInscripcion) {
            vistaInscripcion.cargarInscripciones();
        }
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(COLOR_PRIMARIO);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel labelInstitucion = new JLabel("INSTITUCIÓN UNIVERSITARIA ANTONIO JOSÉ CAMACHO");
        labelInstitucion.setFont(new Font("Segoe UI", Font.BOLD, 18));
        labelInstitucion.setForeground(Color.WHITE);
        labelInstitucion.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelSubtitulo = new JLabel("Sistema de Gestión Académica - Arquitectura MVC + PostgreSQL (PA411)");
        labelSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        labelSubtitulo.setForeground(new Color(236, 240, 241));
        labelSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(labelInstitucion);
        header.add(Box.createVerticalStrut(4));
        header.add(labelSubtitulo);

        return header;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        barra.setBackground(new Color(52, 73, 94));

        String estadoBd = EstiloUniajc.hayConexionDisponible()
                ? "🟢 Base de Datos: Supabase PostgreSQL (Conectada)"
                : "🔴 Base de Datos: Sin conexión (verifique config.properties)";

        JLabel labelEstado = new JLabel(estadoBd + "  |  Esquema: practica-mvc  |  5 Módulos MVC Activos");
        labelEstado.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelEstado.setForeground(Color.WHITE);

        barra.add(labelEstado);
        return barra;
    }

    public void setPanelEstudiantes(JPanel panel) {
        pestañasModulos.setComponentAt(0, panel);
    }

    public void setPanelDocentes(JPanel panel) {
        pestañasModulos.setComponentAt(1, panel);
    }

    public void setPanelMaterias(JPanel panel) {
        pestañasModulos.setComponentAt(2, panel);
    }

    public void setPanelGrupos(JPanel panel) {
        pestañasModulos.setComponentAt(3, panel);
    }

    public VistaEstudianteSwing getVistaEstudiante() {
        return vistaEstudiante;
    }

    public VistaDocenteSwing getVistaDocente() {
        return vistaDocente;
    }

    public VistaMateriaSwing getVistaMateria() {
        return vistaMateria;
    }

    public VistaGrupoSwing getVistaGrupo() {
        return vistaGrupo;
    }

    public VistaInscripcionSwing getVistaInscripcion() {
        return vistaInscripcion;
    }
}
