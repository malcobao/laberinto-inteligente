package laberinto.vista;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

import javax.swing.JPanel;

import laberinto.estructuras.ListaDoble;
import laberinto.estructuras.NodoDoble;
import laberinto.modelo.Laberinto;
import laberinto.modelo.Posicion;

/**
 * Dibuja la matriz del laberinto y todo lo que hay encima:
 * rastro del jugador, casillas exploradas por el algoritmo (más oscuras
 * mientras más tarde se visitaron), el camino encontrado, la pista,
 * el "fantasma" de la repetición y el jugador.
 *
 * Solo dibuja: no decide nada del juego (eso lo hace el controlador).
 */
public class PanelLaberinto extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int MARGEN = 18;

    private Laberinto laberinto;
    private Posicion jugador;
    private int[][] pisadas;

    private int[][] ordenExplorado;        // 0 = no explorada; k = k-ésima en explorarse
    private int totalExploracion;
    private Color colorAlgoritmo = Tema.BFS;

    private ListaDoble<Posicion> camino;
    private int pasosCaminoVisibles;
    private ListaDoble<Posicion> pista;
    private Posicion fantasma;
    private boolean victoria;

    // Geometría calculada en cada dibujo según el tamaño del panel
    private int tamanoCelda;
    private int origenX;
    private int origenY;

    public PanelLaberinto() {
        setBackground(Tema.FONDO);
        setFocusable(true);
        addMouseListener(new EnfocarAlHacerClic());
    }

    /** Al hacer clic en el laberinto, el foco sale del campo de texto y las flechas funcionan. */
    private class EnfocarAlHacerClic extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            requestFocusInWindow();
        }
    }

    public void setLaberinto(Laberinto laberinto) {
        this.laberinto = laberinto;
        limpiarSuperposiciones();
        victoria = false;
    }

    public void setJugador(Posicion jugador, int[][] pisadas) {
        this.jugador = jugador;
        this.pisadas = pisadas;
    }

    public void limpiarSuperposiciones() {
        ordenExplorado = null;
        totalExploracion = 0;
        camino = null;
        pasosCaminoVisibles = 0;
        pista = null;
        fantasma = null;
        repaint();
    }

    /** Prepara la matriz de exploración para animar un algoritmo. */
    public void iniciarExploracion(Color color, int total) {
        if (laberinto == null) {
            return;
        }
        colorAlgoritmo = color;
        totalExploracion = total;
        ordenExplorado = new int[laberinto.getFilas()][laberinto.getColumnas()];
        camino = null;
        pasosCaminoVisibles = 0;
        pista = null;
    }

    public void marcarExplorada(Posicion p, int numero) {
        if (ordenExplorado != null) {
            ordenExplorado[p.getFila()][p.getColumna()] = numero;
        }
    }

    public void setCamino(ListaDoble<Posicion> camino) {
        this.camino = camino;
        this.pasosCaminoVisibles = 0;
    }

    public void setPasosCaminoVisibles(int pasos) {
        this.pasosCaminoVisibles = pasos;
    }

    public void setPista(ListaDoble<Posicion> pista) {
        this.pista = pista;
        repaint();
    }

    public void setFantasma(Posicion fantasma) {
        this.fantasma = fantasma;
        repaint();
    }

    public void setVictoria(boolean victoria) {
        this.victoria = victoria;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(820, 620);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (laberinto == null) {
            g2.setColor(Tema.TEXTO_SECUNDARIO);
            g2.setFont(Tema.TITULO_TARJETA);
            g2.drawString("Pulsa \"Nuevo laberinto\" para empezar", MARGEN, getHeight() / 2);
            g2.dispose();
            return;
        }

        int filas = laberinto.getFilas();
        int columnas = laberinto.getColumnas();
        tamanoCelda = Math.max(4, Math.min((getWidth() - 2 * MARGEN) / columnas, (getHeight() - 2 * MARGEN) / filas));
        int ancho = tamanoCelda * columnas;
        int alto = tamanoCelda * filas;
        origenX = (getWidth() - ancho) / 2;
        origenY = (getHeight() - alto) / 2;

        // Sombra y marco: todo lo que no se pinte como camino queda como pared
        g2.setColor(new Color(15, 23, 42, 40));
        g2.fillRoundRect(origenX - 4, origenY, ancho + 12, alto + 12, 16, 16);
        g2.setColor(Tema.PARED);
        g2.fillRoundRect(origenX - 6, origenY - 6, ancho + 12, alto + 12, 16, 16);

        dibujarCasillas(g2, filas, columnas);
        dibujarMarca(g2, laberinto.getInicio(), Tema.ENTRADA, "E");
        dibujarMarca(g2, laberinto.getSalida(), Tema.SALIDA, "S");
        dibujarCamino(g2);
        dibujarPista(g2);
        if (fantasma != null) {
            dibujarFicha(g2, fantasma, new Color(124, 58, 237, 190), 0.62);
        }
        if (jugador != null) {
            dibujarFicha(g2, jugador, Tema.JUGADOR, 0.72);
        }
        if (victoria) {
            dibujarAviso(g2, "¡Llegaste a la salida!");
        }
        g2.dispose();
    }

    private void dibujarCasillas(Graphics2D g2, int filas, int columnas) {
        Color exploradaClara = Tema.mezclar(colorAlgoritmo, Color.WHITE, 0.82);
        Color exploradaOscura = Tema.mezclar(colorAlgoritmo, Color.WHITE, 0.42);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                if (!laberinto.esCamino(f, c)) {
                    continue;
                }
                Color color = Tema.CAMINO;
                if (pisadas != null && pisadas[f][c] > 0) {
                    color = Tema.RASTRO;
                }
                if (ordenExplorado != null && ordenExplorado[f][c] > 0) {
                    // Degradado: lo primero explorado es claro y lo último oscuro (se ven las "ondas")
                    double t = totalExploracion <= 1 ? 1 : (ordenExplorado[f][c] - 1) / (double) (totalExploracion - 1);
                    color = Tema.mezclar(exploradaClara, exploradaOscura, t);
                }
                g2.setColor(color);
                g2.fillRect(x(c), y(f), tamanoCelda, tamanoCelda);
            }
        }
    }

    private void dibujarMarca(Graphics2D g2, Posicion p, Color color, String letra) {
        int borde = Math.max(1, tamanoCelda / 8);
        g2.setColor(color);
        g2.fillRoundRect(x(p.getColumna()) + borde, y(p.getFila()) + borde,
                tamanoCelda - 2 * borde, tamanoCelda - 2 * borde, tamanoCelda / 3, tamanoCelda / 3);
        if (tamanoCelda >= 12) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(9, (int) (tamanoCelda * 0.58))));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x(p.getColumna()) + (tamanoCelda - fm.stringWidth(letra)) / 2;
            int ty = y(p.getFila()) + (tamanoCelda + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(letra, tx, ty);
        }
    }

    /** Línea que pasa por el centro de las casillas del camino (solo los pasos ya animados). */
    private void dibujarCamino(Graphics2D g2) {
        if (camino == null || pasosCaminoVisibles <= 0) {
            return;
        }
        Path2D.Double linea = new Path2D.Double();
        NodoDoble<Posicion> aux = camino.getInicio();
        int dibujados = 0;
        while (aux != null && dibujados < pasosCaminoVisibles) {
            double cx = centroX(aux.getDato().getColumna());
            double cy = centroY(aux.getDato().getFila());
            if (dibujados == 0) {
                linea.moveTo(cx, cy);
            } else {
                linea.lineTo(cx, cy);
            }
            dibujados++;
            aux = aux.getSiguiente();
        }
        g2.setStroke(new BasicStroke(Math.max(2f, tamanoCelda * 0.36f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(colorAlgoritmo);
        g2.draw(linea);
        g2.setStroke(new BasicStroke(1f));
    }

    private void dibujarPista(Graphics2D g2) {
        if (pista == null) {
            return;
        }
        NodoDoble<Posicion> aux = pista.getInicio();
        int i = 0;
        while (aux != null) {
            int alfa = Math.max(70, 230 - i * 35);    // las primeras casillas más intensas
            int d = (int) (tamanoCelda * 0.46);
            Posicion p = aux.getDato();
            g2.setColor(new Color(Tema.PISTA.getRed(), Tema.PISTA.getGreen(), Tema.PISTA.getBlue(), alfa));
            g2.fillOval((int) centroX(p.getColumna()) - d / 2, (int) centroY(p.getFila()) - d / 2, d, d);
            aux = aux.getSiguiente();
            i++;
        }
    }

    private void dibujarFicha(Graphics2D g2, Posicion p, Color color, double proporcion) {
        int d = Math.max(4, (int) (tamanoCelda * proporcion));
        int fx = (int) centroX(p.getColumna()) - d / 2;
        int fy = (int) centroY(p.getFila()) - d / 2;
        g2.setColor(new Color(0, 0, 0, 60));
        g2.fillOval(fx + 1, fy + 2, d, d);
        g2.setColor(color);
        g2.fillOval(fx, fy, d, d);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(Math.max(1.5f, tamanoCelda / 12f)));
        g2.drawOval(fx, fy, d, d);
        g2.setStroke(new BasicStroke(1f));
    }

    private void dibujarAviso(Graphics2D g2, String texto) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        FontMetrics fm = g2.getFontMetrics();
        int ancho = fm.stringWidth(texto) + 48;
        int alto = 56;
        int ax = (getWidth() - ancho) / 2;
        int ay = origenY + 16;
        g2.setColor(new Color(22, 163, 74, 235));
        g2.fillRoundRect(ax, ay, ancho, alto, 20, 20);
        g2.setColor(Color.WHITE);
        g2.drawString(texto, ax + 24, ay + (alto + fm.getAscent() - fm.getDescent()) / 2);
    }

    private int x(int columna) {
        return origenX + columna * tamanoCelda;
    }

    private int y(int fila) {
        return origenY + fila * tamanoCelda;
    }

    private double centroX(int columna) {
        return x(columna) + tamanoCelda / 2.0;
    }

    private double centroY(int fila) {
        return y(fila) + tamanoCelda / 2.0;
    }
}
