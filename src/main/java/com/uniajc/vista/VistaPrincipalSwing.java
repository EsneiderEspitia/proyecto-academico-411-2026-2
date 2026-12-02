package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.controlador.ControladorMateria;
import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.Inscripcion;
import com.uniajc.modelo.Usuario;

/**
 * Ventana Principal / Dashboard del Sistema de Gestión Académica UNIAJC.
 * Integra autenticación por roles, métricas KPI en vivo y navegación modular hacia los 6 módulos.
 */
public class VistaPrincipalSwing extends JFrame {

    private static final String CARD_INICIO = "inicio";
    private static final String CARD_ESTUDIANTES = "estudiantes";
    private static final String CARD_DOCENTES = "docentes";
    private static final String CARD_MATERIAS = "materias";
    private static final String CARD_GRUPOS = "grupos";
    private static final String CARD_INSCRIPCIONES = "inscripciones";
    private static final String CARD_USUARIOS = "usuarios";

    private final Usuario usuarioAutenticado;
    private final Runnable onCerrarSesion;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenido = new JPanel(cardLayout);
    private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();

    private VistaEstudianteSwing vistaEstudiante;
    private VistaDocenteSwing vistaDocente;
    private VistaMateriaSwing vistaMateria;
    private VistaGrupoSwing vistaGrupo;
    private VistaInscripcionSwing vistaInscripcion;
    private VistaUsuarioSwing vistaUsuario;

    private JLabel kpiEstudiantes;
    private JLabel kpiDocentes;
    private JLabel kpiMaterias;
    private JLabel kpiGrupos;
    private JLabel kpiInscripciones;
    private JLabel kpiPromedio;
    private DefaultTableModel modeloResumenInscripciones;
    private JLabel labelEstadoBarra;
    private String tarjetaActiva = CARD_INICIO;

    public VistaPrincipalSwing() {
        this(null, null);
    }

    public VistaPrincipalSwing(Usuario usuarioAutenticado) {
        this(usuarioAutenticado, null);
    }

