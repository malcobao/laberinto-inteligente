package laberinto.algoritmos;

import laberinto.estructuras.Cola;
import laberinto.estructuras.ListaDoble;
import laberinto.modelo.Direccion;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Posicion;

/**
 * Búsqueda en ANCHURA (BFS, Breadth-First Search) con una COLA propia.
 *
 * Idea: desde el origen se visitan primero todas las casillas a distancia 1,
 * luego las de distancia 2, y así sucesivamente ("ondas" o capas). La cola
 * FIFO garantiza ese orden, por eso BFS SIEMPRE encuentra el camino más corto
 * en un laberinto donde cada paso cuesta lo mismo.
 *
 * Para reconstruir el camino se guarda en la matriz "padre" desde qué casilla
 * se llegó a cada una; al final se recorre de la salida hacia atrás y se
 * inserta al inicio de una lista doble (agregarInicio es O(1)).
 *
 * Complejidad: tiempo O(V + E), cada casilla entra a la cola una sola vez y se
 * revisan sus 4 vecinos. Como E <= 4V, queda O(V) = O(filas * columnas).
 * Espacio O(V): matrices visitado/padre y la cola.
 */
public class ResolverBFS extends AlgoritmoBusqueda {

    @Override
    public String getNombre() {
        return "BFS";
    }

    @Override
    public String getEstructura() {
        return "Cola (FIFO)";
    }

    @Override
    public ResultadoBusqueda resolver(Laberinto laberinto, Posicion origen, Posicion destino) {
        validar(laberinto, origen, destino);
        long inicioTiempo = System.nanoTime();

        boolean[][] visitado = new boolean[laberinto.getFilas()][laberinto.getColumnas()];
        Posicion[][] padre = new Posicion[laberinto.getFilas()][laberinto.getColumnas()];
        Cola<Posicion> cola = new Cola<>();
        ListaDoble<Posicion> ordenVisita = new ListaDoble<>();
        int maximoCola = 0;
        boolean encontrado = false;

        cola.encolar(origen);
        visitado[origen.getFila()][origen.getColumna()] = true;

        while (!cola.estaVacia()) {
            if (cola.tamano() > maximoCola) {
                maximoCola = cola.tamano();
            }
            Posicion actual = cola.desencolar();      // el que llegó primero sale primero
            ordenVisita.agregarFinal(actual);

            if (actual.equals(destino)) {
                encontrado = true;
                break;
            }
            for (Direccion d : Direccion.values()) {
                Posicion vecino = actual.mover(d);
                if (laberinto.esCamino(vecino) && !visitado[vecino.getFila()][vecino.getColumna()]) {
                    visitado[vecino.getFila()][vecino.getColumna()] = true;  // se marca al encolar: entra una sola vez
                    padre[vecino.getFila()][vecino.getColumna()] = actual;
                    cola.encolar(vecino);
                }
            }
        }

        ListaDoble<Posicion> camino = new ListaDoble<>();
        if (encontrado) {
            // Reconstrucción: de la salida hacia el origen siguiendo a los padres
            Posicion paso = destino;
            while (paso != null) {
                camino.agregarInicio(paso);
                paso = padre[paso.getFila()][paso.getColumna()];
            }
        }
        long tiempo = System.nanoTime() - inicioTiempo;
        return new ResultadoBusqueda(getNombre(), getEstructura(), ordenVisita, camino, tiempo, maximoCola);
    }
}
