package laberinto.algoritmos;

import laberinto.modelo.CriterioOrden;
import laberinto.modelo.Puntaje;

/**
 * Algoritmos de ordenamiento para el ranking.
 *
 * MERGESORT (el que usa el juego), "divide y vencerás", RECURSIVO:
 *  1. Dividir el arreglo en dos mitades.
 *  2. Ordenar cada mitad (llamada recursiva).
 *  3. Mezclar las dos mitades ordenadas en una sola.
 *  Caso base: un tramo de 0 o 1 elemento ya está ordenado.
 *
 * Por qué MergeSort:
 *  - O(n log n) SIEMPRE (mejor, promedio y peor caso), a diferencia de
 *    QuickSort que puede caer a O(n²).
 *  - Es ESTABLE: si dos puntajes empatan, conservan su orden original
 *    (el que jugó primero queda primero). Esto importa en un ranking.
 *  - Costo: espacio extra O(n) por el arreglo auxiliar.
 *
 * BURBUJA se incluye solo para COMPARAR tiempos en las pruebas (O(n²)).
 */
public final class Ordenamiento {

    private Ordenamiento() {
        // Clase de utilidades: no se crean objetos
    }

    /** Ordena el arreglo según el criterio. Tiempo O(n log n), espacio O(n). */
    public static void mergeSort(Puntaje[] arreglo, CriterioOrden criterio) {
        if (arreglo == null || criterio == null) {
            throw new IllegalArgumentException("Se necesita un arreglo y un criterio para ordenar");
        }
        if (arreglo.length < 2) {
            return;
        }
        Puntaje[] auxiliar = new Puntaje[arreglo.length];
        mergeSort(arreglo, auxiliar, 0, arreglo.length - 1, criterio);
    }

    private static void mergeSort(Puntaje[] arreglo, Puntaje[] auxiliar, int izquierda, int derecha,
                                  CriterioOrden criterio) {
        // Caso base: 0 o 1 elemento
        if (izquierda >= derecha) {
            return;
        }
        int medio = izquierda + (derecha - izquierda) / 2;   // así se evita desbordar int
        mergeSort(arreglo, auxiliar, izquierda, medio, criterio);       // ordenar mitad izquierda
        mergeSort(arreglo, auxiliar, medio + 1, derecha, criterio);     // ordenar mitad derecha
        mezclar(arreglo, auxiliar, izquierda, medio, derecha, criterio); // unir
    }

    /** Une dos tramos ya ordenados: [izquierda..medio] y [medio+1..derecha]. O(n). */
    private static void mezclar(Puntaje[] arreglo, Puntaje[] auxiliar, int izquierda, int medio, int derecha,
                                CriterioOrden criterio) {
        for (int k = izquierda; k <= derecha; k++) {
            auxiliar[k] = arreglo[k];
        }
        int i = izquierda;      // recorre la mitad izquierda
        int j = medio + 1;      // recorre la mitad derecha
        for (int k = izquierda; k <= derecha; k++) {
            if (i > medio) {
                arreglo[k] = auxiliar[j++];                     // se acabó la izquierda
            } else if (j > derecha) {
                arreglo[k] = auxiliar[i++];                     // se acabó la derecha
            } else if (criterio.comparar(auxiliar[j], auxiliar[i]) < 0) {
                arreglo[k] = auxiliar[j++];                     // el derecho va antes
            } else {
                arreglo[k] = auxiliar[i++];                     // empate: va el izquierdo (estable)
            }
        }
    }

    /** Burbuja: compara vecinos e intercambia. O(n²). Solo para comparar en pruebas. */
    public static void burbuja(Puntaje[] arreglo, CriterioOrden criterio) {
        if (arreglo == null || criterio == null) {
            throw new IllegalArgumentException("Se necesita un arreglo y un criterio para ordenar");
        }
        for (int i = 0; i < arreglo.length - 1; i++) {
            boolean huboCambio = false;
            for (int j = 0; j < arreglo.length - 1 - i; j++) {
                if (criterio.comparar(arreglo[j + 1], arreglo[j]) < 0) {
                    Puntaje temporal = arreglo[j];
                    arreglo[j] = arreglo[j + 1];
                    arreglo[j + 1] = temporal;
                    huboCambio = true;
                }
            }
            if (!huboCambio) {
                return;     // ya está ordenado: mejor caso O(n)
            }
        }
    }

    /** Verifica que el arreglo esté ordenado según el criterio. O(n). */
    public static boolean estaOrdenado(Puntaje[] arreglo, CriterioOrden criterio) {
        for (int i = 1; i < arreglo.length; i++) {
            if (criterio.comparar(arreglo[i], arreglo[i - 1]) < 0) {
                return false;
            }
        }
        return true;
    }
}
