package laberinto.estructuras;

/**
 * Se lanza cuando se intenta sacar o consultar un elemento de una
 * estructura vacía (pila, cola o lista).
 *
 * Es una excepción propia: el mensaje explica el error en español y
 * el programa puede atraparla sin confundirla con otros errores.
 */
public class EstructuraVaciaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EstructuraVaciaException(String mensaje) {
        super(mensaje);
    }
}
