package laberinto.algoritmos;

import laberinto.estructuras.ListaDoble;
import laberinto.modelo.Direccion;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Posicion;

/**
 * Búsqueda en PROFUNDIDAD (DFS) RECURSIVA.
 *
 * No usa una pila propia: usa la PILA DE LLAMADAS de Java. Cada llamada a
 * buscar() es una casilla de la ruta actual; cuando una llamada devuelve
 * false, Java la "desapila" y se vuelve a la casilla anterior (backtracking).
 *
 *  Caso base 1: la casilla es pared, está fuera del mapa o ya fue visitada -> false.
 *  Caso base 2: la casilla es la salida -> true.
 *  Caso recursivo: probar las 4 direcciones; si alguna llega a la salida -> true.
 *
 * Explora en el mismo orden que {@link ResolverDFS}, así que ambos dan el
 * mismo resultado: la recursión es una pila escondida.
 *
 * Complejidad: tiempo O(V + E) = O(V). Espacio O(V): matriz visitado más
 * la profundidad de la recursión (hasta V llamadas en el peor caso).
 */
public class ResolverDFSRecursivo extends AlgoritmoBusqueda {

    // Estado de la búsqueda actual (se reinicia en cada llamada a resolver)
    private Laberinto laberinto;
    private Posicion destino;
    private boolean[][] visitado;
    private ListaDoble<Posicion> ordenVisita;
    private ListaDoble<Posicion> camino;
    private int profundidadMaxima;

    @Override
    public String getNombre() {
        return "DFS recursivo";
    }

    @Override
    public String getEstructura() {
        return "Pila de llamadas (recursión)";
    }

    @Override
    public ResultadoBusqueda resolver(Laberinto laberinto, Posicion origen, Posicion destino) {
        validar(laberinto, origen, destino);
        long inicioTiempo = System.nanoTime();

        this.laberinto = laberinto;
        this.destino = destino;
        this.visitado = new boolean[laberinto.getFilas()][laberinto.getColumnas()];
        this.ordenVisita = new ListaDoble<>();
        this.camino = new ListaDoble<>();
        this.profundidadMaxima = 0;

        try {
            buscar(origen, 1);
        } catch (StackOverflowError e) {
            // Manejo de errores: un laberinto gigante podría agotar la pila de llamadas
            throw new IllegalStateException("El laberinto es demasiado grande para la versión recursiva; usa DFS iterativo o BFS.");
        }
        long tiempo = System.nanoTime() - inicioTiempo;
        return new ResultadoBusqueda(getNombre(), getEstructura(), ordenVisita, camino, tiempo, profundidadMaxima);
    }

    /** Devuelve true si desde "actual" se puede llegar a la salida. */
    private boolean buscar(Posicion actual, int profundidad) {
        // Caso base 1: no se puede pisar o ya pasamos por aquí
        if (!laberinto.esCamino(actual) || visitado[actual.getFila()][actual.getColumna()]) {
            return false;
        }
        visitado[actual.getFila()][actual.getColumna()] = true;
        ordenVisita.agregarFinal(actual);
        if (profundidad > profundidadMaxima) {
            profundidadMaxima = profundidad;
        }

        // Caso base 2: llegamos a la salida
        if (actual.equals(destino)) {
            camino.agregarInicio(actual);
            return true;
        }

        // Caso recursivo: probar cada dirección
        for (Direccion d : Direccion.values()) {
            if (buscar(actual.mover(d), profundidad + 1)) {
                camino.agregarInicio(actual);   // al volver de la recursión se arma el camino
                return true;
            }
        }
        return false;                           // ninguna dirección sirvió: retroceder
    }
}
