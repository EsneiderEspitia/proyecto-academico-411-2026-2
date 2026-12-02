package com.uniajc.vista;

import java.awt.GraphicsEnvironment;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcion;
import com.uniajc.controlador.ControladorMateria;
import com.uniajc.controlador.ControladorUsuario;
import com.uniajc.modelo.Usuario;
import com.uniajc.servicios.DocenteService;
import com.uniajc.servicios.EstudianteService;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionService;
import com.uniajc.servicios.MateriaService;
import com.uniajc.servicios.UsuarioService;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Pruebas de humo para validar la inicialización de vistas Swing, roles y navegación Scanner.
 */
public class VistasSmokeTest {

    @Test
    @DisplayName("Los 6 paneles Swing deben inicializarse sin lanzar excepciones")
    public void testPanelesSwingInicializan() {
        assertDoesNotThrow(() -> {
            assertNotNull(new VistaEstudianteSwing(new ControladorEstudiante(new EstudianteService(null))));
            assertNotNull(new VistaDocenteSwing(new ControladorDocente(new DocenteService(null))));
            assertNotNull(new VistaMateriaSwing(new ControladorMateria(new MateriaService(null))));
            assertNotNull(new VistaGrupoSwing(new ControladorGrupo(new GrupoService(null))));
            assertNotNull(new VistaInscripcionSwing(new ControladorInscripcion(new InscripcionService(null))));
            assertNotNull(new VistaUsuarioSwing(new ControladorUsuario(new UsuarioService(null))));
        });
    }

    @Test
    @DisplayName("VistaPrincipalSwing debe construirse con Dashboard, 6 módulos y roles")
    public void testVentanaPrincipalSwing() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        assertDoesNotThrow(() -> {
            VistaPrincipalSwing ventana = new VistaPrincipalSwing();
            assertNotNull(ventana.getVistaEstudiante());
            assertNotNull(ventana.getVistaDocente());
            assertNotNull(ventana.getVistaMateria());
            assertNotNull(ventana.getVistaGrupo());
            assertNotNull(ventana.getVistaInscripcion());
            assertNotNull(ventana.getVistaUsuario());
            assertEquals("inicio", ventana.getTarjetaActiva());
            ventana.seleccionarSeccion("inscripciones");
            assertEquals("inscripciones", ventana.getTarjetaActiva());
            ventana.dispose();

            Usuario docente = new Usuario("doc1", "Docente Demo", "doc@uniajc.edu.co", "h", "SHA-512", "DOCENTE");
            VistaPrincipalSwing ventanaDocente = new VistaPrincipalSwing(docente);
            assertNotNull(ventanaDocente.getVistaInscripcion());
            ventanaDocente.dispose();

            Usuario estudiante = new Usuario("est1", "Estudiante Demo", "est@uniajc.edu.co", "h", "SHA-512", "ESTUDIANTE");
            VistaPrincipalSwing ventanaEst = new VistaPrincipalSwing(estudiante);
            assertNotNull(ventanaEst.getVistaMateria());
            ventanaEst.dispose();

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
