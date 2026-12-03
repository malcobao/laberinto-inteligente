package laberinto.modelo;

/**
 * Perfil acumulado de un jugador (lo que se guarda en el HashMap del ranking).
 */
public class Jugador {

    public static final int LONGITUD_MAXIMA = 15;

    private final String nombre;
    private int partidas;
    private int mejorPuntaje;
    private int mejorTiempo;      // -1 mientras no tenga partidas
    private long puntosTotales;

    public Jugador(String nombre) {
        this.nombre = validarNombre(nombre);
        this.partidas = 0;
        this.mejorPuntaje = 0;
        this.mejorTiempo = -1;
        this.puntosTotales = 0;
    }

    /**
     * Revisa el nombre escrito por el usuario y lo devuelve sin espacios
     * sobrantes. Lanza IllegalArgumentException con un mensaje claro si no sirve.
     */
    public static String validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe el nombre del jugador.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LONGITUD_MAXIMA) {
            throw new IllegalArgumentException("El nombre puede tener como máximo " + LONGITUD_MAXIMA + " caracteres.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            boolean permitido = Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-' || c == '.';
            if (!permitido) {
                throw new IllegalArgumentException("El nombre solo puede tener letras, números, espacios, '-', '_' o '.'");
            }
        }
        return limpio;
    }

    /** Clave del HashMap: el mismo jugador sin importar mayúsculas ("Ana" = "ana"). */
    public static String clave(String nombre) {
        return nombre.trim().toLowerCase();
    }

    /** Actualiza las estadísticas con una nueva partida ganada. O(1). */
    public void registrar(Puntaje puntaje) {
        partidas++;
        puntosTotales += puntaje.getPuntos();
        if (puntaje.getPuntos() > mejorPuntaje) {
            mejorPuntaje = puntaje.getPuntos();
        }
        if (mejorTiempo == -1 || puntaje.getSegundos() < mejorTiempo) {
            mejorTiempo = puntaje.getSegundos();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public int getPartidas() {
        return partidas;
    }

    public int getMejorPuntaje() {
        return mejorPuntaje;
    }

    public int getMejorTiempo() {
        return mejorTiempo;
    }

    public long getPuntosTotales() {
        return puntosTotales;
    }

    public int getPromedio() {
        return partidas == 0 ? 0 : (int) (puntosTotales / partidas);
    }

    @Override
    public String toString() {
        return nombre + ": " + partidas + " partidas, récord " + mejorPuntaje + " pts";
    }
}
