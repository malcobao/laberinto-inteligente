package laberinto.app;

import java.io.IOException;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import laberinto.algoritmos.GeneradorLaberinto;
import laberinto.controlador.ControladorJuego;
import laberinto.persistencia.ArchivoPuntajes;
import laberinto.servicio.GestorPuntajes;
import laberinto.vista.Tema;
import laberinto.vista.VentanaPrincipal;

/**
 * Punto de entrada del juego "Laberinto Inteligente".
 *
 * Arma las piezas del patrón MVC:
 *   Modelo     -> GestorPuntajes (+ Partida, Laberinto, estructuras)
 *   Vista      -> VentanaPrincipal
 *   Controlador-> ControladorJuego
 *
 * Swing exige crear la interfaz en su propio hilo (Event Dispatch Thread),
 * por eso main() llama a SwingUtilities.invokeLater con esta misma clase.
 */
public class LaberintoApp implements Runnable {

    public static final String ARCHIVO_PUNTAJES = "datos/puntajes.csv";

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler(new ManejadorErrores());
        SwingUtilities.invokeLater(new LaberintoApp());
    }

    @Override
    public void run() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, Swing usa su aspecto por defecto: el juego sigue funcionando
        }
        Tema.aplicarFuentesGlobales();

        GestorPuntajes gestor = new GestorPuntajes(new ArchivoPuntajes(ARCHIVO_PUNTAJES));
        String aviso = null;
        try {
            int descartadas = gestor.cargar();
            if (descartadas > 0) {
                aviso = "Se ignoraron " + descartadas + " líneas dañadas del archivo de puntajes.";
            }
        } catch (IOException e) {
            aviso = "No se pudo leer " + ARCHIVO_PUNTAJES + " (" + e.getMessage() + "). El ranking empieza vacío.";
        }

        VentanaPrincipal ventana = new VentanaPrincipal();
        ControladorJuego controlador = new ControladorJuego(ventana, gestor, new GeneradorLaberinto());
        controlador.iniciar();
        ventana.setVisible(true);
        ventana.enfocarLaberinto();
        if (aviso != null) {
            ventana.setMensajeAviso(aviso);
        }
    }
}
