package laberinto.app;

import javax.swing.JOptionPane;

/**
 * Último recurso del manejo de errores: si alguna excepción no fue atrapada,
 * se muestra un mensaje claro en lugar de cerrar el juego sin avisar.
 */
public class ManejadorErrores implements Thread.UncaughtExceptionHandler {

    @Override
    public void uncaughtException(Thread hilo, Throwable error) {
        error.printStackTrace();
        JOptionPane.showMessageDialog(null,
                "Ocurrió un error inesperado:\n" + error.getClass().getSimpleName() + ": " + error.getMessage()
                        + "\n\nEl juego intentará seguir funcionando.",
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
