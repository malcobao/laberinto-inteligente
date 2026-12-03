package laberinto.modelo;

import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.Pila;

/**
 * Estado de una partida: dónde está el jugador, qué movimientos hizo,
 * cuánto tiempo lleva y cuántas pistas usó.
 *
 * Estructuras que usa:
 *  - Pila<Posicion> pilaDeshacer: cada vez que el jugador se mueve se apila la
 *    posición anterior. Deshacer = desapilar (LIFO: se deshace lo último). O(1).
 *  - ListaDoble<Posicion> recorrido: todos los pasos en orden, para la
 *    repetición (se puede avanzar y retroceder paso a paso). O(1) por paso.
 *  - int[][] pisadas: matriz con cuántas veces se pisó cada casilla (rastro).
 */
public class Partida {

    public static final int MAXIMO_PISTAS = 3;
    public static final int PENALIZACION_POR_SEGUNDO = 2;
    public static final int PENALIZACION_POR_PISTA = 100;

    private final Laberinto laberinto;
    private final Dificultad dificultad;
    private final String jugador;

    private Posicion posicionJugador;
    private final Pila<Posicion> pilaDeshacer;
    private final ListaDoble<Posicion> recorrido;
    private final int[][] pisadas;

    private int movimientos;
    private int pistasUsadas;
    private int segundos;
    private boolean iniciada;    // el reloj corre desde el primer movimiento
    private boolean terminada;   // llegó a la salida
    private boolean asistida;    // usó un algoritmo automático: no entra al ranking

    public Partida(Laberinto laberinto, Dificultad dificultad, String jugador) {
        if (laberinto == null || dificultad == null) {
            throw new IllegalArgumentException("La partida necesita un laberinto y una dificultad");
        }
        this.laberinto = laberinto;
        this.dificultad = dificultad;
        this.jugador = Jugador.validarNombre(jugador);
        this.pilaDeshacer = new Pila<>();
        this.recorrido = new ListaDoble<>();
        this.pisadas = new int[laberinto.getFilas()][laberinto.getColumnas()];

        posicionJugador = laberinto.getInicio();
        recorrido.agregarFinal(posicionJugador);
        pisadas[posicionJugador.getFila()][posicionJugador.getColumna()]++;
    }

    /**
     * Intenta mover al jugador. Devuelve false si hay una pared o la partida terminó.
     * O(1): consulta la matriz, apila y agrega a la lista.
     */
    public boolean mover(Direccion direccion) {
        if (terminada) {
            return false;
        }
        Posicion destino = posicionJugador.mover(direccion);
        if (!laberinto.esCamino(destino)) {
            return false;                       // choca con una pared o sale del mapa
        }
        pilaDeshacer.apilar(posicionJugador);   // se guarda de dónde venía
        irA(destino);
        if (destino.equals(laberinto.getSalida())) {
            terminada = true;
        }
        return true;
    }

    /** Vuelve a la posición anterior (desapila). Cuenta como movimiento. O(1). */
    public boolean deshacer() {
        if (terminada || pilaDeshacer.estaVacia()) {
            return false;
        }
        irA(pilaDeshacer.desapilar());
        return true;
    }

    /**
     * Retrocede por donde vino hasta la última bifurcación (casilla con 3 o más
     * salidas). Es el "backtracking" que hace DFS, pero hecho por el jugador.
     * Devuelve cuántos pasos retrocedió.
     */
    public int deshacerHastaBifurcacion() {
        int pasos = 0;
        while (!terminada && !pilaDeshacer.estaVacia()) {
            deshacer();
            pasos++;
            if (laberinto.contarVecinosLibres(posicionJugador) >= 3) {
                break;
            }
        }
        return pasos;
    }

    private void irA(Posicion destino) {
        posicionJugador = destino;
        recorrido.agregarFinal(destino);
        pisadas[destino.getFila()][destino.getColumna()]++;
        movimientos++;
        iniciada = true;
    }

    /** Gasta una pista si quedan. */
    public boolean usarPista() {
        if (terminada || pistasUsadas >= MAXIMO_PISTAS) {
            return false;
        }
        pistasUsadas++;
        return true;
    }

    /** La llama el reloj una vez por segundo. */
    public void sumarSegundo() {
        if (iniciada && !terminada) {
            segundos++;
        }
    }

    public void marcarAsistida() {
        if (!terminada) {
            asistida = true;
        }
    }

    /**
     * Puntos = base * eficiencia - 2 por segundo - 100 por pista (mínimo 10).
     * eficiencia = caminoÓptimo / movimientos (1.0 si jugó perfecto).
     */
    public int calcularPuntos(int caminoOptimo) {
        double eficiencia = movimientos == 0 ? 0 : Math.min(1.0, (double) caminoOptimo / movimientos);
        int puntos = (int) Math.round(dificultad.getPuntajeBase() * eficiencia)
                - segundos * PENALIZACION_POR_SEGUNDO
                - pistasUsadas * PENALIZACION_POR_PISTA;
        return Math.max(10, puntos);
    }

    public Puntaje crearPuntaje(int caminoOptimo, String fecha) {
        return new Puntaje(jugador, dificultad, calcularPuntos(caminoOptimo), segundos,
                movimientos, caminoOptimo, pistasUsadas, fecha);
    }

    public Laberinto getLaberinto() {
        return laberinto;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public String getJugador() {
        return jugador;
    }

    public Posicion getPosicionJugador() {
        return posicionJugador;
    }

    /** Lista de pasos para la repetición (solo lectura desde fuera). */
    public ListaDoble<Posicion> getRecorrido() {
        return recorrido;
    }

    /** Matriz de pisadas para dibujar el rastro (solo lectura desde fuera). */
    public int[][] getPisadas() {
        return pisadas;
    }

    public int getTamanoPilaDeshacer() {
        return pilaDeshacer.tamano();
    }

    /** Posición que se recuperaría al deshacer, o null si la pila está vacía. */
    public Posicion getCimaPilaDeshacer() {
        return pilaDeshacer.estaVacia() ? null : pilaDeshacer.verCima();
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getPistasUsadas() {
        return pistasUsadas;
    }

    public int getPistasRestantes() {
        return MAXIMO_PISTAS - pistasUsadas;
    }

    public int getSegundos() {
        return segundos;
    }

    public boolean estaIniciada() {
        return iniciada;
    }

    public boolean estaTerminada() {
        return terminada;
    }

    public boolean esAsistida() {
        return asistida;
    }
}
