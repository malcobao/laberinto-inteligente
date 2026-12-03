package laberinto.estructuras;

/**
 * Nodo de la lista doblemente enlazada (L.D.E.).
 *
 * Tiene tres partes:
 *  - dato: la información que guarda.
 *  - siguiente: referencia al nodo posterior.
 *  - anterior: referencia al nodo previo.
 *
 * Encapsulamiento: fuera del paquete solo se pueden LEER los enlaces
 * (getters públicos). Los setters son de paquete, así únicamente la
 * {@link ListaDoble} puede cambiar los punteros y la estructura nunca
 * queda corrupta.
 *
 * @param <T> tipo de dato que guarda el nodo
 */
public class NodoDoble<T> {

    private T dato;
    private NodoDoble<T> siguiente;
    private NodoDoble<T> anterior;

    NodoDoble(T dato, NodoDoble<T> anterior, NodoDoble<T> siguiente) {
        this.dato = dato;
        this.anterior = anterior;
        this.siguiente = siguiente;
    }

    public T getDato() {
        return dato;
    }

    public NodoDoble<T> getSiguiente() {
        return siguiente;
    }

    public NodoDoble<T> getAnterior() {
        return anterior;
    }

    void setSiguiente(NodoDoble<T> siguiente) {
        this.siguiente = siguiente;
    }

    void setAnterior(NodoDoble<T> anterior) {
        this.anterior = anterior;
    }
}
