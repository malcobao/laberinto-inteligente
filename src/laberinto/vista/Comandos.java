package laberinto.vista;

/**
 * Nombres de las acciones que los botones envían al controlador
 * (ActionEvent.getActionCommand()). Tenerlos como constantes evita errores
 * de escritura entre la vista y el controlador.
 */
public final class Comandos {

    private Comandos() {
    }

    public static final String NUEVO = "NUEVO";
    public static final String DESHACER = "DESHACER";
    public static final String BIFURCACION = "BIFURCACION";
    public static final String PISTA = "PISTA";
    public static final String RESOLVER_DFS = "RESOLVER_DFS";
    public static final String RESOLVER_DFS_RECURSIVO = "RESOLVER_DFS_RECURSIVO";
    public static final String RESOLVER_BFS = "RESOLVER_BFS";
    public static final String COMPARAR = "COMPARAR";
    public static final String LIMPIAR = "LIMPIAR";
    public static final String REPETIR = "REPETIR";
    public static final String PASO_ANTERIOR = "PASO_ANTERIOR";
    public static final String PASO_SIGUIENTE = "PASO_SIGUIENTE";
    public static final String RANKING = "RANKING";
    public static final String AYUDA = "AYUDA";
}
