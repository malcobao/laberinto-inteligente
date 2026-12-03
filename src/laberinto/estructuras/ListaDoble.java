package laberinto.estructuras;

/**
 * Lista doblemente enlazada genérica, con punteros a inicio y fin y un
 * contador de elementos (como se vio en clase).
 *
 * Ventaja principal: se puede recorrer en AMBOS sentidos y agregar o quitar
 * elementos en los extremos en O(1).
 *
 * Uso en el juego:
 *  - Recorrido del jugador: guarda cada paso para la repetición de la partida,
 *    que avanza (siguiente) y retrocede (anterior) paso a paso en O(1).
 *  - Orden de visita y camino de los algoritmos DFS y BFS.
 *  - Historial de partidas del ranking.
 *
 * Complejidad:
 *  agregarInicio, agregarFinal, eliminarInicio, eliminarFinal: O(1)
 *  obtener(indice): O(n) (recorre desde el extremo más cercano, n/2 pasos como máximo)
 *  mostrarInicioFin, mostrarFinInicio: O(n)
 *
 * @param <T> tipo de los elementos
 */
public class ListaDoble<T> {

    private NodoDoble<T> inicio;  // primer nodo
    private NodoDoble<T> fin;     // último nodo
    private int cantidad;         // cantidad de nodos

    public ListaDoble() {
        inicio = null;
        fin = null;
        cantidad = 0;
    }

    public boolean estaVacia() {
        return inicio == null && fin == null;
    }

    /** Inserta un elemento al principio de la lista. O(1). */
    public void agregarInicio(T dato) {
        if (estaVacia()) {
            // Caso 1: lista vacía, el nodo es inicio y fin a la vez
            inicio = new NodoDoble<>(dato, null, null);
            fin = inicio;
        } else {
            // Caso 2: el nuevo nodo apunta al antiguo inicio y este apunta atrás al nuevo
            NodoDoble<T> nuevo = new NodoDoble<>(dato, null, inicio);
            inicio.setAnterior(nuevo);
            inicio = nuevo;
        }
        cantidad++;
    }

    /** Inserta un elemento al final de la lista. O(1) gracias al puntero fin. */
    public void agregarFinal(T dato) {
        if (estaVacia()) {
            inicio = new NodoDoble<>(dato, null, null);
            fin = inicio;
        } else {
            // El anterior del nuevo nodo es el antiguo fin
            NodoDoble<T> nuevo = new NodoDoble<>(dato, fin, null);
            fin.setSiguiente(nuevo);
            fin = nuevo;
        }
        cantidad++;
    }

    /** Quita y devuelve el primer elemento. O(1). */
    public T eliminarInicio() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La lista está vacía: no se puede eliminar el inicio");
        }
        T dato = inicio.getDato();
        if (inicio == fin) {
            // Había un solo nodo
            inicio = null;
            fin = null;
        } else {
            inicio = inicio.getSiguiente();
            inicio.setAnterior(null);
        }
        cantidad--;
        return dato;
    }

    /** Quita y devuelve el último elemento. O(1): no hay que recorrer gracias a "anterior". */
    public T eliminarFinal() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La lista está vacía: no se puede eliminar el final");
        }
        T dato = fin.getDato();
        if (inicio == fin) {
            inicio = null;
            fin = null;
        } else {
            fin = fin.getAnterior();
            fin.setSiguiente(null);
        }
        cantidad--;
        return dato;
    }

    /**
     * Devuelve el elemento de la posición indicada (0 = inicio).
     * Recorre desde el extremo más cercano: como máximo n/2 pasos, O(n).
     */
    public T obtener(int indice) {
        if (indice < 0 || indice >= cantidad) {
            throw new IndexOutOfBoundsException("Índice " + indice + " fuera de la lista de tamaño " + cantidad);
        }
        NodoDoble<T> aux;
        if (indice < cantidad / 2) {
            aux = inicio;
            for (int i = 0; i < indice; i++) {
                aux = aux.getSiguiente();
            }
        } else {
            aux = fin;
            for (int i = cantidad - 1; i > indice; i--) {
                aux = aux.getAnterior();
            }
        }
        return aux.getDato();
    }

    public T getPrimero() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La lista está vacía: no tiene primer elemento");
        }
        return inicio.getDato();
    }

    public T getUltimo() {
        if (estaVacia()) {
            throw new EstructuraVaciaException("La lista está vacía: no tiene último elemento");
        }
        return fin.getDato();
    }

    /** Primer nodo, para recorrer hacia adelante con getSiguiente(). */
    public NodoDoble<T> getInicio() {
        return inicio;
    }

    /** Último nodo, para recorrer hacia atrás con getAnterior(). */
    public NodoDoble<T> getFin() {
        return fin;
    }

    public int tamano() {
        return cantidad;
    }

    public void vaciar() {
        inicio = null;
        fin = null;
        cantidad = 0;
    }

    /** Recorre la lista de inicio a fin. O(n). */
    public String mostrarInicioFin() {
        StringBuilder salida = new StringBuilder();
        NodoDoble<T> aux = inicio;
        while (aux != null) {
            salida.append(aux.getDato());
            if (aux.getSiguiente() != null) {
                salida.append(", ");
            }
            aux = aux.getSiguiente();
        }
        return salida.toString();
    }

    /** Recorre la lista de fin a inicio usando el puntero anterior. O(n). */
    public String mostrarFinInicio() {
        StringBuilder salida = new StringBuilder();
        NodoDoble<T> aux = fin;
        while (aux != null) {
            salida.append(aux.getDato());
            if (aux.getAnterior() != null) {
                salida.append(", ");
            }
            aux = aux.getAnterior();
        }
        return salida.toString();
    }

    @Override
    public String toString() {
        return "[" + mostrarInicioFin() + "]";
    }
}
