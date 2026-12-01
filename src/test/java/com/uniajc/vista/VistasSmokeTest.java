package com.uniajc.vista;

import java.awt.GraphicsEnvironment;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.db.ConexionDatabase;
import com.uniajc.servicios.EstudianteService;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionService;
import com.uniajc.servicios.UsuarioService;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de humo para validar la inicialización de vistas Swing y navegación de vistas Scanner.
 */
public class VistasSmokeTest {

    @Test
    @DisplayName("Los paneles Swing desacoplados y VistaLoginSwing deben inicializarse sin lanzar excepciones")
    public void testPanelesSwingInicializan() {
        assertDoesNotThrow(() -> {
            assertNotNull(new VistaEstudianteSwing(new ControladorEstudiante(new EstudianteService(null))));
            assertNotNull(new VistaGrupoSwing(new ControladorGrupo(new GrupoService(null))));
            assertNotNull(new VistaInscripcionSwing(new ControladorInscripcion(new InscripcionService(null))));
            assertNotNull(new VistaUsuarioSwing(new ControladorUsuario(new UsuarioService(null))));
        });
    }

    @Test
    @DisplayName("VistaDocenteSwing, VistaMateriaSwing y VistaPrincipalSwing deben construirse con conexión activa")
    public void testVentanaPrincipalSwing() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        Assumptions.assumeTrue(ConexionDatabase.getConnection() != null,
                "Se omite prueba Swing con BD porque no hay conexión activa configurada.");

        assertDoesNotThrow(() -> {
            VistaDocenteSwing panelDocente = new VistaDocenteSwing();
            VistaMateriaSwing panelMateria = new VistaMateriaSwing();
            assertNotNull(panelDocente);
            assertNotNull(panelMateria);

            VistaPrincipalSwing ventana = new VistaPrincipalSwing();
            assertEquals("Sistema Academico UNIAJC", ventana.getTitle());
            assertTrue(ventana.getContentPane().getComponentCount() >= 3);
            ventana.dispose();

            VistaLoginSwing login = new VistaLoginSwing(new ControladorUsuario(new UsuarioService(null)));
            assertNotNull(login);
            login.dispose();
        });
    }

    @Test
    @DisplayName("La vista de consola Scanner debe navegar entre menús y salir limpiamente")
    public void testNavegacionConsolaScanner() {
        // Entra a cada módulo (1..6), sale de cada submenú (0) y luego sale del menú principal (0).
        String secuencia = "1\n0\n2\n0\n3\n0\n4\n0\n5\n0\n6\n0\n0\n";
        Scanner scanner = new Scanner(new ByteArrayInputStream(secuencia.getBytes(StandardCharsets.UTF_8)));

        assertDoesNotThrow(() -> {
            VistaPrincipalConsola consola = new VistaPrincipalConsola(scanner);
            consola.iniciar();
        });
    }
}
