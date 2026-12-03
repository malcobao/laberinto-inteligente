package laberinto.algoritmos;

import java.util.Random;

import laberinto.modelo.Dificultad;
import laberinto.modelo.Direccion;
import laberinto.modelo.Laberinto;

/**
 * Genera laberintos aleatorios con BACKTRACKING RECURSIVO.
 *
 * Paso 1 (recursivo): se empieza con todo pared. excavar(celda) abre la celda,
 * mezcla las 4 direcciones y, por cada celda vecina que siga cerrada, derriba
 * la pared intermedia y se llama a sí misma con esa vecina.
 *   - Caso base: cuando ninguna vecina está cerrada, la llamada termina y la
 *     recursión "retrocede" a la celda anterior (backtracking).
 * El resultado es un laberinto PERFECTO: hay exactamente un camino entre dos
 * celdas cualesquiera. Visto como grafo, es un ÁRBOL (sin ciclos).
 *
 * Paso 2: se abren algunas paredes extra al azar para crear ciclos. Así hay
 * varios caminos posibles y se nota que BFS encuentra el más corto y DFS no.
 *
 * Complejidad: tiempo O(C), C = cantidad de celdas (cada una se excava una vez).
 * Espacio O(C) por la profundidad máxima de la recursión.
 */
public class GeneradorLaberinto {

    private final Random aleatorio;
    private Laberinto laberinto;   // laberinto que se está excavando

    public GeneradorLaberinto() {
        this(new Random());
    }

    /** Con semilla fija el laberinto sale siempre igual (útil para pruebas). */
    public GeneradorLaberinto(long semilla) {
        this(new Random(semilla));
    }

    private GeneradorLaberinto(Random aleatorio) {
        this.aleatorio = aleatorio;
    }

    public Laberinto generar(Dificultad dificultad) {
        return generar(dificultad.getFilasCeldas(), dificultad.getColumnasCeldas(), dificultad.getPorcentajeAperturas());
    }

    /**
     * @param filasCeldas         celdas verticales (la matriz tendrá 2*filasCeldas+1 filas)
     * @param columnasCeldas      celdas horizontales
     * @param porcentajeAperturas fracción de celdas (0 a 1) que se usa para abrir paredes extra
     */
    public Laberinto generar(int filasCeldas, int columnasCeldas, double porcentajeAperturas) {
        if (filasCeldas < 2 || columnasCeldas < 2) {
            throw new IllegalArgumentException("El laberinto necesita al menos 2 x 2 celdas");
        }
        if (porcentajeAperturas < 0 || porcentajeAperturas > 1) {
            throw new IllegalArgumentException("El porcentaje de aperturas debe estar entre 0 y 1");
        }
        laberinto = new Laberinto(2 * filasCeldas + 1, 2 * columnasCeldas + 1);
        excavar(1, 1);
        abrirParedesExtra((int) Math.round(filasCeldas * columnasCeldas * porcentajeAperturas));
        return laberinto;
    }

    /** Backtracking recursivo: abre la celda y visita sus vecinas en orden aleatorio. */
    private void excavar(int fila, int columna) {
        laberinto.abrir(fila, columna);
        Direccion[] direcciones = mezclar(Direccion.values());

        for (Direccion d : direcciones) {
            int vecinaFila = fila + 2 * d.getDeltaFila();        // la celda vecina está a 2 casillas
            int vecinaColumna = columna + 2 * d.getDeltaColumna();
            if (esCeldaCerrada(vecinaFila, vecinaColumna)) {
                laberinto.abrir(fila + d.getDeltaFila(), columna + d.getDeltaColumna()); // derribar la pared del medio
                excavar(vecinaFila, vecinaColumna);              // llamada recursiva
            }
        }
        // Caso base implícito: si ninguna vecina está cerrada, el método termina
    }

    /** Una celda vecina sirve si está dentro del borde y todavía es pared. */
    private boolean esCeldaCerrada(int fila, int columna) {
        return fila > 0 && columna > 0
                && fila < laberinto.getFilas() - 1 && columna < laberinto.getColumnas() - 1
                && laberinto.esPared(fila, columna);
    }

    /**
     * Abre paredes que separan dos celdas para formar ciclos.
     * Una pared interna separa celdas si está en (fila impar, columna par)
     * o en (fila par, columna impar).
     */
    private void abrirParedesExtra(int cantidad) {
        int abiertas = 0;
        int intentos = 0;
        while (abiertas < cantidad && intentos < cantidad * 50) {
            intentos++;
            int fila = 1 + aleatorio.nextInt(laberinto.getFilas() - 2);
            int columna = 1 + aleatorio.nextInt(laberinto.getColumnas() - 2);
            boolean separaCeldas = (fila % 2) != (columna % 2);
            if (separaCeldas && laberinto.esPared(fila, columna)) {
                laberinto.abrir(fila, columna);
                abiertas++;
            }
        }
    }

    /** Algoritmo de Fisher-Yates: mezcla una copia del arreglo en O(n). */
    private Direccion[] mezclar(Direccion[] original) {
        Direccion[] copia = new Direccion[original.length];
        for (int i = 0; i < original.length; i++) {
            copia[i] = original[i];
        }
        for (int i = copia.length - 1; i > 0; i--) {
            int j = aleatorio.nextInt(i + 1);
            Direccion temporal = copia[i];
            copia[i] = copia[j];
            copia[j] = temporal;
        }
        return copia;
    }
}
