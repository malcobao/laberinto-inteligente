package laberinto.modelo;

/**
 * Resultado de una partida ganada: lo que se guarda en el ranking.
 *
 * Implementa Comparable para que el Árbol BST sepa ordenarlo:
 * un puntaje es "mayor" si tiene más puntos.
 */
public class Puntaje implements Comparable<Puntaje> {

    private final String jugador;
    private final Dificultad dificultad;
    private final int puntos;
    private final int segundos;
    private final int movimientos;
    private final int caminoOptimo;   // pasos del camino más corto (calculado con BFS)
    private final int pistas;
    private final String fecha;       // formato yyyy-MM-dd HH:mm

    public Puntaje(String jugador, Dificultad dificultad, int puntos, int segundos,
                   int movimientos, int caminoOptimo, int pistas, String fecha) {
        if (jugador == null || jugador.trim().isEmpty()) {
            throw new IllegalArgumentException("El puntaje necesita el nombre del jugador");
        }
        if (dificultad == null) {
            throw new IllegalArgumentException("El puntaje necesita la dificultad");
        }
        if (puntos < 0 || segundos < 0 || movimientos < 0 || caminoOptimo < 0 || pistas < 0) {
            throw new IllegalArgumentException("Los valores numéricos del puntaje no pueden ser negativos");
        }
        this.jugador = jugador.trim();
        this.dificultad = dificultad;
        this.puntos = puntos;
        this.segundos = segundos;
        this.movimientos = movimientos;
        this.caminoOptimo = caminoOptimo;
        this.pistas = pistas;
        this.fecha = fecha == null ? "" : fecha;
    }

    public String getJugador() {
        return jugador;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getCaminoOptimo() {
        return caminoOptimo;
    }

    public int getPistas() {
        return pistas;
    }

    public String getFecha() {
        return fecha;
    }

    /** Porcentaje: camino óptimo / movimientos hechos (100 % = jugó perfecto). */
    public int getEficiencia() {
        if (movimientos == 0) {
            return 0;
        }
        return Math.min(100, caminoOptimo * 100 / movimientos);
    }

    public String getTiempoFormateado() {
        return formatearTiempo(segundos);
    }

    /** 75 segundos -> "01:15". */
    public static String formatearTiempo(int segundos) {
        int minutos = segundos / 60;
        int resto = segundos % 60;
        return (minutos < 10 ? "0" : "") + minutos + ":" + (resto < 10 ? "0" : "") + resto;
    }

    /** Orden natural para el BST: por puntos (menor a mayor). */
    @Override
    public int compareTo(Puntaje otro) {
        return Integer.compare(this.puntos, otro.puntos);
    }

    @Override
    public String toString() {
        return jugador + " - " + puntos + " pts (" + dificultad + ", " + getTiempoFormateado() + ")";
    }
}
