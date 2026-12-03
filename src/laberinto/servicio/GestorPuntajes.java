package laberinto.servicio;

import java.io.IOException;
import java.util.HashMap;

import laberinto.algoritmos.Ordenamiento;
import laberinto.estructuras.ArbolBST;
import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.modelo.CriterioOrden;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Jugador;
import laberinto.modelo.Puntaje;
import laberinto.persistencia.ArchivoPuntajes;

/**
 * Administra el ranking. Cada puntaje se guarda en TRES estructuras, y cada
 * una resuelve una consulta distinta de forma eficiente:
 *
 *  - ListaDoble<Puntaje> historial: todas las partidas en orden cronológico.
 *    Agregar al final O(1). Es la base para ordenar por cualquier criterio.
 *
 *  - ArbolBST<Puntaje> arbolRanking: ordenado por puntos mientras se inserta
 *    (O(log n) promedio). El TOP se obtiene con un recorrido inorden inverso,
 *    sin ordenar nada.
 *
 *  - HashMap<String, Jugador> jugadores: perfil de cada jugador por su nombre.
 *    Buscar un jugador es O(1) en promedio (O(n) en el peor caso por colisiones),
 *    en vez de O(n) recorriendo el historial.
 *
 * Para ordenar por otros criterios (tiempo, movimientos, nombre...) se copia
 * el historial a un arreglo y se aplica MergeSort: O(n log n).
 */
public class GestorPuntajes {

    private final ListaDoble<Puntaje> historial;
    private final ArbolBST<Puntaje> arbolRanking;
    private final HashMap<String, Jugador> jugadores;
    private final ArchivoPuntajes archivo;     // null = solo en memoria (pruebas)

    public GestorPuntajes(ArchivoPuntajes archivo) {
        this.historial = new ListaDoble<>();
        this.arbolRanking = new ArbolBST<>();
        this.jugadores = new HashMap<>();
        this.archivo = archivo;
    }

    /** Carga los puntajes del archivo. Devuelve cuántas líneas dañadas se saltaron. */
    public int cargar() throws IOException {
        if (archivo == null) {
            return 0;
        }
        ListaDoble<Puntaje> leidos = archivo.leer();
        NodoDoble<Puntaje> aux = leidos.getInicio();
        while (aux != null) {
            agregarEnMemoria(aux.getDato());
            aux = aux.getSiguiente();
        }
        return archivo.getLineasInvalidas();
    }

    /**
     * Registra una partida ganada. Siempre queda en memoria; si el archivo
     * falla se lanza IOException para avisar al usuario.
     */
    public void registrar(Puntaje puntaje) throws IOException {
        if (puntaje == null) {
            throw new IllegalArgumentException("No se puede registrar un puntaje nulo");
        }
        agregarEnMemoria(puntaje);
        if (archivo != null) {
            archivo.agregar(puntaje);
        }
    }

    private void agregarEnMemoria(Puntaje puntaje) {
        historial.agregarFinal(puntaje);                 // O(1)
        arbolRanking.insertar(puntaje);                  // O(log n) promedio

        String clave = Jugador.clave(puntaje.getJugador());
        if (!jugadores.containsKey(clave)) {             // O(1) promedio
            jugadores.put(clave, new Jugador(puntaje.getJugador()));
        }
        jugadores.get(clave).registrar(puntaje);
    }

    /**
     * Ranking ordenado con MergeSort. Si dificultad es null incluye todas.
     * Tiempo O(n log n), espacio O(n).
     */
    public Puntaje[] obtenerRanking(CriterioOrden criterio, Dificultad dificultad) {
        // 1) Contar cuántos cumplen el filtro para crear el arreglo exacto
        int cantidad = 0;
        NodoDoble<Puntaje> aux = historial.getInicio();
        while (aux != null) {
            if (dificultad == null || aux.getDato().getDificultad() == dificultad) {
                cantidad++;
            }
            aux = aux.getSiguiente();
        }
        // 2) Copiar de la lista al arreglo
        Puntaje[] arreglo = new Puntaje[cantidad];
        int i = 0;
        aux = historial.getInicio();
        while (aux != null) {
            if (dificultad == null || aux.getDato().getDificultad() == dificultad) {
                arreglo[i++] = aux.getDato();
            }
            aux = aux.getSiguiente();
        }
        // 3) Ordenar
        Ordenamiento.mergeSort(arreglo, criterio);
        return arreglo;
    }

    /** Los n mejores puntajes de mayor a menor, directamente del BST. O(h + n). */
    public ListaDoble<Puntaje> obtenerMejores(int n) {
        return arbolRanking.obtenerMayores(n);
    }

    /** Posición que ocupa un puntaje en el ranking general (1 = primero). */
    public int posicionEnRanking(Puntaje puntaje) {
        return arbolRanking.contarMayores(puntaje) + 1;
    }

    /** Perfil del jugador o null si no existe. O(1) promedio. */
    public Jugador buscarJugador(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        return jugadores.get(Jugador.clave(nombre));
    }

    public int getCantidadPartidas() {
        return historial.tamano();
    }

    public int getCantidadJugadores() {
        return jugadores.size();
    }

    public int getAlturaArbol() {
        return arbolRanking.altura();
    }

    public int getNodosArbol() {
        return arbolRanking.tamano();
    }

    public String getRutaArchivo() {
        return archivo == null ? "(solo memoria)" : archivo.getRuta();
    }
}
