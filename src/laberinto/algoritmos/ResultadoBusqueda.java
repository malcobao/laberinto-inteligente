package laberinto.algoritmos;

import laberinto.estructuras.ListaDoble;
import laberinto.modelo.Posicion;

/**
 * Lo que devuelve un algoritmo de búsqueda:
 *  - ordenVisita: casillas en el orden en que se exploraron (para animarlas).
 *  - camino: casillas desde el origen hasta el destino (vacío si no hay camino).
 *  - tiempo de ejecución y tamaño máximo que alcanzó su estructura (pila o cola).
 */
public class ResultadoBusqueda {

    private final String algoritmo;
    private final String estructura;
    private final ListaDoble<Posicion> ordenVisita;
    private final ListaDoble<Posicion> camino;
    private final long tiempoNanos;
    private final int maximoEnEstructura;

    public ResultadoBusqueda(String algoritmo, String estructura, ListaDoble<Posicion> ordenVisita,
                             ListaDoble<Posicion> camino, long tiempoNanos, int maximoEnEstructura) {
        this.algoritmo = algoritmo;
        this.estructura = estructura;
        this.ordenVisita = ordenVisita;
        this.camino = camino;
        this.tiempoNanos = tiempoNanos;
        this.maximoEnEstructura = maximoEnEstructura;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getEstructura() {
        return estructura;
    }

    public ListaDoble<Posicion> getOrdenVisita() {
        return ordenVisita;
    }

    public ListaDoble<Posicion> getCamino() {
        return camino;
    }

    public boolean encontroCamino() {
        return !camino.estaVacia();
    }

    public int getCeldasVisitadas() {
        return ordenVisita.tamano();
    }

    /** Cantidad de pasos del camino (casillas - 1). 0 si no hay camino. */
    public int getPasos() {
        return camino.estaVacia() ? 0 : camino.tamano() - 1;
    }

    public long getTiempoNanos() {
        return tiempoNanos;
    }

    public double getTiempoMilisegundos() {
        return tiempoNanos / 1_000_000.0;
    }

    public int getMaximoEnEstructura() {
        return maximoEnEstructura;
    }
}
