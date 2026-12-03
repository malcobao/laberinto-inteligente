package laberinto.vista;

import javax.swing.table.AbstractTableModel;

import laberinto.modelo.Puntaje;

/**
 * Adapta el arreglo de puntajes (ya ordenado con MergeSort) a la JTable.
 * La tabla le pregunta: cuántas filas hay y qué valor va en cada celda.
 */
public class ModeloTablaRanking extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNAS = {
        "#", "Jugador", "Dificultad", "Puntos", "Tiempo", "Movs.", "Óptimo", "Eficiencia", "Pistas", "Fecha"
    };

    private Puntaje[] datos = new Puntaje[0];

    public void setDatos(Puntaje[] datos) {
        this.datos = datos;
        fireTableDataChanged();   // avisa a la tabla que se vuelva a dibujar
    }

    @Override
    public int getRowCount() {
        return datos.length;
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Puntaje p = datos[fila];
        switch (columna) {
            case 0:
                return fila + 1;
            case 1:
                return p.getJugador();
            case 2:
                return p.getDificultad().toString();
            case 3:
                return p.getPuntos();
            case 4:
                return p.getTiempoFormateado();
            case 5:
                return p.getMovimientos();
            case 6:
                return p.getCaminoOptimo();
            case 7:
                return p.getEficiencia() + " %";
            case 8:
                return p.getPistas();
            case 9:
                return p.getFecha();
            default:
                return "";
        }
    }
}
