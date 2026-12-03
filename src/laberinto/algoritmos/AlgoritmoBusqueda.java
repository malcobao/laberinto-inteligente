package laberinto.algoritmos;

import laberinto.modelo.Laberinto;
import laberinto.modelo.Posicion;

/**
 * Molde común de los algoritmos que resuelven el laberinto.
 *
 * Patrón de diseño STRATEGY: el controlador trabaja con un AlgoritmoBusqueda
 * sin saber si por dentro es DFS con pila, DFS recursivo o BFS con cola.
 * Agregar otro algoritmo (por ejemplo A*) solo requiere una nueva subclase.
 */
public abstract class AlgoritmoBusqueda {

    /** Nombre que se muestra en la interfaz. */
    public abstract String getNombre();

    /** Estructura de datos que usa internamente. */
    public abstract String getEstructura();

    /** Busca un camino desde el origen hasta el destino. */
    public abstract ResultadoBusqueda resolver(Laberinto laberinto, Posicion origen, Posicion destino);

    /** Revisa los datos antes de buscar (manejo de errores). */
    protected void validar(Laberinto laberinto, Posicion origen, Posicion destino) {
        if (laberinto == null || origen == null || destino == null) {
            throw new IllegalArgumentException("Faltan datos para la búsqueda");
        }
        if (!laberinto.esCamino(origen) || !laberinto.esCamino(destino)) {
            throw new IllegalArgumentException("El origen y el destino deben ser casillas de camino");
        }
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
