package laberinto.algoritmos;

import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.Pila;
import laberinto.modelo.Direccion;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Posicion;

/**
 * Búsqueda en PROFUNDIDAD (DFS, Depth-First Search) ITERATIVA con una PILA propia.
 *
 * Idea: avanzar lo más lejos posible por un pasillo. La pila guarda la RUTA
 * ACTUAL: la cima es la casilla donde estoy.
 *  - Si la cima tiene un vecino sin visitar: lo apilo (avanzo).
 *  - Si no tiene: la desapilo (callejón sin salida, retrocedo = backtracking).
 * Cuando la cima es la salida, la pila contiene exactamente el camino.
 *
 * DFS encuentra UN camino, no necesariamente el más corto.
 *
 * Complejidad: tiempo O(V + E) = O(V); cada casilla se apila y desapila una vez
 * y se revisan sus 4 vecinos. Espacio O(V): matriz visitado y la pila (en el
 * peor caso la ruta pasa por todas las casillas).
 */
public class ResolverDFS extends AlgoritmoBusqueda {

    @Override
    public String getNombre() {
        return "DFS iterativo";
    }

    @Override
    public String getEstructura() {
        return "Pila (LIFO)";
    }

    @Override
    public ResultadoBusqueda resolver(Laberinto laberinto, Posicion origen, Posicion destino) {
        validar(laberinto, origen, destino);
        long inicioTiempo = System.nanoTime();

        boolean[][] visitado = new boolean[laberinto.getFilas()][laberinto.getColumnas()];
        Pila<Posicion> pila = new Pila<>();
        ListaDoble<Posicion> ordenVisita = new ListaDoble<>();
        int maximoPila = 0;
        boolean encontrado = false;

        pila.apilar(origen);
        visitado[origen.getFila()][origen.getColumna()] = true;
        ordenVisita.agregarFinal(origen);

        while (!pila.estaVacia()) {
            if (pila.tamano() > maximoPila) {
                maximoPila = pila.tamano();
            }
            Posicion actual = pila.verCima();
            if (actual.equals(destino)) {
                encontrado = true;
                break;
            }
            // Buscar el primer vecino libre y no visitado
            Posicion siguiente = null;
            for (Direccion d : Direccion.values()) {
                Posicion vecino = actual.mover(d);
                if (laberinto.esCamino(vecino) && !visitado[vecino.getFila()][vecino.getColumna()]) {
                    siguiente = vecino;
                    break;
                }
            }
            if (siguiente != null) {
                visitado[siguiente.getFila()][siguiente.getColumna()] = true;
                ordenVisita.agregarFinal(siguiente);
                pila.apilar(siguiente);         // avanzar
            } else {
                pila.desapilar();               // callejón sin salida: retroceder
            }
        }

        // La pila tiene el camino con la salida en la cima: al desapilar
        // e insertar al inicio de la lista queda en orden origen -> destino.
        ListaDoble<Posicion> camino = new ListaDoble<>();
        if (encontrado) {
            while (!pila.estaVacia()) {
                camino.agregarInicio(pila.desapilar());
            }
        }
        long tiempo = System.nanoTime() - inicioTiempo;
        return new ResultadoBusqueda(getNombre(), getEstructura(), ordenVisita, camino, tiempo, maximoPila);
    }
}
