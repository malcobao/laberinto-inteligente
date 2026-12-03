package laberinto.modelo;

/**
 * Criterios para ordenar el ranking con MergeSort.
 *
 * comparar(a, b) devuelve:
 *   negativo si "a" debe ir ANTES que "b",
 *   positivo si "a" debe ir DESPUÉS que "b",
 *   0 si empatan (MergeSort es estable: los empatados conservan su orden).
 */
public enum CriterioOrden {

    PUNTOS("Mayor puntaje"),
    TIEMPO("Menor tiempo"),
    MOVIMIENTOS("Menos movimientos"),
    EFICIENCIA("Mayor eficiencia"),
    NOMBRE("Nombre (A-Z)"),
    FECHA("Más recientes");

    private final String descripcion;

    CriterioOrden(String descripcion) {
        this.descripcion = descripcion;
    }

    public int comparar(Puntaje a, Puntaje b) {
        switch (this) {
            case PUNTOS:
                return Integer.compare(b.getPuntos(), a.getPuntos());          // de mayor a menor
            case TIEMPO:
                return Integer.compare(a.getSegundos(), b.getSegundos());      // de menor a mayor
            case MOVIMIENTOS:
                return Integer.compare(a.getMovimientos(), b.getMovimientos());
            case EFICIENCIA:
                return Integer.compare(b.getEficiencia(), a.getEficiencia());
            case NOMBRE:
                return a.getJugador().compareToIgnoreCase(b.getJugador());
            case FECHA:
                return b.getFecha().compareTo(a.getFecha());                   // la fecha más nueva primero
            default:
                return 0;
        }
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
