package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;

import laberinto.modelo.Dificultad;

/**
 * Columna derecha: datos de la partida, ayudas del jugador y algoritmos
 * automáticos con su velocidad de animación.
 */
public class PanelControl extends JPanel {

    private static final long serialVersionUID = 1L;
    public static final int ANCHO = 282;

    private final JTextField campoNombre;
    private final JComboBox<Dificultad> comboDificultad;
    private final JSlider sliderVelocidad;
    private final BotonPlano[] botones;

    public PanelControl() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Tema.FONDO);

        // --- Nueva partida ---
        campoNombre = new JTextField("Invitado");
        campoNombre.setFont(Tema.NORMAL);
        campoNombre.setActionCommand(Comandos.NUEVO);
        campoNombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE), BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        comboDificultad = new JComboBox<>(Dificultad.values());
        comboDificultad.setFont(Tema.NORMAL);
        comboDificultad.setSelectedItem(Dificultad.MEDIO);
        comboDificultad.setBackground(Color.WHITE);
        BotonPlano nuevo = BotonPlano.primario("Nuevo laberinto  (N)", Comandos.NUEVO);

        Tarjeta partida = new Tarjeta("Nueva partida", null);
        partida.agregar(filaConEtiqueta("Jugador", campoNombre));
        partida.agregar(filaConEtiqueta("Dificultad", comboDificultad));
        partida.agregar(nuevo, 10);

        // --- Ayudas del jugador (usan la pila y BFS) ---
        BotonPlano deshacer = BotonPlano.secundario("Deshacer  (Z)", Comandos.DESHACER);
        BotonPlano bifurcacion = BotonPlano.secundario("Retroceder  (B)", Comandos.BIFURCACION);
        BotonPlano pista = new BotonPlano("Pista con BFS  (H)", Comandos.PISTA, Tema.PISTA, Color.WHITE);
        Tarjeta ayudas = new Tarjeta("Ayudas", "Deshacer y retroceder usan la Pila (LIFO)");
        ayudas.agregar(fila(deshacer, bifurcacion));
        ayudas.agregar(pista);

        // --- Algoritmos automáticos ---
        BotonPlano dfs = new BotonPlano("DFS  ·  Pila", Comandos.RESOLVER_DFS, Tema.DFS, Color.WHITE);
        BotonPlano dfsRecursivo = new BotonPlano("DFS  ·  Recursivo", Comandos.RESOLVER_DFS_RECURSIVO, Tema.DFS_RECURSIVO, Color.WHITE);
        BotonPlano bfs = new BotonPlano("BFS  ·  Cola", Comandos.RESOLVER_BFS, Tema.BFS, Color.WHITE);
        BotonPlano comparar = BotonPlano.secundario("Comparar", Comandos.COMPARAR);
        BotonPlano limpiar = BotonPlano.secundario("Limpiar", Comandos.LIMPIAR);

        sliderVelocidad = new JSlider(1, 10, 6);
        sliderVelocidad.setOpaque(false);
        sliderVelocidad.setFocusable(false);

        Tarjeta algoritmos = new Tarjeta("Resolver con algoritmos", "Mira cómo explora cada uno");
        algoritmos.agregar(dfs);
        algoritmos.agregar(dfsRecursivo);
        algoritmos.agregar(bfs);
        algoritmos.agregar(filaConEtiqueta("Velocidad", sliderVelocidad), 8);
        algoritmos.agregar(fila(comparar, limpiar), 4);

        add(partida);
        add(Box.createVerticalStrut(10));
        add(ayudas);
        add(Box.createVerticalStrut(10));
        add(algoritmos);
        add(Box.createVerticalGlue());

        botones = new BotonPlano[] {nuevo, deshacer, bifurcacion, pista, dfs, dfsRecursivo, bfs, comparar, limpiar};
    }

    /** Dos componentes del mismo ancho en una fila. */
    static JPanel fila(Component izquierda, Component derecha) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 6, 0));
        panel.setOpaque(false);
        panel.add(izquierda);
        panel.add(derecha);
        return panel;
    }

    /** Etiqueta a la izquierda y el componente ocupando el resto de la fila. */
    private static JPanel filaConEtiqueta(String texto, Component componente) {
        JLabel etiqueta = Tema.etiqueta(texto, Tema.PEQUENA, Tema.TEXTO_SECUNDARIO);
        etiqueta.setPreferredSize(new Dimension(66, 28));
        JPanel panel = new JPanel(new BorderLayout(6, 0));
        panel.setOpaque(false);
        panel.add(etiqueta, BorderLayout.WEST);
        panel.add(componente, BorderLayout.CENTER);
        return panel;
    }

    /** Todos los botones (y Enter en el nombre) avisan al mismo controlador. */
    public void conectar(ActionListener oyente) {
        for (BotonPlano boton : botones) {
            boton.addActionListener(oyente);
        }
        campoNombre.addActionListener(oyente);
    }

    public String getNombreJugador() {
        return campoNombre.getText();
    }

    public Dificultad getDificultad() {
        return (Dificultad) comboDificultad.getSelectedItem();
    }

    /** Velocidad 1 (lenta) a 10 (rápida) convertida a milisegundos entre pasos. */
    public int getRetardoAnimacion() {
        return Math.max(4, 130 - sliderVelocidad.getValue() * 13);
    }

    /** A máxima velocidad se animan varias casillas por paso del temporizador. */
    public int getPasosPorTick() {
        int v = sliderVelocidad.getValue();
        return v >= 10 ? 6 : (v >= 8 ? 2 : 1);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(ANCHO, super.getPreferredSize().height);
    }
}
