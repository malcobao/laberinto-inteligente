package laberinto.modelo;

/**
 * Niveles de dificultad. Cada nivel define:
 *  - el tamaño del laberinto en "celdas" (la matriz real mide 2*celdas + 1,
 *    porque entre celda y celda hay una pared),
 *  - el porcentaje de paredes extra que se abren para crear ciclos
 *    (con ciclos hay varios caminos y BFS encuentra el más corto),
 *  - el puntaje base al ganar.
 */
public enum Dificultad {

    FACIL("Fácil", 8, 12, 0.06, 1000),
    MEDIO("Medio", 12, 18, 0.08, 2000),
    DIFICIL("Difícil", 17, 26, 0.10, 3000);

    private final String nombre;
    private final int filasCeldas;
    private final int columnasCeldas;
    private final double porcentajeAperturas;
    private final int puntajeBase;

    Dificultad(String nombre, int filasCeldas, int columnasCeldas, double porcentajeAperturas, int puntajeBase) {
        this.nombre = nombre;
        this.filasCeldas = filasCeldas;
        this.columnasCeldas = columnasCeldas;
        this.porcentajeAperturas = porcentajeAperturas;
        this.puntajeBase = puntajeBase;
    }

    public String getNombre() {
        return nombre;
    }

    public int getFilasCeldas() {
        return filasCeldas;
    }

    public int getColumnasCeldas() {
        return columnasCeldas;
    }

    public double getPorcentajeAperturas() {
        return porcentajeAperturas;
    }

    public int getPuntajeBase() {
        return puntajeBase;
    }

    /** El JComboBox muestra este texto. */
    @Override
    public String toString() {
        return nombre;
    }
}