    public VistaPrincipalSwing(Usuario usuarioAutenticado, Runnable onCerrarSesion) {
        super("Sistema Académico UNIAJC - PA411");
        this.usuarioAutenticado = usuarioAutenticado;
        this.onCerrarSesion = onCerrarSesion;
        if (!EstiloUniajc.hayConexionDisponible()) {
            ConexionDatabase.getConnection();
        }
        initComponents();
        aplicarPermisosPorRol();
        seleccionarSeccion(CARD_INICIO);
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 740);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearSidebar(), BorderLayout.WEST);

        contenido.setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        vistaEstudiante = new VistaEstudianteSwing();
        vistaDocente = new VistaDocenteSwing();
        vistaMateria = new VistaMateriaSwing();
        vistaGrupo = new VistaGrupoSwing();
        vistaInscripcion = new VistaInscripcionSwing();
        vistaUsuario = new VistaUsuarioSwing();

        contenido.add(crearPanelInicio(), CARD_INICIO);
        contenido.add(vistaEstudiante, CARD_ESTUDIANTES);
        contenido.add(vistaDocente, CARD_DOCENTES);
        contenido.add(vistaMateria, CARD_MATERIAS);
        contenido.add(vistaGrupo, CARD_GRUPOS);
        contenido.add(vistaInscripcion, CARD_INSCRIPCIONES);
        contenido.add(vistaUsuario, CARD_USUARIOS);

        add(contenido, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(EstiloUniajc.COLOR_PRIMARIO);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel izquierda = new JPanel();
        izquierda.setLayout(new BoxLayout(izquierda, BoxLayout.Y_AXIS));
        izquierda.setBackground(EstiloUniajc.COLOR_PRIMARIO);

        JLabel titulo = new JLabel("SISTEMA DE GESTIÓN ACADÉMICA UNIAJC");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JLabel subtitulo = new JLabel("Arquitectura MVC • PostgreSQL Supabase (practica-mvc)");
        subtitulo.setForeground(new Color(219, 234, 254));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        izquierda.add(titulo);
        izquierda.add(Box.createVerticalStrut(2));
        izquierda.add(subtitulo);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        derecha.setBackground(EstiloUniajc.COLOR_PRIMARIO);

        String infoUsuario = usuarioAutenticado != null
                ? usuarioAutenticado.getNombreCompleto() + " (" + usuarioAutenticado.getRol() + ")"
                : "Sesión Directa / Offline";
        JLabel lblUsuario = new JLabel(infoUsuario);
        lblUsuario.setForeground(Color.WHITE);
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(147, 197, 253)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        JButton btnCerrarSesion = EstiloUniajc.crearBoton("Cerrar Sesión", new Color(220, 38, 38), 125);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        derecha.add(lblUsuario);
        derecha.add(btnCerrarSesion);

        header.add(izquierda, BorderLayout.WEST);
        header.add(derecha, BorderLayout.EAST);
        return header;
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, EstiloUniajc.COLOR_BORDE));
        sidebar.setPreferredSize(new Dimension(215, 0));

        JLabel navegacion = new JLabel("MÓDULOS DEL SISTEMA");
        navegacion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        navegacion.setForeground(EstiloUniajc.COLOR_TEXTO_SUAVE);
        navegacion.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));
        navegacion.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(navegacion);

        agregarBotonMenu(sidebar, "Inicio (Dashboard)", CARD_INICIO);
        agregarBotonMenu(sidebar, "Estudiantes", CARD_ESTUDIANTES);
        agregarBotonMenu(sidebar, "Docentes", CARD_DOCENTES);
        agregarBotonMenu(sidebar, "Materias", CARD_MATERIAS);
        agregarBotonMenu(sidebar, "Grupos", CARD_GRUPOS);
        agregarBotonMenu(sidebar, "Inscripciones", CARD_INSCRIPCIONES);
        agregarBotonMenu(sidebar, "Usuarios y Seguridad", CARD_USUARIOS);

        sidebar.add(Box.createVerticalGlue());

        JLabel pie = new JLabel("<html><div style='padding:12px 16px;color:#64748B;font-size:10px;'>"
                + "UNIAJC • PA411<br>Doble clic en filas para editar</div></html>");
        pie.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(pie);

        return sidebar;
    }

    private void agregarBotonMenu(JPanel sidebar, String texto, String card) {
        JButton boton = new JButton(texto);
        boton.setUI(new BasicButtonUI());
        boton.setMaximumSize(new Dimension(215, 42));
        boton.setPreferredSize(new Dimension(215, 42));
        boton.setMinimumSize(new Dimension(215, 42));
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 14));
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.addActionListener(e -> seleccionarSeccion(card));

        botonesMenu.put(card, boton);
        sidebar.add(boton);
    }

    private JPanel crearPanelInicio() {
        JPanel inicio = new JPanel(new BorderLayout(16, 16));
        inicio.setBackground(EstiloUniajc.COLOR_SECUNDARIO);
        inicio.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel arriba = new JPanel(new BorderLayout(12, 12));
        arriba.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        String saludo = usuarioAutenticado != null
                ? "Bienvenido, " + usuarioAutenticado.getNombreCompleto()
                : "Resumen Académico del Sistema";
        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Color.WHITE);
        banner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstiloUniajc.COLOR_BORDE),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        JLabel lblBienvenida = new JLabel(saludo);
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBienvenida.setForeground(EstiloUniajc.COLOR_PRIMARIO);

        JLabel lblDesc = new JLabel("Panel central de control académico, matrícula y calificaciones en tiempo real.");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(EstiloUniajc.COLOR_TEXTO_SUAVE);

        JPanel textosBanner = new JPanel();
        textosBanner.setLayout(new BoxLayout(textosBanner, BoxLayout.Y_AXIS));
        textosBanner.setBackground(Color.WHITE);
        textosBanner.add(lblBienvenida);
        textosBanner.add(Box.createVerticalStrut(3));
        textosBanner.add(lblDesc);

        JButton btnRefrescarKpis = EstiloUniajc.crearBoton("Actualizar Resumen", EstiloUniajc.COLOR_PRIMARIO_CLARO, 165);
        btnRefrescarKpis.addActionListener(e -> actualizarDashboard());

        banner.add(textosBanner, BorderLayout.WEST);
        banner.add(btnRefrescarKpis, BorderLayout.EAST);

        JPanel gridKpis = new JPanel(new GridLayout(2, 3, 12, 12));
        gridKpis.setBackground(EstiloUniajc.COLOR_SECUNDARIO);

        kpiEstudiantes = new JLabel("0");
        kpiDocentes = new JLabel("0");
        kpiMaterias = new JLabel("0");
        kpiGrupos = new JLabel("0");
        kpiInscripciones = new JLabel("0");
        kpiPromedio = new JLabel("N/A");

        gridKpis.add(EstiloUniajc.crearTarjetaKpi("ESTUDIANTES", kpiEstudiantes, "Registrados en sistema", EstiloUniajc.COLOR_PRIMARIO_CLARO));
        gridKpis.add(EstiloUniajc.crearTarjetaKpi("DOCENTES", kpiDocentes, "Planta profesoral activa", new Color(124, 58, 237)));
        gridKpis.add(EstiloUniajc.crearTarjetaKpi("MATERIAS", kpiMaterias, "Asignaturas ofertadas", new Color(13, 148, 136)));
        gridKpis.add(EstiloUniajc.crearTarjetaKpi("GRUPOS", kpiGrupos, "Horarios y aulas", EstiloUniajc.COLOR_ADVERTENCIA));
        gridKpis.add(EstiloUniajc.crearTarjetaKpi("INSCRIPCIONES", kpiInscripciones, "Matrículas académicas", EstiloUniajc.COLOR_EXITO));
        gridKpis.add(EstiloUniajc.crearTarjetaKpi("PROMEDIO GENERAL", kpiPromedio, "Notas calificadas (0.0 - 5.0)", new Color(219, 39, 119)));

        arriba.add(banner, BorderLayout.NORTH);
        arriba.add(gridKpis, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstiloUniajc.COLOR_BORDE),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel lblTabla = new JLabel("Últimas Inscripciones y Calificaciones");
        lblTabla.setFont(EstiloUniajc.FUENTE_SUBTITULO);
        lblTabla.setForeground(EstiloUniajc.COLOR_PRIMARIO);

        modeloResumenInscripciones = EstiloUniajc.crearModeloSoloLectura(
                new String[]{"ID", "Estudiante", "Grupo / Materia", "Nota Final", "Estado"});
        JTable tablaResumen = EstiloUniajc.crearTablaEstilizada(modeloResumenInscripciones);
        EstiloUniajc.aplicarBadgeEstado(tablaResumen, 4);

        JPanel accesosRapidos = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        accesosRapidos.setBackground(Color.WHITE);
        JButton irEstudiantes = EstiloUniajc.crearBoton("Ir a Estudiantes", EstiloUniajc.COLOR_PRIMARIO_CLARO, 140);
        irEstudiantes.addActionListener(e -> seleccionarSeccion(CARD_ESTUDIANTES));
        JButton irGrupos = EstiloUniajc.crearBoton("Ir a Grupos", EstiloUniajc.COLOR_ADVERTENCIA, 120);
        irGrupos.addActionListener(e -> seleccionarSeccion(CARD_GRUPOS));
        JButton irInscripciones = EstiloUniajc.crearBoton("Ir a Inscripciones", EstiloUniajc.COLOR_EXITO, 150);
        irInscripciones.addActionListener(e -> seleccionarSeccion(CARD_INSCRIPCIONES));

        accesosRapidos.add(irEstudiantes);
        accesosRapidos.add(irGrupos);
        accesosRapidos.add(irInscripciones);

        centro.add(lblTabla, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaResumen), BorderLayout.CENTER);
        centro.add(accesosRapidos, BorderLayout.SOUTH);

        inicio.add(arriba, BorderLayout.NORTH);
        inicio.add(centro, BorderLayout.CENTER);
        return inicio;
    }

    private JPanel crearBarraEstado() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 7));
        barra.setBackground(new Color(30, 41, 59));

        labelEstadoBarra = new JLabel();
        labelEstadoBarra.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelEstadoBarra.setForeground(Color.WHITE);
        actualizarBarraEstado();

        barra.add(labelEstadoBarra);
        return barra;
    }

    private void actualizarBarraEstado() {
        if (labelEstadoBarra == null) {
            return;
        }
        String estadoBd = EstiloUniajc.hayConexionDisponible()
                ? "● Base de Datos: Supabase PostgreSQL Conectada (esquema practica-mvc)"
                : "○ Base de Datos: Sin conexión (verifique config.properties)";
        String sesion = usuarioAutenticado != null
                ? "  |  Usuario: @" + usuarioAutenticado.getUsername() + " [" + usuarioAutenticado.getRol() + "]"
                : "  |  Modo Directo / Offline";
        labelEstadoBarra.setText(estadoBd + sesion + "  |  Sección: " + tarjetaActiva.toUpperCase());
    }

    private void aplicarPermisosPorRol() {
        if (usuarioAutenticado == null || "ADMIN".equalsIgnoreCase(usuarioAutenticado.getRol())) {
            return;
        }
        String rol = usuarioAutenticado.getRol().toUpperCase();
        JButton btnUsuarios = botonesMenu.get(CARD_USUARIOS);
        if (btnUsuarios != null) {
            btnUsuarios.setVisible(false);
        }

        if ("DOCENTE".equals(rol)) {
            vistaEstudiante.setSoloLectura(true);
            vistaDocente.setSoloLectura(true);
            vistaMateria.setSoloLectura(true);
            vistaGrupo.setSoloLectura(true);
        } else if ("ESTUDIANTE".equals(rol)) {
            JButton btnEst = botonesMenu.get(CARD_ESTUDIANTES);
            JButton btnDoc = botonesMenu.get(CARD_DOCENTES);
            if (btnEst != null) {
                btnEst.setVisible(false);
            }
            if (btnDoc != null) {
                btnDoc.setVisible(false);
            }
            vistaMateria.setSoloLectura(true);
            vistaGrupo.setSoloLectura(true);
            vistaInscripcion.setSoloLectura(true);
        }
    }

    public void seleccionarSeccion(String card) {
        tarjetaActiva = card;
        cardLayout.show(contenido, card);
        actualizarEstilosMenu(card);
        refrescarSeccion(card);
        actualizarBarraEstado();
    }

    private void actualizarEstilosMenu(String cardActiva) {
        for (Map.Entry<String, JButton> entry : botonesMenu.entrySet()) {
            boolean activo = entry.getKey().equals(cardActiva);
            JButton boton = entry.getValue();
            if (activo) {
                boton.setBackground(EstiloUniajc.COLOR_PRIMARIO_CLARO);
                boton.setForeground(Color.WHITE);
            } else {
                boton.setBackground(Color.WHITE);
                boton.setForeground(EstiloUniajc.COLOR_TEXTO);
            }
        }
    }

    private void refrescarSeccion(String card) {
        if (!EstiloUniajc.hayConexionDisponible()) {
            return;
        }
        switch (card) {
            case CARD_INICIO -> actualizarDashboard();
            case CARD_ESTUDIANTES -> vistaEstudiante.cargarEstudiantes();
            case CARD_DOCENTES -> vistaDocente.cargarDocentes();
            case CARD_MATERIAS -> vistaMateria.cargarMaterias();
            case CARD_GRUPOS -> vistaGrupo.cargarGrupos();
            case CARD_INSCRIPCIONES -> vistaInscripcion.cargarInscripciones();
            case CARD_USUARIOS -> vistaUsuario.cargarUsuarios();
            default -> {
            }
        }
    }

    public void actualizarDashboard() {
        if (!EstiloUniajc.hayConexionDisponible()) {
            return;
        }
        try {
            int totalEstudiantes = new ControladorEstudiante().listarEstudiantes().size();
            int totalDocentes = new ControladorDocente().listarDocentes().size();
            int totalMaterias = new ControladorMateria().listarMaterias().size();
            int totalGrupos = new ControladorGrupo().listarGrupos().size();
            List<Inscripcion> inscripciones = new ControladorInscripcion().listarInscripciones();

            kpiEstudiantes.setText(String.valueOf(totalEstudiantes));
            kpiDocentes.setText(String.valueOf(totalDocentes));
            kpiMaterias.setText(String.valueOf(totalMaterias));
            kpiGrupos.setText(String.valueOf(totalGrupos));
            kpiInscripciones.setText(String.valueOf(inscripciones.size()));

            double sumaNotas = 0;
            int calificadas = 0;
            modeloResumenInscripciones.setRowCount(0);
            for (Inscripcion ins : inscripciones) {
                if (ins.getFinalGrade() != null) {
                    sumaNotas += ins.getFinalGrade();
                    calificadas++;
                }
                String notaStr = ins.getFinalGrade() != null
                        ? String.format("%.2f", ins.getFinalGrade())
                        : "Sin Calificar";
                modeloResumenInscripciones.addRow(new Object[]{
                        ins.getId(),
                        ins.getNombreEstudiante() != null ? ins.getNombreEstudiante() : "Estudiante #" + ins.getIdEstudiante(),
                        ins.getDetalleGrupo() != null ? ins.getDetalleGrupo() : "Grupo #" + ins.getIdGrupo(),
                        notaStr,
                        ins.getStatus()
                });
            }
            kpiPromedio.setText(calificadas > 0 ? String.format("%.2f", sumaNotas / calificadas) : "N/A");
        } catch (RuntimeException ignored) {
        }
    }

    private void cerrarSesion() {
        dispose();
        if (onCerrarSesion != null) {
            onCerrarSesion.run();
        } else {
            SwingUtilities.invokeLater(() -> {
                VistaLoginSwing login = new VistaLoginSwing();
                login.setVisible(true);
                if (login.isAccesoPermitido()) {
                    new VistaPrincipalSwing(login.getUsuarioAutenticado()).setVisible(true);
                } else {
                    ConexionDatabase.closeConnection();
                }
            });
        }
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

    public VistaUsuarioSwing getVistaUsuario() {
        return vistaUsuario;
    }

    public String getTarjetaActiva() {
        return tarjetaActiva;
    }
}
