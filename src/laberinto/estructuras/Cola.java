package laberinto.estructuras;

/**
 * Cola (Queue) genérica implementada con nodos enlazados.
 *
 * Principio FIFO (First In, First Out): el primero en entrar es el primero
 * en salir. Se encola por el final y se desencola por el frente.
 *
 * Uso en el juego: búsqueda BFS (anchura). La cola hace que el laberinto se
 * explore "por capas" de distancia, por eso BFS encuentra el camino más corto.
 *
 * Complejidad: encolar, desencolar, verFrente, estaVacia y tamano son O(1),
 * gracias a que se guarda una referencia al frente y otra al final.
 * Espacio: O(n).
 *
 * @param <T> tipo de los elementos
 */
public class Cola<T> {

    private Nodo<T> frente;  // de aquí se saca
    private Nodo<T> fin;     // aquí se agrega
    private int tamano;

    public Cola() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    /** Agrega un elemento al final de la cola. O(1). */
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato, null);
        if (estaVacia()) {
            // Caso 1: cola vacía, el nodo es a la vez frente y fin
            frente = nuevo;
            fin = nuevo;
        } else {
            // Caso 2: se enlaza después del último y pasa a ser el nuevo fin
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        tamano++;
    }

    /** Saca y devuelve el elemento del frente. O(1). */
    public T desencolar() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La cola está vacía: no hay nada que desencolar");
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null; // se sacó el último elemento
        }
        tamano--;
        return dato;
    }

    /** Devuelve el elemento del frente sin sacarlo. O(1). */
    public T verFrente() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La cola está vacía: no tiene frente");
        }
        return frente.getDato();
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamano() {
        return tamano;
    }

    public void vaciar() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    /** Muestra la cola desde el frente hasta el final. O(n). */
    @Override
    public String toString() {
        StringBuilder texto = new StringBuilder("[frente -> ");
        Nodo<T> aux = frente;
        while (aux != null) {
            texto.append(aux.getDato());
            if (aux.getSiguiente() != null) {
                texto.append(", ");
            }
            aux = aux.getSiguiente();
        }
        return texto.append("]").toString();
    }
}
