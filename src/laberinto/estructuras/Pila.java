package laberinto.estructuras;

/**
 * Pila (Stack) genérica implementada con nodos enlazados.
 *
 * Principio LIFO (Last In, First Out): el último elemento en entrar es el
 * primero en salir. Solo se trabaja con la cima.
 *
 * Uso en el juego:
 *  - Deshacer movimientos del jugador (cada paso se apila; deshacer = desapilar).
 *  - Búsqueda DFS iterativa: la pila guarda la ruta actual dentro del laberinto.
 *
 * Complejidad: apilar, desapilar, verCima, estaVacia y tamano son O(1).
 * Espacio: O(n), un nodo por elemento.
 *
 * @param <T> tipo de los elementos
 */
public class Pila<T> {

    private Nodo<T> cima;   // nodo que está arriba de la pila
    private int tamano;     // cantidad de elementos

    public Pila() {
        cima = null;
        tamano = 0;
    }

    /** Coloca un elemento en la cima. O(1). */
    public void apilar(T dato) {
        // El nuevo nodo apunta a la cima anterior y pasa a ser la nueva cima
        cima = new Nodo<>(dato, cima);
        tamano++;
    }

    /** Saca y devuelve el elemento de la cima. O(1). */
    public T desapilar() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La pila está vacía: no hay nada que desapilar");
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamano--;
        return dato;
    }

    /** Devuelve el elemento de la cima sin sacarlo. O(1). */
    public T verCima() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La pila está vacía: no tiene cima");
        }
        return cima.getDato();
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamano() {
        return tamano;
    }

    /** Elimina todos los elementos. O(1): el recolector de basura libera los nodos. */
    public void vaciar() {
        cima = null;
        tamano = 0;
    }

    /** Muestra la pila desde la cima hacia el fondo. O(n). */
    @Override
    public String toString() {
        // StringBuilder: concatenar String dentro de un bucle sería O(n²)
        StringBuilder texto = new StringBuilder("[cima -> ");
        Nodo<T> aux = cima;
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
