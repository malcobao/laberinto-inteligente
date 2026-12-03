package laberinto.estructuras;

/**
 * Nodo de una lista simplemente enlazada: guarda un dato y la
 * referencia al nodo siguiente. Lo usan la {@link Pila} y la {@link Cola}.
 *
 * Los atributos son private y se manejan con getters y setters
 * (encapsulamiento). La clase no es pública: solo las estructuras de
 * este paquete pueden crear y enlazar nodos.
 *
 * @param <T> tipo de dato que guarda el nodo
 */
class Nodo<T> {

    private T dato;
    private Nodo<T> siguiente;

    Nodo(T dato, Nodo<T> siguiente) {
        this.dato = dato;
        this.siguiente = siguiente;
    }

    T getDato() {
        return dato;
    }

    void setDato(T dato) {
        this.dato = dato;
    }

    Nodo<T> getSiguiente() {
        return siguiente;
    }

    void setSiguiente(Nodo<T> siguiente) {
        this.siguiente = siguiente;
    }
}
