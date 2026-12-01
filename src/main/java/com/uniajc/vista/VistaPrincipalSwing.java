package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class VistaPrincipalSwing extends JFrame {
    private static final Color AZUL = new Color(37, 99, 235);
    private static final Color AZUL_OSCURO = new Color(30, 64, 175);
    private static final Color FONDO = new Color(248, 250, 252);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenido = new JPanel(cardLayout);

    public VistaPrincipalSwing() {
        super("Sistema Academico UNIAJC");
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 650);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearMenu(), BorderLayout.WEST);

        contenido.setBackground(FONDO);
        contenido.add(crearInicio(), "inicio");
        contenido.add(new VistaDocenteSwing(), "docentes");
        contenido.add(new VistaMateriaSwing(), "materias");
        add(contenido, BorderLayout.CENTER);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AZUL_OSCURO);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JLabel titulo = new JLabel("GESTION ACADEMICA");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(titulo, BorderLayout.WEST);

        JLabel subtitulo = new JLabel("UNIAJC");
        subtitulo.setForeground(new Color(219, 234, 254));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        header.add(subtitulo, BorderLayout.EAST);
        return header;
    }

    private JPanel crearMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new javax.swing.BoxLayout(menu, javax.swing.BoxLayout.Y_AXIS));
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(226, 232, 240)));
        menu.setPreferredSize(new Dimension(190, 0));

        JLabel navegacion = new JLabel("NAVEGACION");
        navegacion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        navegacion.setForeground(new Color(100, 116, 139));
        navegacion.setBorder(BorderFactory.createEmptyBorder(18, 20, 12, 20));
        navegacion.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(navegacion);

        menu.add(crearMenuBoton("Inicio", "inicio"));
        menu.add(crearMenuBoton("Docentes", "docentes"));
        menu.add(crearMenuBoton("Materias", "materias"));
        return menu;
    }

    private JButton crearMenuBoton(String texto, String tarjeta) {
        JButton boton = new JButton(texto);
        boton.setMaximumSize(new Dimension(180, 44));
        boton.setPreferredSize(new Dimension(180, 44));
        boton.setMinimumSize(new Dimension(180, 44));
        boton.setAlignmentX(LEFT_ALIGNMENT);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBackground(new Color(241, 245, 249));
        boton.setForeground(AZUL_OSCURO);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.addActionListener(event -> cardLayout.show(contenido, tarjeta));
        return boton;
    }

    private JPanel crearInicio() {
        JPanel inicio = new JPanel(new BorderLayout());
        inicio.setBackground(FONDO);
        inicio.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel titulo = new JLabel("Bienvenido al sistema", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(AZUL_OSCURO);

        JLabel descripcion = new JLabel(
                "<html><div style='text-align:center'>Seleccione Docentes o Materias<br>"
                        + "desde el menu lateral para gestionar los registros.</div></html>",
                SwingConstants.CENTER);
        descripcion.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descripcion.setForeground(new Color(71, 85, 105));

        JPanel centro = new JPanel(new java.awt.GridLayout(2, 1, 10, 10));
        centro.setBackground(FONDO);
        centro.add(titulo);
        centro.add(descripcion);
        inicio.add(centro, BorderLayout.CENTER);
        return inicio;
    }
}
