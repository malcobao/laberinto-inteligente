package laberinto.modelo;

/**
 * El laberinto, representado con una MATRIZ BIDIMENSIONAL de enteros.
 *
 *   mapa[fila][columna] = CAMINO (0) o PARED (1)
 *
 * Las celdas reales están en posiciones impares y entre dos celdas hay una
 * casilla que puede ser pared o paso. Por eso la matriz mide 2*celdas + 1.
 *
 * Visto como GRAFO: cada casilla de camino es un vértice y dos caminos
 * vecinos (arriba, abajo, izquierda, derecha) están unidos por una arista.
 * Los algoritmos DFS y BFS recorren ese grafo implícito.
 *
 * Acceso a una casilla: O(1). Espacio: O(filas * columnas).
 */
public class Laberinto {

    public static final int CAMINO = 0;
    public static final int PARED = 1;

    private final int[][] mapa;
    private final Posicion inicio;
    private final Posicion salida;

    /**
     * Crea un laberinto lleno de paredes, listo para que el generador lo excave.
     * La entrada queda arriba a la izquierda y la salida abajo a la derecha.
     */
    public Laberinto(int filas, int columnas) {
        if (filas < 5 || columnas < 5) {
            throw new IllegalArgumentException("El laberinto debe medir al menos 5 x 5 casillas");
        }
        if (filas % 2 == 0 || columnas % 2 == 0) {
            throw new IllegalArgumentException("Las dimensiones deben ser impares (celdas separadas por paredes)");
        }
        mapa = new int[filas][columnas];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                mapa[f][c] = PARED;
            }
        }
        inicio = new Posicion(1, 1);
        salida = new Posicion(filas - 2, columnas - 2);
    }

    private Laberinto(int[][] mapa, Posicion inicio, Posicion salida) {
        this.mapa = mapa;
        this.inicio = inicio;
        this.salida = salida;
    }

    /**
     * Construye un laberinto a partir de texto. Útil para pruebas y para
     * explicar los algoritmos con un ejemplo pequeño.
     *   '#' = pared, '.' = camino, 'E' = entrada, 'S' = salida
     */
    public static Laberinto desdeTexto(String... lineas) {
        if (lineas == null || lineas.length == 0) {
            throw new IllegalArgumentException("El texto del laberinto está vacío");
        }
        int filas = lineas.length;
        int columnas = lineas[0].length();
        int[][] mapa = new int[filas][columnas];
        Posicion inicio = null;
        Posicion salida = null;

        for (int f = 0; f < filas; f++) {
            if (lineas[f].length() != columnas) {
                throw new IllegalArgumentException("Todas las filas deben tener " + columnas + " caracteres (fila " + f + ")");
            }
            for (int c = 0; c < columnas; c++) {
                char simbolo = lineas[f].charAt(c);
                switch (simbolo) {
                    case '#':
                        mapa[f][c] = PARED;
                        break;
                    case '.':
                        mapa[f][c] = CAMINO;
                        break;
                    case 'E':
                        mapa[f][c] = CAMINO;
                        inicio = new Posicion(f, c);
                        break;
                    case 'S':
                        mapa[f][c] = CAMINO;
                        salida = new Posicion(f, c);
                        break;
                    default:
                        throw new IllegalArgumentException("Símbolo no válido '" + simbolo + "' en (" + f + ", " + c + ")");
                }
            }
        }
        if (inicio == null || salida == null) {
            throw new IllegalArgumentException("El laberinto necesita una entrada 'E' y una salida 'S'");
        }
        return new Laberinto(mapa, inicio, salida);
    }

    public int getFilas() {
        return mapa.length;
    }

    public int getColumnas() {
        return mapa[0].length;
    }

    public boolean enRango(int fila, int columna) {
        return fila >= 0 && fila < getFilas() && columna >= 0 && columna < getColumnas();
    }

    /** true si la casilla existe y se puede pisar. O(1). */
    public boolean esCamino(int fila, int columna) {
        return enRango(fila, columna) && mapa[fila][columna] == CAMINO;
    }

    public boolean esCamino(Posicion p) {
        return p != null && esCamino(p.getFila(), p.getColumna());
    }

    public boolean esPared(int fila, int columna) {
        return enRango(fila, columna) && mapa[fila][columna] == PARED;
    }

    /** Convierte una casilla en camino (lo usa el generador). */
    public void abrir(int fila, int columna) {
        if (!enRango(fila, columna)) {
            throw new IndexOutOfBoundsException("La casilla (" + fila + ", " + columna + ") está fuera del laberinto");
        }
        mapa[fila][columna] = CAMINO;
    }

    /** Cantidad de casillas de camino = cantidad de vértices V del grafo. O(filas * columnas). */
    public int contarCaminos() {
        int total = 0;
        for (int f = 0; f < getFilas(); f++) {
            for (int c = 0; c < getColumnas(); c++) {
                if (mapa[f][c] == CAMINO) {
                    total++;
                }
            }
        }
        return total;
    }

    /** Cuántos vecinos de camino tiene una posición (3 o más = bifurcación). */
    public int contarVecinosLibres(Posicion p) {
        int libres = 0;
        for (Direccion d : Direccion.values()) {
            if (esCamino(p.mover(d))) {
                libres++;
            }
        }
        return libres;
    }

    public Posicion getInicio() {
        return inicio;
    }

    public Posicion getSalida() {
        return salida;
    }

    /** Dibuja el laberinto como texto ('#', '.', 'E', 'S'). */
    @Override
    public String toString() {
        StringBuilder texto = new StringBuilder();
        for (int f = 0; f < getFilas(); f++) {
            for (int c = 0; c < getColumnas(); c++) {
                if (inicio.getFila() == f && inicio.getColumna() == c) {
                    texto.append('E');
                } else if (salida.getFila() == f && salida.getColumna() == c) {
                    texto.append('S');
                } else {
                    texto.append(mapa[f][c] == PARED ? '#' : '.');
                }
            }
            texto.append('\n');
        }
        return texto.toString();
    }
}
