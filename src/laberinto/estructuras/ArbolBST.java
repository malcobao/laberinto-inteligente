package laberinto.estructuras;

/**
 * Árbol Binario de Búsqueda (BST) genérico. Estructura NO lineal.
 *
 * Regla: para cada nodo, los datos menores o iguales van al subárbol izquierdo
 * y los mayores al subárbol derecho. Por eso el recorrido INORDEN
 * (izquierdo - raíz - derecho) devuelve los datos ordenados de menor a mayor.
 * Los empates van a la izquierda: así el recorrido inorden inverso muestra
 * primero el dato que llegó antes, igual que MergeSort (que es estable).
 *
 * Uso en el juego: guarda los puntajes del ranking. Al insertar un puntaje
 * queda en su lugar, y el recorrido inorden inverso entrega el TOP de
 * jugadores sin tener que ordenar.
 *
 * Todos los métodos principales son RECURSIVOS: un árbol se define a sí mismo
 * (cada hijo es la raíz de un subárbol), así que la recursión es natural.
 *
 * Complejidad (h = altura del árbol):
 *  insertar, contiene, maximo, minimo: O(h). Promedio O(log n), peor caso O(n)
 *  si los datos llegan ya ordenados (el árbol se vuelve una "lista").
 *  recorridos, altura: O(n).
 *  Espacio: O(n) nodos + O(h) de la pila de llamadas recursivas.
 *
 * @param <T> tipo comparable de los datos
 */
public class ArbolBST<T extends Comparable<T>> {

    private NodoArbol<T> raiz;
    private int tamano;

    public ArbolBST() {
        raiz = null;
        tamano = 0;
    }

    /** Inserta un dato respetando la regla del BST. O(h). */
    public void insertar(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("No se puede insertar un dato nulo en el árbol");
        }
        raiz = insertar(raiz, dato);
        tamano++;
    }

    private NodoArbol<T> insertar(NodoArbol<T> nodo, T dato) {
        // Caso base: lugar vacío, aquí va el nuevo nodo (hoja)
        if (nodo == null) {
            return new NodoArbol<>(dato);
        }
        // Caso recursivo: bajar a la izquierda (menor o igual) o a la derecha (mayor)
        if (dato.compareTo(nodo.getDato()) <= 0) {
            nodo.setIzquierdo(insertar(nodo.getIzquierdo(), dato));
        } else {
            nodo.setDerecho(insertar(nodo.getDerecho(), dato));
        }
        return nodo;
    }

    /** Indica si el dato está en el árbol. O(h). */
    public boolean contiene(T dato) {
        return contiene(raiz, dato);
    }

    private boolean contiene(NodoArbol<T> nodo, T dato) {
        if (nodo == null) {
            return false;                       // caso base: no está
        }
        int comparacion = dato.compareTo(nodo.getDato());
        if (comparacion == 0) {
            return true;                        // caso base: encontrado
        }
        if (comparacion < 0) {
            return contiene(nodo.getIzquierdo(), dato);
        }
        return contiene(nodo.getDerecho(), dato);
    }

    /** Altura = cantidad de niveles. Árbol vacío = 0. O(n). */
    public int altura() {
        return altura(raiz);
    }

    private int altura(NodoArbol<T> nodo) {
        if (nodo == null) {
            return 0;
        }
        int alturaIzquierda = altura(nodo.getIzquierdo());
        int alturaDerecha = altura(nodo.getDerecho());
        return Math.max(alturaIzquierda, alturaDerecha) + 1;
    }

    /** Llena la lista con los datos de menor a mayor (recorrido inorden). O(n). */
    public void recorridoInorden(ListaDoble<T> destino) {
        inorden(raiz, destino);
    }

    private void inorden(NodoArbol<T> nodo, ListaDoble<T> destino) {
        if (nodo != null) {
            inorden(nodo.getIzquierdo(), destino);
            destino.agregarFinal(nodo.getDato());
            inorden(nodo.getDerecho(), destino);
        }
    }

    /**
     * Devuelve los n datos mayores, de mayor a menor (inorden inverso:
     * derecho - raíz - izquierdo). Se detiene al juntar n datos. O(h + n).
     */
    public ListaDoble<T> obtenerMayores(int n) {
        ListaDoble<T> resultado = new ListaDoble<>();
        if (n > 0) {
            inordenInverso(raiz, resultado, n);
        }
        return resultado;
    }

    private void inordenInverso(NodoArbol<T> nodo, ListaDoble<T> destino, int limite) {
        if (nodo == null || destino.tamano() >= limite) {
            return;
        }
        inordenInverso(nodo.getDerecho(), destino, limite);
        if (destino.tamano() < limite) {
            destino.agregarFinal(nodo.getDato());
        }
        inordenInverso(nodo.getIzquierdo(), destino, limite);
    }

    /**
     * Cuenta cuántos datos son estrictamente mayores que el dado.
     * Sirve para saber la posición en el ranking: posición = mayores + 1.
     * Poda: si el nodo no es mayor, su subárbol izquierdo tampoco lo es.
     */
    public int contarMayores(T dato) {
        return contarMayores(raiz, dato);
    }

    private int contarMayores(NodoArbol<T> nodo, T dato) {
        if (nodo == null) {
            return 0;
        }
        if (nodo.getDato().compareTo(dato) > 0) {
            return 1 + contarMayores(nodo.getIzquierdo(), dato) + contarMayores(nodo.getDerecho(), dato);
        }
        return contarMayores(nodo.getDerecho(), dato);
    }

    /** El mayor dato está en el nodo más a la derecha. O(h). */
    public T maximo() {
        if (raiz == null) {
            throw new EstructuraVaciaException("El árbol está vacío: no tiene máximo");
        }
        NodoArbol<T> aux = raiz;
        while (aux.getDerecho() != null) {
            aux = aux.getDerecho();
        }
        return aux.getDato();
    }

    /** El menor dato está en el nodo más a la izquierda. O(h). */
    public T minimo() {
        if (raiz == null) {
            throw new EstructuraVaciaException("El árbol está vacío: no tiene mínimo");
        }
        NodoArbol<T> aux = raiz;
        while (aux.getIzquierdo() != null) {
            aux = aux.getIzquierdo();
        }
        return aux.getDato();
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public int tamano() {
        return tamano;
    }

    public void vaciar() {
        raiz = null;
        tamano = 0;
    }
}
