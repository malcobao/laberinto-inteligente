package laberinto.persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

import laberinto.estructuras.ListaDoble;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Puntaje;

/**
 * Guarda y lee los puntajes en un archivo de texto CSV (separado por ';').
 *
 *   jugador;dificultad;puntos;segundos;movimientos;caminoOptimo;pistas;fecha
 *
 * Manejo de errores:
 *  - Si el archivo no existe, se empieza con el ranking vacío.
 *  - Las líneas dañadas se saltan y se cuentan (no detienen el juego).
 *  - Los errores de disco se informan con IOException.
 */
public class ArchivoPuntajes {

    public static final String SEPARADOR = ";";
    public static final String ENCABEZADO = "jugador;dificultad;puntos;segundos;movimientos;caminoOptimo;pistas;fecha";

    private final File archivo;
    private int lineasInvalidas;

    public ArchivoPuntajes(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta del archivo de puntajes está vacía");
        }
        this.archivo = new File(ruta);
    }

    /** Lee todos los puntajes válidos en el orden del archivo. O(n). */
    public ListaDoble<Puntaje> leer() throws IOException {
        ListaDoble<Puntaje> puntajes = new ListaDoble<>();
        lineasInvalidas = 0;
        if (!archivo.exists()) {
            return puntajes;
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                linea = linea.trim();
                if (linea.isEmpty() || linea.equals(ENCABEZADO)) {
                    continue;
                }
                try {
                    puntajes.agregarFinal(convertir(linea));
                } catch (IllegalArgumentException e) {
                    lineasInvalidas++;      // línea dañada: se ignora y se sigue
                }
            }
        }
        return puntajes;
    }

    /** Agrega un puntaje al final del archivo (lo crea si no existe). */
    public void agregar(Puntaje puntaje) throws IOException {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta.getPath());
        }
        boolean esNuevo = !archivo.exists() || archivo.length() == 0;
        try (BufferedWriter escritor = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(archivo, true), StandardCharsets.UTF_8))) {
            if (esNuevo) {
                escritor.write(ENCABEZADO);
                escritor.newLine();
            }
            escritor.write(formatear(puntaje));
            escritor.newLine();
        }
    }

    /** Convierte una línea del archivo en Puntaje. Lanza IllegalArgumentException si está mal. */
    public static Puntaje convertir(String linea) {
        String[] partes = linea.split(SEPARADOR, -1);
        if (partes.length != 8) {
            throw new IllegalArgumentException("Se esperaban 8 campos y hay " + partes.length);
        }
        try {
            return new Puntaje(
                    partes[0],
                    Dificultad.valueOf(partes[1]),
                    Integer.parseInt(partes[2]),
                    Integer.parseInt(partes[3]),
                    Integer.parseInt(partes[4]),
                    Integer.parseInt(partes[5]),
                    Integer.parseInt(partes[6]),
                    partes[7]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Número no válido en la línea: " + linea);
        }
    }

    /** Convierte un Puntaje en una línea del archivo. */
    public static String formatear(Puntaje p) {
        return p.getJugador() + SEPARADOR + p.getDificultad().name() + SEPARADOR + p.getPuntos() + SEPARADOR
                + p.getSegundos() + SEPARADOR + p.getMovimientos() + SEPARADOR + p.getCaminoOptimo() + SEPARADOR
                + p.getPistas() + SEPARADOR + p.getFecha();
    }

    public int getLineasInvalidas() {
        return lineasInvalidas;
    }

    public String getRuta() {
        return archivo.getPath();
    }
}
