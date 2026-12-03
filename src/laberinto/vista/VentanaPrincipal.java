package laberinto.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

import laberinto.algoritmos.ResultadoBusqueda;
import laberinto.estructuras.ListaDoble;
import laberinto.modelo.Dificultad;
import laberinto.modelo.Partida;
import laberinto.modelo.Posicion;
import laberinto.modelo.Puntaje;
import laberinto.servicio.GestorPuntajes;

/**
 * Ventana principal (la VISTA del patrón MVC).
 *
 * Arma la pantalla: encabezado con estadísticas, columna izquierda
 * (ranking y estructuras), laberinto al centro, columna derecha (controles)
 * y barra de estado con la leyenda. El controlador solo usa los métodos
 * públicos de esta clase; no toca los componentes directamente.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final PanelLaberinto panelLaberinto;
    private final PanelControl panelControl;
    private final PanelInformacion panelInformacion;
    private final Chip chipJugador;
    private final Chip chipDificultad;
    private final Chip chipTiempo;
    private final Chip chipMovimientos;
    private final Chip chipPistas;
    private final BotonPlano botonAyuda;
    private final JLabel etiquetaMensaje;

    public VentanaPrincipal() {
        super("Laberinto Inteligente · Estructuras de Datos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1150, 700));
        setIconImage(crearIcono());

        panelLaberinto = new PanelLaberinto();
        panelControl = new PanelControl();
        panelInformacion = new PanelInformacion();
        chipJugador = new Chip("Jugador", "—");
        chipDificultad = new Chip("Dificultad", "—");
        chipTiempo = new Chip("Tiempo", "00:00");
        chipMovimientos = new Chip("Movimientos", "0");
        chipPistas = new Chip("Pistas", "3");
        botonAyuda = new BotonPlano("Ayuda  (F1)", Comandos.AYUDA, Tema.ENCABEZADO_CHIP, Color.WHITE);
        botonAyuda.setPreferredSize(new Dimension(112, 52));
        etiquetaMensaje = Tema.etiqueta(" ", Tema.NORMAL, Tema.TEXTO);

        JPanel centro = new JPanel(new BorderLayout(14, 0));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        centro.add(desplazable(panelInformacion, PanelInformacion.ANCHO), BorderLayout.WEST);
        centro.add(panelLaberinto, BorderLayout.CENTER);
        centro.add(desplazable(panelControl, PanelControl.ANCHO), BorderLayout.EAST);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.FONDO);
        raiz.add(crearEncabezado(), BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(crearBarraEstado(), BorderLayout.SOUTH);
        setContentPane(raiz);

        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // ------------------------------------------------------------------ construcción

    private JPanel crearEncabezado() {
        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.add(Tema.etiqueta("Laberinto Inteligente", Tema.TITULO, Color.WHITE));
        titulos.add(Tema.etiqueta("Matriz · Pila · Cola · Lista doble · Árbol BST · HashMap  —  DFS vs BFS",
                Tema.SUBTITULO, new Color(0x94A3B8)));

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        chips.setOpaque(false);
        chips.add(chipJugador);
        chips.add(chipDificultad);
        chips.add(chipTiempo);
        chips.add(chipMovimientos);
        chips.add(chipPistas);
        chips.add(botonAyuda);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Tema.ENCABEZADO);
        encabezado.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        encabezado.add(titulos, BorderLayout.WEST);
        encabezado.add(chips, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearBarraEstado() {
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        leyenda.setOpaque(false);
        leyenda.add(elementoLeyenda("Jugador", Tema.JUGADOR, true));
        leyenda.add(elementoLeyenda("Rastro", Tema.RASTRO, false));
        leyenda.add(elementoLeyenda("Pista", Tema.PISTA, true));
        leyenda.add(elementoLeyenda("DFS pila", Tema.DFS, false));
        leyenda.add(elementoLeyenda("DFS recursivo", Tema.DFS_RECURSIVO, false));
        leyenda.add(elementoLeyenda("BFS", Tema.BFS, false));
        leyenda.add(elementoLeyenda("Repetición", Tema.FANTASMA, true));

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Color.WHITE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        barra.add(etiquetaMensaje, BorderLayout.CENTER);
        barra.add(leyenda, BorderLayout.EAST);
        return barra;
    }

    private JLabel elementoLeyenda(String texto, Color color, boolean circulo) {
        JLabel etiqueta = Tema.etiqueta(texto, Tema.PEQUENA, Tema.TEXTO_SECUNDARIO);
        etiqueta.setIcon(new IconoColor(color, 12, circulo));
        etiqueta.setIconTextGap(5);
        return etiqueta;
    }

    private JScrollPane desplazable(JComponent contenido, int ancho) {
        JScrollPane desplazamiento = new JScrollPane(contenido,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        desplazamiento.setBorder(BorderFactory.createEmptyBorder());
        desplazamiento.getViewport().setBackground(Tema.FONDO);
        desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
        desplazamiento.setPreferredSize(new Dimension(ancho + 12, 400));
        return desplazamiento;
    }

    /** Ícono de la ventana dibujado con código: un mini laberinto. */
    private static BufferedImage crearIcono() {
        BufferedImage imagen = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Tema.PARED);
        g.fillRoundRect(0, 0, 32, 32, 8, 8);
        g.setColor(Tema.CAMINO);
        int[][] tramos = {{4, 4, 24, 4}, {24, 4, 4, 16}, {8, 16, 20, 4}, {8, 16, 4, 12}, {8, 24, 20, 4}};
        for (int[] t : tramos) {
            g.fillRect(t[0], t[1], t[2], t[3]);
        }
        g.setColor(Tema.JUGADOR);
        g.fillOval(4, 3, 7, 7);
        g.setColor(Tema.SALIDA);
        g.fillRect(23, 23, 6, 6);
        g.dispose();
        return imagen;
    }

    // ------------------------------------------------------------------ métodos para el controlador

    public void conectar(ActionListener oyente) {
        panelControl.conectar(oyente);
        panelInformacion.conectar(oyente);
        botonAyuda.addActionListener(oyente);
    }

    public String getNombreJugador() {
        return panelControl.getNombreJugador();
    }

    public Dificultad getDificultad() {
        return panelControl.getDificultad();
    }

    public int getRetardoAnimacion() {
        return panelControl.getRetardoAnimacion();
    }

    public int getPasosPorTick() {
        return panelControl.getPasosPorTick();
    }

    /** Muestra un laberinto recién generado. */
    public void mostrarPartidaNueva(Partida partida) {
        panelLaberinto.setLaberinto(partida.getLaberinto());
        actualizarPartida(partida);
    }

    /** Refresca el encabezado y la posición del jugador. */
    public void actualizarPartida(Partida partida) {
        chipJugador.setValor(partida.getJugador());
        chipDificultad.setValor(partida.getDificultad().toString());
        chipTiempo.setValor(Puntaje.formatearTiempo(partida.getSegundos()));
        chipMovimientos.setValor(String.valueOf(partida.getMovimientos()));
        chipPistas.setValor(String.valueOf(partida.getPistasRestantes()));
        panelLaberinto.setJugador(partida.getPosicionJugador(), partida.getPisadas());
        panelLaberinto.setVictoria(partida.estaTerminada());
        panelLaberinto.repaint();
    }

    public void setTiempo(int segundos) {
        chipTiempo.setValor(Puntaje.formatearTiempo(segundos));
    }

    public void setMensaje(String mensaje) {
        etiquetaMensaje.setForeground(Tema.TEXTO);
        etiquetaMensaje.setText(mensaje);
    }

    public void setMensajeAviso(String mensaje) {
        etiquetaMensaje.setForeground(Tema.PELIGRO);
        etiquetaMensaje.setText(mensaje);
    }

    public void iniciarExploracion(Color color, int total) {
        panelLaberinto.iniciarExploracion(color, total);
        panelLaberinto.repaint();
    }

    public void marcarExplorada(Posicion posicion, int numero) {
        panelLaberinto.marcarExplorada(posicion, numero);
    }

    public void setCamino(ListaDoble<Posicion> camino) {
        panelLaberinto.setCamino(camino);
    }

    public void setPasosCaminoVisibles(int pasos) {
        panelLaberinto.setPasosCaminoVisibles(pasos);
    }

    public void repintarLaberinto() {
        panelLaberinto.repaint();
    }

    public void limpiarSuperposiciones() {
        panelLaberinto.limpiarSuperposiciones();
    }

    public void mostrarPista(ListaDoble<Posicion> pista) {
        panelLaberinto.setPista(pista);
    }

    public void limpiarPista() {
        panelLaberinto.setPista(null);
    }

    public void setFantasma(Posicion posicion) {
        panelLaberinto.setFantasma(posicion);
    }

    public void setPasoRepeticion(int paso, int total) {
        panelInformacion.setPasoRepeticion(paso, total);
    }

    public void actualizarTop(ListaDoble<Puntaje> mejores) {
        panelInformacion.actualizarTop(mejores);
    }

    public void setDatoEstructura(int fila, String valor) {
        panelInformacion.setDato(fila, valor);
    }

    /** Devuelve el foco al laberinto para que las flechas funcionen. */
    public void enfocarLaberinto() {
        panelLaberinto.requestFocusInWindow();
    }

    public void mostrarRanking(GestorPuntajes gestor) {
        new DialogoRanking(this, gestor).setVisible(true);
    }

    public void mostrarComparacion(ResultadoBusqueda[] resultados, Color[] colores, int casillasLibres) {
        new DialogoComparacion(this, resultados, colores, casillasLibres).setVisible(true);
    }

    public void mostrarError(String titulo, String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInformacion(String titulo, String mensajeHtml) {
        JOptionPane.showMessageDialog(this, mensajeHtml, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Ventana de fin de partida con las estadísticas. */
    public void mostrarResultado(Puntaje p, int posicion, int total, boolean asistida, String avisoArchivo) {
        StringBuilder html = new StringBuilder("<html><div style='width:330px'>");
        html.append("<h2 style='margin:0'>¡Felicidades, ").append(p.getJugador()).append("!</h2>");
        html.append("<p>Llegaste a la salida del laberinto ").append(p.getDificultad()).append(".</p><br>");
        html.append("<table cellpadding='2'>");
        fila(html, "Tiempo", p.getTiempoFormateado());
        fila(html, "Movimientos", String.valueOf(p.getMovimientos()));
        fila(html, "Camino más corto (BFS)", p.getCaminoOptimo() + " pasos");
        fila(html, "Eficiencia", p.getEficiencia() + " %");
        fila(html, "Pistas usadas", String.valueOf(p.getPistas()));
        if (asistida) {
            fila(html, "Puntos", "no cuenta");
        } else {
            fila(html, "Puntos", "<b>" + p.getPuntos() + "</b>");
            fila(html, "Posición en el ranking", "<b>" + posicion + "</b> de " + total);
        }
        html.append("</table>");
        if (asistida) {
            html.append("<br><p style='color:#b45309'>Usaste un algoritmo automático durante la partida, "
                    + "así que no entra al ranking.</p>");
        }
        if (avisoArchivo != null) {
            html.append("<br><p style='color:#dc2626'>").append(avisoArchivo).append("</p>");
        }
        html.append("</div></html>");
        JOptionPane.showMessageDialog(this, html.toString(), "¡Ganaste!", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void fila(StringBuilder html, String nombre, String valor) {
        html.append("<tr><td>").append(nombre).append(":</td><td>").append(valor).append("</td></tr>");
    }

    public void mostrarAyuda() {
        String html = "<html><div style='width:430px'>"
                + "<h2 style='margin:0'>Cómo jugar</h2>"
                + "<p>Lleva la ficha naranja desde la <b>E</b> (entrada) hasta la <b>S</b> (salida) en el menor tiempo y "
                + "con la menor cantidad de movimientos.</p><br>"
                + "<table cellpadding='2'>"
                + "<tr><td><b>Flechas / W A S D</b></td><td>Mover</td></tr>"
                + "<tr><td><b>Z</b></td><td>Deshacer el último paso (Pila)</td></tr>"
                + "<tr><td><b>B</b></td><td>Retroceder hasta la última bifurcación</td></tr>"
                + "<tr><td><b>H</b></td><td>Pista: BFS calcula los próximos pasos (máx. 3, -100 pts)</td></tr>"
                + "<tr><td><b>N</b></td><td>Nuevo laberinto</td></tr>"
                + "<tr><td><b>F1</b></td><td>Esta ayuda</td></tr>"
                + "</table><br>"
                + "<p><b>Puntaje</b> = base &times; eficiencia &minus; 2 por segundo &minus; 100 por pista.<br>"
                + "Base: Fácil 1000, Medio 2000, Difícil 3000. Eficiencia = camino más corto / tus movimientos.</p><br>"
                + "<p>Los botones <b>DFS</b> y <b>BFS</b> resuelven el laberinto desde tu posición y muestran cómo explora "
                + "cada algoritmo. Si los usas durante la partida, esa partida no entra al ranking.</p>"
                + "</div></html>";
        JOptionPane.showMessageDialog(this, html, "Ayuda", JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------------ componente auxiliar

    /** Recuadro redondeado del encabezado con un título pequeño y un valor grande. */
    private static class Chip extends JPanel {

        private static final long serialVersionUID = 1L;
        private final JLabel valor;

        Chip(String titulo, String valorInicial) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
            add(Tema.etiqueta(titulo, Tema.PEQUENA, new Color(0x94A3B8)));
            valor = Tema.etiqueta(valorInicial, Tema.CHIP_VALOR, Color.WHITE);
            add(valor);
        }

        void setValor(String texto) {
            valor.setText(texto);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(96, d.width), d.height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.ENCABEZADO_CHIP);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
