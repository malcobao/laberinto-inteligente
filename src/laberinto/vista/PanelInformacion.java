package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionListener;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.modelo.Puntaje;

/**
 * Columna izquierda: el TOP 5 (sacado del árbol BST), un monitor que muestra
 * cómo cambian las estructuras de datos mientras se juega, y los controles
 * de la repetición (lista doblemente enlazada).
 */
public class PanelInformacion extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final int ANCHO = 262;

    // Filas del monitor de estructuras
    public static final int MATRIZ = 0;
    public static final int PILA = 1;
    public static final int LISTA = 2;
    public static final int ALGORITMO = 3;
    public static final int PICO = 4;
    public static final int VISITADAS = 5;
    public static final int ARBOL = 6;
    public static final int HASH = 7;
    public static final int HISTORIAL = 8;

    private static final String[] NOMBRES = {
        "Matriz", "Pila deshacer", "Lista doble pasos", "Último algoritmo", "Pico pila / cola",
        "Casillas visitadas", "Árbol BST ranking", "HashMap jugadores", "Historial partidas"
    };

    private final JLabel[] valores = new JLabel[NOMBRES.length];
    private final JLabel[] nombresTop = new JLabel[5];
    private final JLabel[] puntosTop = new JLabel[5];
    private final JLabel etiquetaRepeticion;
    private final BotonPlano[] botones;

    public PanelInformacion() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);

        // --- Top 5 desde el árbol ---
        Tarjeta ranking = new Tarjeta("Top 5", "Árbol BST · recorrido inorden inverso");
        for (int i = 0; i < 5; i++) {
            nombresTop[i] = Tema.etiqueta((i + 1) + ".  —", Tema.NORMAL, Tema.TEXTO);
            puntosTop[i] = Tema.etiqueta("", Tema.NEGRITA, Tema.PRIMARIO);
            JPanel fila = new JPanel(new BorderLayout());
            fila.setOpaque(false);
            fila.add(nombresTop[i], BorderLayout.CENTER);
            fila.add(puntosTop[i], BorderLayout.EAST);
            ranking.agregar(fila, i == 0 ? 0 : 3);
        }
        BotonPlano botonRanking = BotonPlano.primario("Ver ranking completo", Comandos.RANKING);
        ranking.agregar(botonRanking, 8);

        // --- Monitor de estructuras ---
        Tarjeta estructuras = new Tarjeta("Estructuras en vivo", "Cambian mientras juegas");
        for (int i = 0; i < NOMBRES.length; i++) {
            valores[i] = Tema.etiqueta("—", Tema.NEGRITA, Tema.TEXTO);
            JPanel fila = new JPanel(new BorderLayout(6, 0));
            fila.setOpaque(false);
            fila.add(Tema.etiqueta(NOMBRES[i], Tema.PEQUENA, Tema.TEXTO_SECUNDARIO), BorderLayout.WEST);
            fila.add(valores[i], BorderLayout.EAST);
            estructuras.agregar(fila, i == 0 ? 0 : 4);
        }

        // --- Repetición (lista doblemente enlazada) ---
        BotonPlano anterior = BotonPlano.secundario("«", Comandos.PASO_ANTERIOR);
        BotonPlano reproducir = new BotonPlano("Reproducir", Comandos.REPETIR, Tema.FANTASMA, Color.WHITE);
        BotonPlano siguiente = BotonPlano.secundario("»", Comandos.PASO_SIGUIENTE);
        anterior.setPreferredSize(new Dimension(46, 30));
        siguiente.setPreferredSize(new Dimension(46, 30));
        JPanel controles = new JPanel(new BorderLayout(6, 0));
        controles.setOpaque(false);
        controles.add(anterior, BorderLayout.WEST);
        controles.add(reproducir, BorderLayout.CENTER);
        controles.add(siguiente, BorderLayout.EAST);
        etiquetaRepeticion = Tema.etiqueta("Paso 0 de 0", Tema.PEQUENA, Tema.TEXTO_SECUNDARIO);

        Tarjeta repeticion = new Tarjeta("Repetición", "Lista doble: avanza y retrocede en O(1)");
        repeticion.agregar(controles);
        repeticion.agregar(etiquetaRepeticion, 4);

        add(ranking);
        add(Box.createVerticalStrut(10));
        add(estructuras);
        add(Box.createVerticalStrut(10));
        add(repeticion);
        add(Box.createVerticalGlue());

        botones = new BotonPlano[] {botonRanking, anterior, reproducir, siguiente};
    }

    public void conectar(ActionListener oyente) {
        for (BotonPlano boton : botones) {
            boton.addActionListener(oyente);
        }
    }

    /** Muestra los mejores puntajes (ya vienen ordenados del BST). */
    public void actualizarTop(ListaDoble<Puntaje> mejores) {
        NodoDoble<Puntaje> aux = mejores.getInicio();
        for (int i = 0; i < 5; i++) {
            if (aux != null) {
                nombresTop[i].setText((i + 1) + ".  " + aux.getDato().getJugador()
                        + "  ·  " + aux.getDato().getDificultad());
                puntosTop[i].setText(String.valueOf(aux.getDato().getPuntos()));
                aux = aux.getSiguiente();
            } else {
                nombresTop[i].setText((i + 1) + ".  —");
                puntosTop[i].setText("");
            }
        }
    }

    public void setDato(int fila, String valor) {
        valores[fila].setText(valor);
    }

    public void setPasoRepeticion(int paso, int total) {
        etiquetaRepeticion.setText("Paso " + paso + " de " + total);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(ANCHO, super.getPreferredSize().height);
    }
}
