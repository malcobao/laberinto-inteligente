package laberinto.modelo;

/**
 * Las cuatro direcciones en que se puede mover dentro de la matriz.
 * Cada una guarda cuánto cambia la fila y la columna.
 *
 * El orden (arriba, derecha, abajo, izquierda) es el orden en que DFS
 * prueba los vecinos.
 */
public enum Direccion {

    ARRIBA(-1, 0),
    DERECHA(0, 1),
    ABAJO(1, 0),
    IZQUIERDA(0, -1);

    private final int deltaFila;
    private final int deltaColumna;

    Direccion(int deltaFila, int deltaColumna) {
        this.deltaFila = deltaFila;
        this.deltaColumna = deltaColumna;
    }

    public int getDeltaFila() {
        return deltaFila;
    }

    public int getDeltaColumna() {
        return deltaColumna;
    }
}
