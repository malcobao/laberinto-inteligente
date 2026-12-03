package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import laberinto.modelo.CriterioOrden;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Jugador;
import laberinto.modelo.Puntaje;
import laberinto.servicio.GestorPuntajes;

/**
 * Ventana del ranking completo.
 *  - Cambiar "Ordenar por" vuelve a ordenar con MergeSort y muestra cuánto tardó.
 *  - "Buscar jugador" consulta el HashMap: O(1) en promedio.
 */
public class DialogoRanking extends JDialog implements ActionListener {

    private static final long serialVersionUID = 1L;
    private static final String TODAS = "Todas";

    private final GestorPuntajes gestor;
    private final JComboBox<CriterioOrden> comboCriterio;
    private final JComboBox<Object> comboDificultad;
    private final ModeloTablaRanking modelo;
    private final JLabel etiquetaInfo;
    private final JTextField campoBuscar;
    private final BotonPlano botonBuscar;
    private final JLabel etiquetaJugador;

    public DialogoRanking(JFrame padre, GestorPuntajes gestor) {
        super(padre, "Ranking de jugadores", true);
        this.gestor = gestor;

        // --- Barra superior: criterio y filtro ---
        comboCriterio = new JComboBox<>(CriterioOrden.values());
        comboCriterio.setFont(Tema.NORMAL);
        comboDificultad = new JComboBox<>();
        comboDificultad.addItem(TODAS);
        for (Dificultad d : Dificultad.values()) {
            comboDificultad.addItem(d);
        }
        comboDificultad.setFont(Tema.NORMAL);
        comboCriterio.addActionListener(this);
        comboDificultad.addActionListener(this);

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        superior.setOpaque(false);
        superior.add(Tema.etiqueta("Ordenar por (MergeSort):", Tema.NEGRITA, Tema.TEXTO));
        superior.add(comboCriterio);
        superior.add(Tema.etiqueta("   Dificultad:", Tema.NEGRITA, Tema.TEXTO));
        superior.add(comboDificultad);

        // --- Tabla ---
        modelo = new ModeloTablaRanking();
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(Tema.NORMAL);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(Tema.BORDE);
        tabla.setSelectionBackground(new Color(0xDBEAFE));
        tabla.setSelectionForeground(Tema.TEXTO);
        tabla.getTableHeader().setFont(Tema.NEGRITA);
        tabla.getTableHeader().setBackground(Tema.SECUNDARIO);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.setDefaultRenderer(Object.class, new RenderizadorRanking());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(9).setPreferredWidth(140);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.getViewport().setBackground(Color.WHITE);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Tema.BORDE));

        // --- Parte inferior: búsqueda en el HashMap e información ---
        campoBuscar = new JTextField(14);
        campoBuscar.setFont(Tema.NORMAL);
        campoBuscar.addActionListener(this);
        botonBuscar = BotonPlano.primario("Buscar jugador (HashMap)", "BUSCAR");
        botonBuscar.addActionListener(this);
        etiquetaJugador = Tema.etiqueta(" ", Tema.NORMAL, Tema.TEXTO);

        JPanel filaBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaBusqueda.setOpaque(false);
        filaBusqueda.add(Tema.etiqueta("Jugador:", Tema.NEGRITA, Tema.TEXTO));
        filaBusqueda.add(campoBuscar);
        filaBusqueda.add(botonBuscar);
        filaBusqueda.add(etiquetaJugador);

        etiquetaInfo = Tema.etiqueta(" ", Tema.PEQUENA, Tema.TEXTO_SECUNDARIO);
        JPanel inferior = new JPanel(new BorderLayout(0, 8));
        inferior.setOpaque(false);
        inferior.add(filaBusqueda, BorderLayout.NORTH);
        inferior.add(etiquetaInfo, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        raiz.add(superior, BorderLayout.NORTH);
        raiz.add(desplazamiento, BorderLayout.CENTER);
        raiz.add(inferior, BorderLayout.SOUTH);
        setContentPane(raiz);

        setSize(980, 580);
        setLocationRelativeTo(padre);
        actualizarTabla();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == botonBuscar || e.getSource() == campoBuscar) {
            buscarJugador();
        } else {
            actualizarTabla();
        }
    }

    /** Vuelve a pedir el ranking ordenado y mide el tiempo del MergeSort. */
    private void actualizarTabla() {
        CriterioOrden criterio = (CriterioOrden) comboCriterio.getSelectedItem();
        Object seleccion = comboDificultad.getSelectedItem();
        Dificultad filtro = (seleccion instanceof Dificultad) ? (Dificultad) seleccion : null;

        long inicio = System.nanoTime();
        Puntaje[] ranking = gestor.obtenerRanking(criterio, filtro);
        long duracion = System.nanoTime() - inicio;

        modelo.setDatos(ranking);
        etiquetaInfo.setText(String.format(
                "<html>MergeSort (recursivo y estable) ordenó <b>%d</b> registros en <b>%.3f ms</b>"
                        + " &nbsp;|&nbsp; Árbol BST: %d nodos, altura %d &nbsp;|&nbsp; HashMap: %d jugadores"
                        + "<br>Archivo de puntajes: %s</html>",
                ranking.length, duracion / 1_000_000.0, gestor.getNodosArbol(), gestor.getAlturaArbol(),
                gestor.getCantidadJugadores(), gestor.getRutaArchivo()));
    }

    private void buscarJugador() {
        String nombre = campoBuscar.getText();
        if (nombre.trim().isEmpty()) {
            etiquetaJugador.setForeground(Tema.PELIGRO);
            etiquetaJugador.setText("Escribe un nombre para buscar.");
            return;
        }
        Jugador jugador = gestor.buscarJugador(nombre);
        if (jugador == null) {
            etiquetaJugador.setForeground(Tema.PELIGRO);
            etiquetaJugador.setText("\"" + nombre.trim() + "\" todavía no tiene partidas ganadas.");
        } else {
            etiquetaJugador.setForeground(Tema.TEXTO);
            etiquetaJugador.setText(jugador.getNombre() + ": " + jugador.getPartidas() + " partidas · récord "
                    + jugador.getMejorPuntaje() + " pts · mejor tiempo " + Puntaje.formatearTiempo(jugador.getMejorTiempo())
                    + " · promedio " + jugador.getPromedio() + " pts");
        }
    }

    /** Filas alternadas, números centrados y medallas para los 3 primeros. */
    private static class RenderizadorRanking extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private static final Color ORO = new Color(0xCA8A04);
        private static final Color PLATA = new Color(0x64748B);
        private static final Color BRONCE = new Color(0xB45309);

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                       boolean conFoco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setHorizontalAlignment(columna == 1 || columna == 9 ? SwingConstants.LEFT : SwingConstants.CENTER);
            setFont(columna == 3 || columna == 0 ? Tema.NEGRITA : Tema.NORMAL);
            if (!seleccionada) {
                setBackground(fila % 2 == 0 ? Color.WHITE : new Color(0xF8FAFC));
                Color color = Tema.TEXTO;
                if (columna == 0 && fila == 0) {
                    color = ORO;
                } else if (columna == 0 && fila == 1) {
                    color = PLATA;
                } else if (columna == 0 && fila == 2) {
                    color = BRONCE;
                } else if (columna == 3) {
                    color = Tema.PRIMARIO;
                }
                setForeground(color);
            }
            if (columna == 0 && fila < 3) {
                setFont(getFont().deriveFont(Font.BOLD, 15f));
            }
            return this;
        }
    }
}
