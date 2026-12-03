package laberinto.modelo;

/**
 * Una casilla de la matriz: fila y columna.
 *
 * Es inmutable (sus atributos son final): mover crea una posición nueva.
 * Así se puede guardar sin riesgo en pilas, colas y listas.
 */
public class Posicion {

    private final int fila;
    private final int columna;

    public Posicion(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    /** Devuelve la posición vecina en la dirección indicada. */
    public Posicion mover(Direccion direccion) {
        return new Posicion(fila + direccion.getDeltaFila(), columna + direccion.getDeltaColumna());
    }

    /** Dos posiciones son iguales si tienen la misma fila y columna. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Posicion)) {
            return false;
        }
        Posicion p = (Posicion) otro;
        return fila == p.fila && columna == p.columna;
    }

    /** Coherente con equals, por si se usa como clave en un HashMap o HashSet. */
    @Override
    public int hashCode() {
        return 31 * fila + columna;
    }

    @Override
    public String toString() {
        return "(" + fila + ", " + columna + ")";
    }
}
