package laberinto.estructuras;

/**
 * Nodo de un árbol binario: un dato y dos hijos (izquierdo y derecho).
 * Solo lo usa {@link ArbolBST}, por eso no es público.
 *
 * @param <T> tipo de dato que guarda el nodo
 */
class NodoArbol<T> {

    private T dato;
    private NodoArbol<T> izquierdo;
    private NodoArbol<T> derecho;

    NodoArbol(T dato) {
        this.dato = dato;
        this.izquierdo = null;  // al crearse es una hoja
        this.derecho = null;
    }

    T getDato() {
        return dato;
    }

    NodoArbol<T> getIzquierdo() {
        return izquierdo;
    }

    void setIzquierdo(NodoArbol<T> izquierdo) {
        this.izquierdo = izquierdo;
    }

    NodoArbol<T> getDerecho() {
        return derecho;
    }

    void setDerecho(NodoArbol<T> derecho) {
        this.derecho = derecho;
    }
}
